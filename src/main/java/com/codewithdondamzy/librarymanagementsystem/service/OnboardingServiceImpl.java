package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.OnboardingResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.models.UserMembershipType;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryCategoryRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OnboardingServiceImpl implements  OnboardingService {
    private final UserRepository userRepository;
    private final LibraryRepository libraryRepository;
    private final LibraryCategoryRepository libraryCategoryRepository;

    public OnboardingServiceImpl(UserRepository userRepository, LibraryRepository libraryRepository, LibraryCategoryRepository libraryCategoryRepository) {
        this.userRepository = userRepository;
        this.libraryRepository = libraryRepository;
        this.libraryCategoryRepository = libraryCategoryRepository;
    }

    @Override
    public OnboardingResponse onboardNewUser(User user,String libraryName) {
        OnboardingResponse onboardingResponse = new OnboardingResponse();
        try {
            Optional<Library> library = libraryRepository.findLibrariesByLibraryName(libraryName);
            Optional<User> newUser = userRepository.findUserByUserName(user.getUserName());
            if(library.isEmpty()) {
                onboardingResponse.setStatusCode(400);
                onboardingResponse.setMessage("Sorry,This library cannot be found to onboard a user!!");
                return onboardingResponse;
            }
            if(newUser.isPresent()) {
                onboardingResponse.setStatusCode(401);
                onboardingResponse.setMessage("The user has already onboarded");
                return onboardingResponse;
            }
            Library newLibrary = library.get();
            user.setLibrary(newLibrary);
            user.setUserUUID(UUID.randomUUID().toString());
            user.setUserMembershipType(user.getUserMembershipType());
            user.setPassword(user.getPassword());
            userRepository.save(user);
            onboardingResponse.setStatusCode(201);
            onboardingResponse.setMessage("Successfully onboarded the user");
            return onboardingResponse;
        } catch (Exception e) {
            onboardingResponse.setStatusCode(500);
            onboardingResponse.setMessage("Unable to onboard the user,please try again later!!");
            return onboardingResponse;
        }
    }

    @Override
    public OnboardingResponse onboardNewLibrary(CreateLibraryRequest request) {
        OnboardingResponse onboardingResponse = new OnboardingResponse();
        try {
            Optional<Library> library = libraryRepository.findLibrariesByLibraryName(request.getLibraryName());
            if(library.isEmpty()) {
                onboardingResponse.setStatusCode(400);
                onboardingResponse.setMessage("Sorry,This library cannot be found to onboard a user!!");
                return onboardingResponse;
            }
            Library newLibrary = Library.builder()
                    .libraryName(request.getLibraryName())
                    .libraryCategory(request.getLibraryCategories())
                    .books(request.getBooks())
                    .UUID(UUID.randomUUID().toString())
                    .build();
            libraryRepository.save(newLibrary);
            onboardingResponse.setStatusCode(201);
            onboardingResponse.setMessage("Library has been created");
            return onboardingResponse;
        } catch (Exception e) {
            onboardingResponse.setStatusCode(500);
            onboardingResponse.setMessage("Unable to onboard the library,please try again later!!");
            return onboardingResponse;
        }
    }

    @Override
    public OnboardingResponse assignUserToLibrary(Long userId, Long libraryId) {
        OnboardingResponse onboardingResponse = new OnboardingResponse();
        try {
            Optional<User> user = userRepository.findUserById(userId);
            if(user.isEmpty()) {
                onboardingResponse.setStatusCode(400);
                onboardingResponse.setMessage("Sorry,User not found");
                return onboardingResponse;
            }
            Optional<Library> library = libraryRepository.findById(libraryId);
            if(library.isEmpty()) {
                onboardingResponse.setStatusCode(400);
                onboardingResponse.setMessage("Sorry,Library not found");
                return onboardingResponse;
            }
            User userToAssign = user.get();
            Library library1 = library.get();
            userToAssign.setLibrary(library1);
            userRepository.save(userToAssign);
            onboardingResponse.setStatusCode(201);
            onboardingResponse.setMessage("Library " + library1 + " has been assigned to the user " + userToAssign);
            return onboardingResponse;
        } catch (Exception e) {
            onboardingResponse.setStatusCode(500);
            onboardingResponse.setMessage("Unable to assign the user,please try again later!!");
            return onboardingResponse;
        }
    }

    @Override
    public OnboardingResponse initializeDefaultLibraryCategorySetup(Long libraryId) {
        OnboardingResponse onboardingResponse = new OnboardingResponse();
        List<String> defaultCategories = List.of(
                "Science", "Technology", "Arts", "History"
        );

        Library library = libraryRepository.findById(libraryId)
                .orElseThrow(() -> new RuntimeException("Library not found"));
        for (String name : defaultCategories) {
            LibraryCategory category = new LibraryCategory();
            category.setCategoryName(name);
            category.setLibrary(library);
            libraryCategoryRepository.save(category);
        }
        onboardingResponse.setStatusCode(201);
        onboardingResponse.setMessage("Library has been initialized");
        return onboardingResponse;
    }

    @Override
    public OnboardingResponse onboardAdminUser(CreateUserRequest createUserRequest) {
        OnboardingResponse onboardingResponse = new OnboardingResponse();
        try {
            Optional<User> newAdmin = userRepository.findUserByUserName(createUserRequest.getUsername());
            if(newAdmin.isPresent() && (newAdmin.get().getUserMembershipType() == UserMembershipType.ADMIN)) {
                onboardingResponse.setStatusCode(400);
                onboardingResponse.setMessage("This user is already admin");
                return onboardingResponse;
            }
            User userToAssign = User.builder()
                    .userMembershipType(UserMembershipType.ADMIN)
                    .build();
            userRepository.save(userToAssign);
            onboardingResponse.setStatusCode(201);
            onboardingResponse.setMessage("User has been made admin");
            return onboardingResponse;
        } catch (Exception e) {
            onboardingResponse.setStatusCode(500);
            onboardingResponse.setMessage("Unable to assign the user,please try again later!!");
            return onboardingResponse;
        }
    }
}
