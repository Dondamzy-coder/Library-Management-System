package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.*;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final LibraryCategoryRepository libraryCategoryRepository;
    private  final UserRepository userRepository;
    private final LibraryRepository libraryRepository;

    public BookServiceImpl(BookRepository  bookRepository, LibraryCategoryRepository libraryCategoryRepository, UserRepository userRepository, LibraryRepository libraryRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.libraryCategoryRepository = libraryCategoryRepository;
        this.userRepository = userRepository;
        this.libraryRepository = libraryRepository;
    }

    @Override
    public CreateBookResponse createBook(CreateBookRequest createBookRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        CreateBookResponse createBookResponse = new CreateBookResponse();
        try {
            Optional<User> bookUser = userRepository.findById(createBookRequest.getUserId());
            Optional<Book> bookToCreate = bookRepository.findBookByTitle(createBookRequest.getTitle());
            Optional<Library> library = libraryRepository.findLibrariesByLibraryName(createBookRequest.getLibraryName());
            LibraryCategory libraryCategory = libraryCategoryRepository.findById(createBookRequest.getLibraryCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            if(bookUser.isEmpty()){
                createBookResponse.setStatusCode(400);
                createBookResponse.setMessage("User does not exist");
                return createBookResponse;
            }
            if(bookToCreate.isPresent()) {
                createBookResponse.setStatusCode(404);
                createBookResponse.setMessage("Book already exists");
                createBookResponse.setData(bookToCreate);
                return createBookResponse;
            }
            if(library.isEmpty()) {
                createBookResponse.setStatusCode(404);
                createBookResponse.setMessage("Library does not exist");
                return createBookResponse;
            }
            Library libraryToCreate = library.get();
            User user = bookUser.get();
            Book book = Book.builder()
                    .title(createBookRequest.getTitle())
                    .author(createBookRequest.getAuthor())
                    .publisher(createBookRequest.getPublisher())
                    .bookUUID(UUID.randomUUID().toString())
                    .isbn(createBookRequest.getIsbn())
                    .library(libraryToCreate)
                    .status(createBookRequest.getStatus())
                    .user(user)
     //               .user(createBookRequest.getUser())
                    .available(true)
                    .category(libraryCategory)
                    .edition(createBookRequest.getEdition())
                    .build();
//        Book book = new Book();
//        book.setTitle(createBookRequest.getTitle());
//        book.setAuthor(createBookRequest.getAuthor());
//        book.setPublisher(createBookRequest.getPublisher());
//        book.setIsbn(createBookRequest.getIsbn());
//        book.setBookUUID(UUID.randomUUID().toString());
//
//        book.setStatus(createBookRequest.getStatus());
//        book.setLibraryCategory(libraryCategory);
//        book.setAvailable(true);
//        book.setBookUUID(UUID.randomUUID().toString());
            bookRepository.save(book);
            createBookResponse.setStatusCode(200);
            createBookResponse.setMessage("Book created successfully");
            createBookResponse.setData(book);
            createBookResponse.setEdition(createBookRequest.getEdition());
            return createBookResponse;
        } catch (RuntimeException e) {
            e.printStackTrace();
            createBookResponse.setStatusCode(500);
            createBookResponse.setMessage("Internal server error,please try again later");
            return createBookResponse;
        }
    }

    @Override
    public GetBookResponse getBookById(Long id) {
        GetBookResponse getBookResponse = new GetBookResponse();
        Optional<Book> existingBook = bookRepository.findById(id);
        if (existingBook.isEmpty()) {
            getBookResponse.setStatusCode(400);
            getBookResponse.setMessage("Book not found");
            return getBookResponse;
        }
        Book bookToGet = existingBook.get();
        getBookResponse.setStatusCode(200);
        getBookResponse.setMessage("Book found successfully");
        getBookResponse.setBook(bookToGet);
        return getBookResponse;

    }


    @Override
    public UpdateBookResponse updateBookById(CreateBookRequest createBookRequest, Long id) {
        UpdateBookResponse updateBookResponse = new UpdateBookResponse();
        try {
            LibraryCategory libraryCategory = libraryCategoryRepository.findById(createBookRequest.getLibraryCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            User existingUser = userRepository.findById(createBookRequest.getUserId()).orElseThrow(()
                    -> new RuntimeException("User not found"));
            Book existingBook = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Book not found"));

            Book bookToUpdate = Book.builder()
                    .title(createBookRequest.getTitle())
                    .author(createBookRequest.getAuthor())
                    .bookUUID(UUID.randomUUID().toString())
                    .publisher(createBookRequest.getPublisher())
                    .isbn(createBookRequest.getIsbn())
                    .status(createBookRequest.getStatus())
                    .available(true)
                    .user(existingUser)
                    .edition(createBookRequest.getEdition())
                    .category(libraryCategory)
                    .build();
            bookRepository.save(bookToUpdate);
            updateBookResponse.setStatusCode(200);
            updateBookResponse.setMessage("Book updated successfully");
            updateBookResponse.setBook(bookToUpdate);
            return updateBookResponse;
        } catch (RuntimeException e) {
            e.printStackTrace();
            updateBookResponse.setStatusCode(500);
            updateBookResponse.setMessage("unexpected error occur,try again later!!!");
            return updateBookResponse;
        }
    }

    @Override
    public DeleteBookResponse deleteBook( Long id) {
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
        List<Book> books = bookRepository.findAll();  // make sure this return List<Book>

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
        try {
            List<Book> book = bookRepository.searchBookByKeyword(keyword);
            if(keyword == null || book.isEmpty()) {
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Book not found");
                return getBookResponse;
            }
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book found successfully");
            getBookResponse.setData(book);
            getBookResponse.setStatus(book.get(0).getStatus());
            getBookResponse.setBookList(book);
            return getBookResponse;
        } catch (Exception e) {
            getBookResponse.setStatusCode(500);
            getBookResponse.setMessage("Internal server error,please try again later");
            return getBookResponse;
        }
    }

    @Override
    public GetBookResponse searchBookByKeyword(String author) {
        GetBookResponse getBookResponse = new GetBookResponse();
        List<Book> book = bookRepository.searchBookByAuthor(author);
        try {
            if(author == null || book.isEmpty()) {
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Book by author " + author + " not found");
                return getBookResponse;
            }
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book by author " + author + " found successfully");
            getBookResponse.setData(book);
            return getBookResponse;
        } catch (Exception e) {
            getBookResponse.setStatusCode(500);
            getBookResponse.setMessage("Internal server error,please try again later");
            return getBookResponse;
        }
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
            getBookResponse.setStatus(BookStatus.AVAILABLE);
            getBookResponse.setUser(book.get().getUser());
            return getBookResponse;
        } catch (Exception e) {
            getBookResponse.setStatusCode(500);
            getBookResponse.setMessage("Internal server error,please try again later");
            return getBookResponse;
        }
    }

    @Override
    public GetBookResponse reserveBook(Long id,Long userId) {
        GetBookResponse getBookResponse = new GetBookResponse();
        try {
            Optional<Book> book = bookRepository.findBookById(id);
            Optional<User> user = userRepository.findUserById(userId);
            if(book.isEmpty() || user.isEmpty()){
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Book or user not found,cannot be reserved!");
                return getBookResponse;
            }
            Book bookToReserve = book.get();
            User userToReserve = user.get();
            if(!bookToReserve.getStatus().equals(BookStatus.AVAILABLE)) {
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Book is currently not available for reservation!!");
                return getBookResponse;
            }
            bookToReserve.setStatus(BookStatus.RESERVED);
            bookToReserve.setUser(userToReserve);
            bookRepository.save(bookToReserve);
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book has been reserved successfully for " + userToReserve.getFirstName());
            getBookResponse.setUser(userToReserve);
            getBookResponse.setBook(bookToReserve);
            return getBookResponse;
        } catch (Exception e) {
            e.printStackTrace();
            getBookResponse.setStatusCode(500);
            getBookResponse.setMessage("Something unexpected happened,please try again later");
            return getBookResponse;
        }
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

