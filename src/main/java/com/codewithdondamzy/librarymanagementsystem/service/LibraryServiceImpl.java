package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class LibraryServiceImpl implements LibraryService {
    private final LibraryRepository libraryRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public LibraryServiceImpl(LibraryRepository libraryRepository,BookRepository bookRepository, UserRepository userRepository) {
        this.libraryRepository = libraryRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }
    @Override
    public CreateLibraryResponse createLibrary(CreateLibraryRequest createLibraryRequest) {
        CreateLibraryResponse createLibraryResponse = new CreateLibraryResponse();
        try {
            Optional<Library> existingLibrary = libraryRepository.findLibrariesByLibraryName
                    (createLibraryRequest.getLibraryName());
//            List<Book> existingBooks = bookRepository.findBookByTitle(createLibraryRequest.getBooks());
            List<Book> existingBook = bookRepository.findBookByTitleIn(createLibraryRequest.getBooks());
           Optional<User> existingUser = userRepository.findUserByUserName(createLibraryRequest.getUsers().toString());
            if(existingUser.isPresent()) {
                createLibraryResponse.setStatusCode(400);
                createLibraryResponse.setMessage("User with username " + existingUser.get().getUserName() + " already exists");
                return createLibraryResponse;
            }
            if(!existingBook.isEmpty()) {
                createLibraryResponse.setStatusCode(400);
                createLibraryResponse.setMessage("Books with title " + existingBook.get(10) + " already exists");
                return createLibraryResponse;
            }
            if(existingLibrary.isPresent()) {
                createLibraryResponse.setStatusCode(400);
                createLibraryResponse.setMessage("Library with name " + createLibraryRequest.getLibraryName() +
                        " already exists");
                createLibraryResponse.setBooks(existingBook);
                createLibraryResponse.setUsers(existingUser.stream().toList());
                createLibraryResponse.setLibraryCategories(existingLibrary.get().getLibraryCategory());
                return createLibraryResponse;
            }
            List<Book> books = createLibraryRequest.getBooks();
            List<User> users = createLibraryRequest.getUsers();
            Library library = Library.builder()
                    .libraryName(createLibraryRequest.getLibraryName())
                    .libraryCategory(createLibraryRequest.getLibraryCategories())
                    .user(users)
                    .books(books)
                    .UUID(UUID.randomUUID().toString())
                    .build();
            libraryRepository.save(library);
            createLibraryResponse.setStatusCode(200);
            createLibraryResponse.setMessage("Library created successfully");
            createLibraryResponse.setLibraryInfo(library);
            createLibraryResponse.setBooks(books);
            createLibraryResponse.setUsers(users);
            createLibraryResponse.setLibraryCategories(library.getLibraryCategory());

            return createLibraryResponse;
        } catch (Exception e) {
            e.printStackTrace();
            createLibraryResponse.setStatusCode(500);
            createLibraryResponse.setMessage("Internal server error");
            return createLibraryResponse;
        }
    }


    @Override
    public GetLibraryResponse getLibrary(Long id) {
        GetLibraryResponse getLibraryResponse = new GetLibraryResponse();
        try {
            Optional<Library> existingLibrary = libraryRepository.findById(id);
            return getGetLibraryResponse(getLibraryResponse, existingLibrary);
        } catch (Exception e) {
            getLibraryResponse.setStatusCode(500);
            getLibraryResponse.setMessage("Internal server error,please try again later");
            return getLibraryResponse;
        }
    }
    @Override
    public UpdateLibraryResponse updateLibrary(CreateLibraryRequest createLibraryRequest, Long id) {
        UpdateLibraryResponse updateLibraryResponse = new UpdateLibraryResponse();
        try {
            Optional<Library> existingLibrary = libraryRepository.findById(id);
            if(existingLibrary.isEmpty()){
                updateLibraryResponse.setStatusCode(404);
                updateLibraryResponse.setMessage("Library not found");
                return  updateLibraryResponse;
            }
            Library libraryToUpdate = Library.builder()
                    .libraryName(createLibraryRequest.getLibraryName())
                    .libraryCategory(createLibraryRequest.getLibraryCategories())
                    .user(createLibraryRequest.getUsers())
                    .books(createLibraryRequest.getBooks())
                    .UUID(UUID.randomUUID().toString())
                    .build();
//        Library libraryToUpdate = existingLibrary.get();
//        libraryToUpdate.setLibraryName(createLibraryRequest.getLibraryName());
//        libraryToUpdate.setLibraryCategory(createLibraryRequest.getLibraryCategories());
//        libraryToUpdate.setUser(createLibraryRequest.getUsers());
//        libraryToUpdate.setBook(createLibraryRequest.getBooks());
            libraryRepository.save(libraryToUpdate);
            updateLibraryResponse.setStatusCode(200);
            updateLibraryResponse.setMessage("Library updated successfully");
            updateLibraryResponse.setLibraryInfo(libraryToUpdate);
            return updateLibraryResponse;
        } catch (Exception e) {
            updateLibraryResponse.setStatusCode(500);
            updateLibraryResponse.setMessage("An unexpected error occurred,please try again later");
            return updateLibraryResponse;
        }
    }
    @Override
    public DeleteLibraryResponse deleteLibrary(CreateLibraryRequest createLibraryRequest, Long Id) {
        DeleteLibraryResponse deleteLibraryResponse = new DeleteLibraryResponse();
        Optional<Library> existingLibrary = libraryRepository.findById(Id);
        if(existingLibrary.isEmpty()){
            deleteLibraryResponse.setStatusCode(404);
            deleteLibraryResponse.setMessage("Library not found");
            return  deleteLibraryResponse;
        }
        Library libraryToDelete = existingLibrary.get();
        libraryRepository.delete(libraryToDelete);
        deleteLibraryResponse.setStatusCode(200);
        deleteLibraryResponse.setMessage("Library deleted successfully");
        return deleteLibraryResponse;
    }

    @Override
    public GetLibraryResponse getLibraryByName(String libraryName) {
        GetLibraryResponse getLibraryResponse = new GetLibraryResponse();
        try {
            Optional<Library> libraryToSearch = libraryRepository.findLibrariesByLibraryName(libraryName);
            if(libraryToSearch.isEmpty()) {
                getLibraryResponse.setStatusCode(400);
                getLibraryResponse.setMessage("Invalid input!! No library with such name found");
                return getLibraryResponse;
            }
            Library library = libraryToSearch.get();
            getLibraryResponse.setStatusCode(200);
            getLibraryResponse.setMessage("Library found successfully");
            getLibraryResponse.setData(library);
            return getGetLibraryResponse(getLibraryResponse, libraryToSearch);
        } catch (Exception e) {
            getLibraryResponse.setStatusCode(500);
            getLibraryResponse.setMessage("Invalid input!! No library with such name found");
            return getLibraryResponse;
        }
    }

    @Override
    public GetLibraryResponse getAllLibraries() {
        GetLibraryResponse getLibraryResponse = new GetLibraryResponse();
        List<Library> libraryList = libraryRepository.findAll();
        if(libraryList.isEmpty()){
            getLibraryResponse.setStatusCode(400);
            getLibraryResponse.setMessage("No libraries available");
            return getLibraryResponse;
        }
        List<Library> libraries = libraryList;
        getLibraryResponse.setStatusCode(200);
        getLibraryResponse.setMessage("Libraries found successfully");
        getLibraryResponse.setData(libraries);
        return getLibraryResponse;
    }

    private GetLibraryResponse getGetLibraryResponse(GetLibraryResponse getLibraryResponse, Optional<Library> libraryToSearch) {
        if(libraryToSearch.isEmpty()){
            getLibraryResponse.setStatusCode(404);
            getLibraryResponse.setMessage("Library not found");
            return  getLibraryResponse;
        }
        Library libraryToGet = libraryToSearch.get();
        getLibraryResponse.setStatusCode(200);
        getLibraryResponse.setMessage("Library found successfully");
        getLibraryResponse.setData(libraryToGet);
        return getLibraryResponse;
    }
}
