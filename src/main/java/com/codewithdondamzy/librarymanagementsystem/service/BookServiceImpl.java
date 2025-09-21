package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.*;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LibraryCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final LibraryCategoryRepository libraryCategoryRepository;

    public BookServiceImpl(BookRepository  bookRepository,LibraryCategoryRepository libraryCategoryRepository) {
        this.bookRepository = bookRepository;
        this.libraryCategoryRepository = libraryCategoryRepository;
    }

    @Override
    public CreateBookResponse createBook(CreateBookRequest createBookRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        CreateBookResponse createBookResponse = new CreateBookResponse();
        Optional<Book> bookToCreate = bookRepository.findBookByTitle(createBookRequest.getTitle());
       LibraryCategory libraryCategory = libraryCategoryRepository.findById(createBookRequest.getLibraryCategoryId())
               .orElseThrow(() -> new RuntimeException("Category not found"));
       if(bookToCreate.isPresent()) {
           createBookResponse.setStatusCode(404);
           createBookResponse.setMessage("Book already exists");
           return createBookResponse;
       }
        Book book = new Book();
        book.setTitle(createBookRequest.getTitle());
        book.setAuthor(createBookRequest.getAuthor());
        book.setPublisher(createBookRequest.getPublisher());
        book.setIsbn(createBookRequest.getIsbn());
        book.setStatus(createBookRequest.getStatus());
        book.setLibraryCategory(libraryCategory);
        book.setAvailable(true);
        book.setBookUUID(UUID.randomUUID().toString());
        bookRepository.save(book);
        createBookResponse.setStatusCode(200);
        createBookResponse.setMessage("Book created successfully");
        createBookResponse.setBookInfo(book);
        return createBookResponse;
    }

    @Override
    public GetBookResponse getBookById(Long id) {
        GetBookResponse getBookResponse = new GetBookResponse();
        Optional<Book> existingBook = bookRepository.findById(id);
        if (existingBook.isEmpty()) {
            getBookResponse.setStatusCode(400);
            getBookResponse.setMessage("Book not found");
        }
        if (existingBook.isPresent()) {
            Book bookToGet = existingBook.get();
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book found successfully");
            getBookResponse.setBook(bookToGet);
            return getBookResponse;
        }
        return getBookResponse;
    }


    @Override
    public UpdateBookResponse updateBookById(CreateBookRequest createBookRequest, Long id) {
        UpdateBookResponse updateBookResponse = new UpdateBookResponse();
        LibraryCategory libraryCategory = libraryCategoryRepository.findById(createBookRequest.getLibraryCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));
        Optional<Book> existingBook = bookRepository.findById(id);
        if(existingBook.isEmpty()) {
            updateBookResponse.setStatusCode(400);
            updateBookResponse.setMessage("Book not found");
            return updateBookResponse;
        }
        Book bookToUpdate = existingBook.get();
        bookToUpdate.setTitle(createBookRequest.getTitle());
        bookToUpdate.setAuthor(createBookRequest.getAuthor());
        bookToUpdate.setPublisher(createBookRequest.getPublisher());
        bookToUpdate.setIsbn(createBookRequest.getIsbn());
        bookToUpdate.setLibraryCategory(libraryCategory);
        bookToUpdate.setAvailable(true);
        bookRepository.save(bookToUpdate);
        updateBookResponse.setStatusCode(200);
        updateBookResponse.setMessage("Book updated successfully");
        updateBookResponse.setBook(bookToUpdate);
        return updateBookResponse;
    }

    @Override
    public DeleteBookResponse deleteBook(CreateBookRequest createBookRequest, Long id) {
        DeleteBookResponse deleteBookResponse = new DeleteBookResponse();
        Optional<Book> existingBook = bookRepository.findById(id);
        if(existingBook.isEmpty()) {
            deleteBookResponse.setStatusCode(400);
            deleteBookResponse.setMessage("Book not found");
            return deleteBookResponse;
        }
        Book bookToDelete = existingBook.get();
        bookRepository.delete(bookToDelete);
        deleteBookResponse.setStatusCode(200);
        deleteBookResponse.setMessage("Book deleted successfully");
        return deleteBookResponse;
    }
    @Override
    public GetUserResponse viewAvailableBooks() {
        GetUserResponse getUserResponse = new GetUserResponse();
        List<Book> books = bookRepository.findAll();// make sure this returns List<Book>

        if(books.isEmpty()) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("No books available");
            return getUserResponse;
        }
        List<Book> alLBooks = new ArrayList<>(books);
        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("Available books found successfully");
        getUserResponse.setData(alLBooks);
        return getUserResponse;
    }

    @Override
    public GetBookResponse searchBook(String keyword) {
        GetBookResponse getBookResponse = new GetBookResponse();
        List<Book> book = bookRepository.searchBookByKeyword(keyword);
        if(keyword == null ||book.isEmpty()) {
            getBookResponse.setStatusCode(400);
            getBookResponse.setMessage("Book not found");
            return getBookResponse;
        }
        getBookResponse.setStatusCode(200);
        getBookResponse.setMessage("Book found successfully");
        getBookResponse.setBookList(book);
        return getBookResponse;
    }

    @Override
    public GetBookResponse getBookStatus(Long id) {
        GetBookResponse getBookResponse = new GetBookResponse();
        try {
            Optional<Book> book = bookRepository.findBookById(id);
            if(book.isPresent() && !book.get().getStatus().equals(BookStatus.AVAILABLE)) {
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Book is currently not available in library!!");
                return getBookResponse;
            }
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book found successfully");
            return getBookResponse;
        } catch (Exception e) {
            getBookResponse.setStatusCode(500);
            getBookResponse.setMessage("Internal server error,please try again later");
            return getBookResponse;
        }
    }

    @Override
    public GetBookResponse reserveBook(Long id, CreateUserRequest createUserRequest) {
        GetBookResponse getBookResponse = new GetBookResponse();
        Optional<Book> book = bookRepository.findBookById(id);
        if(book.isEmpty()){
            getBookResponse.setStatusCode(400);
            getBookResponse.setMessage("Book not found,cannot be reserved!");
            return getBookResponse;
        }
        if(book.get().getStatus().equals(BookStatus.AVAILABLE)) {
            User user = new User();
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book has been reserved successfully for " + user);
            getBookResponse.setUser(user);
        }
        return getBookResponse;
    }
    @Override
    public GetBookResponse returnBook(Long id) {
        GetBookResponse getBookResponse = new GetBookResponse();
        Optional<Book> book = bookRepository.findBookById(id);
        if (book.isEmpty()) {
            getBookResponse.setStatusCode(400);
            getBookResponse.setMessage("Book not found,cannot be returned!");
            return getBookResponse;
        }
            Book bookToReturn = book.get();
            bookRepository.save(bookToReturn);
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book has been returned successfully for " + bookToReturn);
            return getBookResponse;
        }
    }

