package com.codewithdondamzy.librarymanagementsystem.service;

//import com.codewithdondamzy.librarymanagementsystem.Utils.EmailValidator;
import com.codewithdondamzy.librarymanagementsystem.Config.JwtService;
import com.codewithdondamzy.librarymanagementsystem.Config.UserPrincipal;
import com.codewithdondamzy.librarymanagementsystem.Utils.AppConfig;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserLoginRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateUserResponse;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LoanRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import jakarta.mail.MessagingException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    private final LibraryRepository libraryRepository;
    private final AppConfig appConfig;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
//    private final EmailValidator emailValidator;

    public UserServiceImpl(UserRepository userRepository, BookRepository bookRepository, LoanRepository loanRepository, AppConfig appConfig, EmailService emailService, LibraryRepository libraryRepository, LibraryRepository libraryRepository1, JwtService jwtService, AuthenticationManager authenticationManager, UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
//        this.emailValidator = emailValidator;
        this.appConfig = appConfig;
//        this.emailService = emailService;
        this.emailService = emailService;
        this.libraryRepository = libraryRepository1;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public CreateUserResponse createUser(CreateUserRequest createUserRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        Optional<User> userToCreate =
                userRepository.findUserByEmailAddress(createUserRequest.getEmailAddress());
        Optional<Library> userLibrary = libraryRepository.findLibrariesByLibraryName
                (String.valueOf(createUserRequest.getLibrary()));
        if (userLibrary.isPresent()) {
            createUserResponse.setStatusCode(400);
            createUserResponse.setMessage("User already exist in this library");
            return createUserResponse;
        }
//        if(!emailValidator.test(createUserRequest.getEmailAddress())) {
//            throw new IllegalStateException("Email address " + createUserRequest.getEmailAddress() +
//                    " is invalid");
//        }
        if (userToCreate.isPresent()) {
            createUserResponse.setStatusCode(400);
            createUserResponse.setMessage("User with this email address already exists");
            return createUserResponse;
        }
//        String encryptPassword = appConfig.passwordEncoder().encode(createUserRequest.getPassword());
        User user = User.builder()
                .emailAddress(createUserRequest.getEmailAddress())
                .userUUID(UUID.randomUUID().toString())
                .firstName(createUserRequest.getFirstName())
                .LastName(createUserRequest.getLastName())
                .lastFineAmount(createUserRequest.getLastFineAmount())
                .phoneNumber(createUserRequest.getPhoneNumber())
                .userName(createUserRequest.getUsername())
                .password(createUserRequest.getPassword())
                .userMembershipType(UserMembershipType.STAFF)
                .isPaidFine(false)
                .lastFinePaidDate(createUserRequest.getLastFinePaidDate())
                .library(createUserRequest.getLibrary())
                .build();
        userRepository.save(user);
//        emailService.sendEmail(user.getEmailAddress(), user.getFirstName(), "879014");
        try {
            emailService.emailForAssignRole(user.getEmailAddress(), user.getFirstName());
        } catch (MessagingException e) {
            createUserResponse.setStatusCode(404);
            createUserResponse.setMessage("Cannot assign role to user, please try again later");
            return createUserResponse;
        }
        createUserResponse.setStatusCode(200);
        createUserResponse.setMessage("User added successfully");
        createUserResponse.setData(user);
//        createUserResponse.setUser(user);
//        createUserResponse.setUserMembershipType(UserMembershipType.STAFF);
//        createUserResponse.setLibrary(createUserRequest.getLibrary());
        return createUserResponse;
    }

    @Override
    public CreateUserResponse userLogin(CreateUserLoginRequest createUserLoginRequest) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
            try {
                // 🔐 Authenticate credentials using Spring Security
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                createUserLoginRequest.getUsername(),
                                createUserLoginRequest.getPassword()
                        )
                );

                // ✅ Find a user after successful authentication
                Optional<User> user = userRepository.findUserByUserName(createUserLoginRequest.getUsername());
                if (user.isEmpty()) {
                    createUserResponse.setStatusCode(404);
                    createUserResponse.setMessage("User not found!");
                    return createUserResponse;
                }
                User loggedInUser = user.get();
                // 🎟️ Generate JWT token
                System.out.println("User Membership Type: " + loggedInUser.getUserMembershipType());
                String token = jwtService.generateToken(new UserPrincipal(loggedInUser));
                createUserResponse.setStatusCode(200);
                createUserResponse.setMessage("Login successful!");
                createUserResponse.setToken(token);
                return createUserResponse;

            } catch (Exception e) {
                e.printStackTrace();
                createUserResponse.setStatusCode(401);
                createUserResponse.setMessage("Invalid credentials, please check your email or password.");
                return createUserResponse;
            }
        }


    @Override
    public CreateUserResponse verifyUser(CreateUserLoginRequest createUserLoginRequest, Authentication authentication) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
         authentication = authenticationManager.authenticate(new
                UsernamePasswordAuthenticationToken(
                createUserLoginRequest.getUsername(),
                createUserLoginRequest.getPassword()));
        if(!authentication.isAuthenticated()) {
            createUserResponse.setStatusCode(401);
            createUserResponse.setMessage("Invalid Credentials, email or password incorrect!!");
            return createUserResponse;
        }

        createUserResponse.setStatusCode(200);
        createUserResponse.setMessage("Verification successful!");
        createUserResponse.setData(authentication);
        return createUserResponse;
    }

    @Override
    public GetUserResponse getUserById(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> user = userRepository.findUserById(id);
        if (user.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("User not found");
            return getUserResponse;
        }
        User userToGet = user.get();
        userRepository.save(userToGet);
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("User found successfully");
        getUserResponse.setUser(userToGet);
        return getUserResponse;
    }

    @Override
    public UpdateUserResponse updateUser(CreateUserRequest createUserRequest, Long id) {
        UpdateUserResponse updateUserResponse = new UpdateUserResponse();
        try {
            Optional<User> existingUser = userRepository.findById(id);
            if (existingUser.isEmpty()) {
                updateUserResponse.setStatusCode(404);
                updateUserResponse.setMessage("User not found");
                return updateUserResponse;
            }
            User userToUpdate = existingUser.get();
            userToUpdate.setFirstName(createUserRequest.getFirstName());
            userToUpdate.setLastName(createUserRequest.getLastName());
            userToUpdate.setEmailAddress(createUserRequest.getEmailAddress());
            userToUpdate.setPhoneNumber(createUserRequest.getPhoneNumber());
            userRepository.save(userToUpdate);
            updateUserResponse.setStatusCode(200);
            updateUserResponse.setMessage("User updated successfully");
            updateUserResponse.setUser(userToUpdate);
            return updateUserResponse;
        } catch (Exception e) {
            updateUserResponse.setStatusCode(500);
            updateUserResponse.setMessage("Error updating user");
            return updateUserResponse;
        }
    }

    @Override
    public DeleteUserResponse deleteUser(Long id) {
        DeleteUserResponse deleteUserResponse = new DeleteUserResponse();
        try {
            Optional<User> existingUser = userRepository.findById(id);
            if (existingUser.isEmpty()) {
                deleteUserResponse.setStatusCode(404);
                deleteUserResponse.setMessage("User not found");
                return deleteUserResponse;
            }
            User userToDelete = existingUser.get();
            userRepository.delete(userToDelete);
            deleteUserResponse.setStatusCode(200);
            deleteUserResponse.setMessage("User deleted successfully");
            return deleteUserResponse;
        } catch (Exception e) {
            deleteUserResponse.setStatusCode(500);
            deleteUserResponse.setMessage("Error deleting user");
            return deleteUserResponse;
        }
    }

    @Override
    public GetUserResponse getAllUsers() {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            List<User> users = userRepository.findAll();
            userRepository.saveAll(users);
            if (users.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Users not found");
                return getUserResponse;
            }
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Users found successfully");
            getUserResponse.setData(users);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("Users not found");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse borrowBookByBookTitle(String title) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<Book> existingBook = bookRepository.findBookByTitle(title);
        try {
            if (existingBook.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book with title "+ title + " not found");
                return getUserResponse;
            }
            Book bookToBorrow = existingBook.get();
            if (!bookToBorrow.isAvailable()) {
                getUserResponse.setStatusCode(400);
                getUserResponse.setMessage("Book borrowed already");
                return getUserResponse;
            }
            bookToBorrow.setAvailable(false);
            bookRepository.save(bookToBorrow);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book borrowed successfully");
            getUserResponse.setData(bookToBorrow);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("An unexpected error occurred,please try again later");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse returnBookById(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<Book> existingBook = bookRepository.findById(id);
            if (existingBook.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Book not found");
                return getUserResponse;
            }
            Book bookToReturn = existingBook.get();
            bookRepository.save(bookToReturn);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book returned successfully");
            getUserResponse.setData(bookToReturn);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(500);
            getUserResponse.setMessage("An unexpected error occurred,please try again later");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse viewAvailableBooks() {
        GetUserResponse getUserResponse = new GetUserResponse();
        List<Book> availableBooks = bookRepository.findByAvailableTrue();
        if (availableBooks.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("Book not found");
            return getUserResponse;
        } else {
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Available books found successfully");
            getUserResponse.setData(availableBooks);
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse searchBooks(String title) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            List<Book> book = bookRepository.searchBookByTitle(title);
            if (book.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Books not found");
                return getUserResponse;
            }
            bookRepository.saveAll(book);
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Book found successfully");
            getUserResponse.setData(book);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Invalid title");
            return getUserResponse;
        }
    }

    @Override
    public GetUserResponse viewBurrowingHistory(Long id) {
        GetUserResponse getUserResponse = new GetUserResponse();
        try {
            Optional<Loan> loans = loanRepository.findById(id);
            if (loans.isEmpty()) {
                getUserResponse.setStatusCode(404);
                getUserResponse.setMessage("Loans not found");
                return getUserResponse;
            }
            Loan loan = loans.get();
            getUserResponse.setStatusCode(200);
            getUserResponse.setMessage("Loans found successfully");
            getUserResponse.setData(loan);
            return getUserResponse;
        } catch (Exception e) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Invalid loan");
            return getUserResponse;
        }
    }

    @Override
    public CreateUserResponse findUserByEmail(String emailAddress) {
        CreateUserResponse createUserResponse = new CreateUserResponse();
        try {
            Optional<User> existingUser = userRepository.findUserByEmailAddress(emailAddress);
            if (existingUser.isEmpty()) {
                createUserResponse.setStatusCode(404);
                createUserResponse.setMessage("User not found");
                return createUserResponse;
            }
            User userToGet = existingUser.get();
            createUserResponse.setStatusCode(200);
            createUserResponse.setMessage("User found successfully");
            createUserResponse.setData(userToGet);
//            createUserResponse.setUser(userToGet);
            return createUserResponse;
        } catch (Exception e) {
            createUserResponse.setStatusCode(400);
            createUserResponse.setMessage("Invalid email address");
            return createUserResponse;
        }
    }

    @Override
    public GetUserResponse viewBorrowingHistory(Long userId) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> user = userRepository.findUserById(userId);
        if(user.isEmpty()) {
            getUserResponse.setStatusCode(404);
            getUserResponse.setMessage("User with id " + userId + " borrow history not found");
        }
//        List<String> history = new ArrayList<>();
//////        for (Book book : user.get().getBrowsingHistory()) {
////            history.add(book.getTitle());  // pick only the title of the book
////        }
////        getUserResponse.setStatusCode(200);
////        getUserResponse.setMessage("User borrowing history updated successfully");
////        return getUserResponse;
        return null;
    }

//    @Override
//    public GetUserResponse checkSearchHistory() {
//        GetUserResponse getUserResponse = new GetUserResponse();
//        User searchHistory = userRepository.viewBrowsingHistory();
//        if(searchHistory == null) {
//            getUserResponse.setStatusCode(404);
//            getUserResponse.setMessage("search history is empty!");
//            return getUserResponse;
//        } else {
//            getUserResponse.setStatusCode(200);
//            getUserResponse.setMessage("search history found successfully");
//            return getUserResponse;
//        }
//    }

    @Override
    public GetUserResponse payFine(Long id,Double fineAmount) {
        GetUserResponse getUserResponse = new GetUserResponse();
        Optional<User> existingUser = userRepository.findById(id);
        if(!(existingUser.isPresent() && existingUser.get().getFineAmount() >= fineAmount)) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("Insufficient fine amount!");
            return getUserResponse;
        }
        User userFine = existingUser.get();
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("Fine paid successfully");
        getUserResponse.setUser(userFine);
        return getUserResponse;
    }
}