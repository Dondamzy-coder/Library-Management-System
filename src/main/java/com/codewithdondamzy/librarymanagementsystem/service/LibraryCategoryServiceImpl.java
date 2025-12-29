package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryCategoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class LibraryCategoryServiceImpl implements LibraryCategoryService {
    private final LibraryCategoryRepository libraryCategoryRepository;
    private final BookRepository bookRepository;

    public LibraryCategoryServiceImpl(LibraryCategoryRepository libraryCategoryRepository,
                                      BookRepository bookRepository) {
        this.libraryCategoryRepository = libraryCategoryRepository;
        this.bookRepository = bookRepository;
    }


    @Override
    public CreateLibraryCategoryResponse createLibraryCategory(CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        CreateLibraryCategoryResponse createLibraryCategoryResponse = new CreateLibraryCategoryResponse();
        LibraryCategory libraryCategory = new LibraryCategory();
        libraryCategory.setCategoryName(createLibraryCategoryRequest.getCategoryName());
        libraryCategory.setLibraryCategoryUUID(UUID.randomUUID().toString());
//        libraryCategory.setBook(createLibraryCategoryRequest.getBook());
        libraryCategoryRepository.save(libraryCategory);
        createLibraryCategoryResponse.setStatusCode(200);
        createLibraryCategoryResponse.setMessage("Library Category Created");
        createLibraryCategoryResponse.setLibraryCategory(libraryCategory);
//        createLibraryCategoryResponse.setBooks(libraryCategory.getBook());
        return createLibraryCategoryResponse;
    }

    @Override
    public GetLibraryCategoryResponse getLibraryCategoryById(Long id) {
        GetLibraryCategoryResponse getLibraryCategoryResponse = new GetLibraryCategoryResponse();
        Optional<LibraryCategory> libraryCategory = libraryCategoryRepository.findById(id);
        if(libraryCategory.isEmpty()) {
            getLibraryCategoryResponse.setStatusCode(404);
            getLibraryCategoryResponse.setMessage("Library Category Not Found");
            getLibraryCategoryResponse.setLibraryCategory(null);
            return getLibraryCategoryResponse;
        }
        LibraryCategory libraryCategoryToGet= libraryCategory.get();
        getLibraryCategoryResponse.setStatusCode(200);
        getLibraryCategoryResponse.setMessage("Library Category Found");
        getLibraryCategoryResponse.setLibraryCategory(libraryCategoryToGet);
        return getLibraryCategoryResponse;
    }

    @Override
    public GetLibraryCategoryResponse getAllLibraryCategory() {
        GetLibraryCategoryResponse getLibraryCategoryResponse = new GetLibraryCategoryResponse();
        List<LibraryCategory> libraryCategoryList = libraryCategoryRepository.findAll();
        libraryCategoryRepository.saveAll(libraryCategoryList);
        getLibraryCategoryResponse.setStatusCode(200);
        getLibraryCategoryResponse.setMessage("Library Category Found");
        getLibraryCategoryResponse.setLibraryCategory(libraryCategoryList.get(0));
        return getLibraryCategoryResponse;
    }

    @Override
    public UpdateLibraryCategoryResponse updateLibraryCategoryById(CreateLibraryCategoryRequest createLibraryCategoryRequest,
                                                                   Long id,Long libraryId) {
        UpdateLibraryCategoryResponse updateLibraryCategoryResponse = new UpdateLibraryCategoryResponse();
        try {
            Optional<LibraryCategory> libraryCategory = libraryCategoryRepository.findByIdAndLibrary_Id(id,libraryId);
            if(libraryCategory.isEmpty()) {
                updateLibraryCategoryResponse.setStatusCode(404);
                updateLibraryCategoryResponse.setMessage("Sorry!!,Library Category does not belong to this library and it does not exist");
                updateLibraryCategoryResponse.setLibraryCategory(null);
                return updateLibraryCategoryResponse;
            }
            LibraryCategory categoryToUpdate = libraryCategory.get();
            categoryToUpdate.setCategoryName(createLibraryCategoryRequest.getCategoryName());
            categoryToUpdate.setLibraryCategoryUUID(UUID.randomUUID().toString());
            libraryCategoryRepository.save(categoryToUpdate);
//        categoryToUpdate.setBook(createLibraryCategoryRequest.getBook());
            updateLibraryCategoryResponse.setStatusCode(200);
            updateLibraryCategoryResponse.setMessage("Library Category Updated");
            updateLibraryCategoryResponse.setLibraryCategory(categoryToUpdate);
            return updateLibraryCategoryResponse;
        } catch (Exception e) {
            e.printStackTrace();
            updateLibraryCategoryResponse.setMessage("There is a problem with the server,try again later!!");
            updateLibraryCategoryResponse.setStatusCode(500);
            return updateLibraryCategoryResponse;
        }
    }

    @Override
    public DeleteLibraryCategoryResponse deleteLibraryCategory(Long id) {
        DeleteLibraryCategoryResponse deleteLibraryCategoryResponse = new DeleteLibraryCategoryResponse();
        Optional<LibraryCategory> libraryCategory = libraryCategoryRepository.findById(id);
        if(libraryCategory.isEmpty()) {
            deleteLibraryCategoryResponse.setStatusCode(404);
            deleteLibraryCategoryResponse.setMessage("Library Category To Delete Not Found");
            return deleteLibraryCategoryResponse;
        }
        libraryCategory.get();
        libraryCategoryRepository.delete(libraryCategory.get());
        deleteLibraryCategoryResponse.setStatusCode(200);
        deleteLibraryCategoryResponse.setMessage("Library Category Deleted");
        return deleteLibraryCategoryResponse;
    }

    @Override
    public GetLibraryCategoryResponse getLibraryCategoryByName(String categoryName) {
        GetLibraryCategoryResponse getLibraryCategoryResponse = new GetLibraryCategoryResponse();
        try {
            LibraryCategory libraryCategory = libraryCategoryRepository.findLibraryCategoriesByCategoryName(categoryName)
                    .orElseThrow(() -> new RuntimeException("Library Category Not Found"));
            getLibraryCategoryResponse.setStatusCode(200);
            getLibraryCategoryResponse.setMessage("Library Category Found");
            getLibraryCategoryResponse.setLibraryCategory(libraryCategory);
            return getLibraryCategoryResponse;
        } catch (RuntimeException e) {
            getLibraryCategoryResponse.setStatusCode(500);
            getLibraryCategoryResponse.setMessage("Error Occurred");
            getLibraryCategoryResponse.setLibraryCategory(null);
        }
        return getLibraryCategoryResponse;
    }

    @Override
    public GetLibraryCategoryResponse getListOfBooksInCategory() {
        GetLibraryCategoryResponse getLibraryCategoryResponse = new GetLibraryCategoryResponse();
        List<Book> bookList = bookRepository.findAll();
        for(Book book : bookList) {
            book.getCategory().setCategoryName(book.getCategory().getCategoryName());
            bookRepository.save(book);
            getLibraryCategoryResponse.setStatusCode(200);
            getLibraryCategoryResponse.setMessage("Book in Library Category Found");
        }
        return getLibraryCategoryResponse;
    }


}
