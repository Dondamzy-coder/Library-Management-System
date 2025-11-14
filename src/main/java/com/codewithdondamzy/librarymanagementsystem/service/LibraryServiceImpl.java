package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import org.springframework.stereotype.Service;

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
            Optional<Library> existingLibrary = libraryRepository.findLibrariesByLibraryName(createLibraryRequest.getLibraryName());
            if(existingLibrary.isPresent()) {
                createLibraryResponse.setStatusCode(400);
                createLibraryResponse.setMessage("Library with name " + createLibraryRequest.getLibraryName() + " already exists");
                return createLibraryResponse;
            }
            Library library = Library.builder()
                    .libraryName(createLibraryRequest.getLibraryName())
                    .libraryCategory(createLibraryRequest.getLibraryCategories())
                    .user(createLibraryRequest.getUsers())
                    .book(createLibraryRequest.getBooks())
                    .UUID(UUID.randomUUID().toString())
                    .build();
            libraryRepository.save(library);
            createLibraryResponse.setStatusCode(200);
            createLibraryResponse.setMessage("Library created successfully");
            createLibraryResponse.setLibraryInfo(library);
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
            if(existingLibrary.isEmpty()){
                getLibraryResponse.setStatusCode(404);
                getLibraryResponse.setMessage("Library not found");
                return  getLibraryResponse;
            }
            Library library = existingLibrary.get();
            getLibraryResponse.setStatusCode(200);
            getLibraryResponse.setMessage("Library found successfully");
            getLibraryResponse.setLibrary(library);
            return getLibraryResponse;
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
                    .book(createLibraryRequest.getBooks())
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
            if(libraryToSearch.isEmpty()){
                getLibraryResponse.setStatusCode(404);
                getLibraryResponse.setMessage("Library not found");
                return  getLibraryResponse;
            }
            Library libraryToGet = libraryToSearch.get();
            getLibraryResponse.setStatusCode(200);
            getLibraryResponse.setMessage("Library found successfully");
            return getLibraryResponse;
        } catch (Exception e) {
            getLibraryResponse.setStatusCode(500);
            getLibraryResponse.setMessage("Invalid input!! No library with such name found");
            return getLibraryResponse;
        }
    }
}
