package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.*;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Service
@Transactional
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;
    private final LibraryCategoryRepository libraryCategoryRepository;
    private  final UserRepository userRepository;
    private final LibraryRepository libraryRepository;
    private final LoanRepository loanRepository;

    public BookServiceImpl(BookRepository  bookRepository, LibraryCategoryRepository libraryCategoryRepository, UserRepository userRepository, LibraryRepository libraryRepository, LoanRepository loanRepository, LoanRepository loanRepository1) {
        this.bookRepository = bookRepository;
        this.libraryCategoryRepository = libraryCategoryRepository;
        this.userRepository = userRepository;
        this.libraryRepository = libraryRepository;
        this.loanRepository = loanRepository1;
    }

    @Override
    public CreateBookResponse createBook(CreateBookRequest createBookRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        CreateBookResponse createBookResponse = new CreateBookResponse();
        try {
            // Find the user registering the book
            Optional<User> bookUser = userRepository.findById(createBookRequest.getUserId());
            // Check whether a book with this title already exists
            Optional<Book> bookToCreate = bookRepository.findBookByTitle(createBookRequest.getTitle());
            // Check whether the library exists
            Optional<Library> library = libraryRepository.findLibrariesByLibraryName(createBookRequest.getLibraryName());
            //check whether the category exists
            LibraryCategory libraryCategory = libraryCategoryRepository.findById(createBookRequest.getLibraryCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            // Check if the user exists
            if(bookUser.isEmpty()){
                createBookResponse.setStatusCode(400);
                createBookResponse.setMessage("User does not exist");
                return createBookResponse;
            }
            // Check if the book already exists
            if(bookToCreate.isPresent()) {
                createBookResponse.setStatusCode(409);
                createBookResponse.setMessage("Book already exists");
                createBookResponse.setData(bookToCreate);
                return createBookResponse;
            }
            //  Check duplicate ISBN
            String isbn = createBookRequest.getIsbn();

            if (isbn != null && !isbn.isBlank()
                    && bookRepository.existsByIsbnIgnoreCase(isbn.trim())) {
                createBookResponse.setStatusCode(409);
                createBookResponse.setMessage(
                        "A book with this ISBN already exists");
                return createBookResponse;
            }

            if(library.isEmpty()) {
                createBookResponse.setStatusCode(404);
                createBookResponse.setMessage("Library does not exist");
                return createBookResponse;
            }

            Library libraryToCreate = library.get();
            User user = bookUser.get();
            // Create a new book
            Book book = Book.builder()
                    .title(createBookRequest.getTitle())
                    .author(createBookRequest.getAuthor())
                    .publisher(createBookRequest.getPublisher())
                    .bookUUID(UUID.randomUUID().toString())
                    .isbn(isbn != null ? isbn.trim() : null)
                    .library(libraryToCreate)
                    .registeredBy(user)
                    .status(BookStatus.AVAILABLE)
                    .available(true)
                    .category(libraryCategory)
                    .edition(createBookRequest.getEdition())
                    .build();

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
        try {
            Optional<Book> existingBook = bookRepository.findById(id);
            if (existingBook.isEmpty()) {
                getBookResponse.setStatusCode(404);
                getBookResponse.setMessage("Book not found");
                return getBookResponse;
            }
            Book bookToGet = existingBook.get();
            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book found successfully");
            getBookResponse.setBook(bookToGet);
            return getBookResponse;
        } catch (Exception e) {
            e.printStackTrace();
            getBookResponse.setStatusCode(500);
            getBookResponse.setMessage("Internal server error,please try again later");
            return getBookResponse;
        }

    }

    @Override
    public GetBookResponse viewAllBooks() {
        GetBookResponse getBookResponse = new GetBookResponse();
        List<Book> bookList = bookRepository.findAll();
        if(bookList.isEmpty()) {
            getBookResponse.setStatusCode(400);
            getBookResponse.setMessage("No books available");
            getBookResponse.setData(new ArrayList<>());
            return getBookResponse;
        }
        getBookResponse.setStatusCode(200);
        getBookResponse.setMessage("Books found successfully");
        getBookResponse.setBookList(bookList);
        return getBookResponse;
    }


    @Override
    public UpdateBookResponse updateBookById(
            CreateBookRequest createBookRequest, Long id) {
        UpdateBookResponse response = new UpdateBookResponse();
        try {
            // 1. Find the existing book
            Optional<Book> bookOptional = bookRepository.findById(id);
            if (bookOptional.isEmpty()) {
                response.setStatusCode(404);
                response.setMessage("Book not found");
                return response;
            }
            Book existingBook = bookOptional.get();
            // 2. Check for duplicate ISBN
            String isbn = createBookRequest.getIsbn();

            if (isbn != null && !isbn.isBlank()
                    && bookRepository.existsByIsbnIgnoreCaseAndIdNot(
                    isbn.trim(), id)) {
                response.setStatusCode(409);
                response.setMessage(
                        "Another book with this ISBN already exists");
                return response;
            }

            // 3. Update basic book information
            existingBook.setTitle(createBookRequest.getTitle().trim());
            existingBook.setAuthor(createBookRequest.getAuthor());
            existingBook.setPublisher(createBookRequest.getPublisher());
            existingBook.setIsbn(
                    isbn != null && !isbn.isBlank() ? isbn.trim() : null);
            existingBook.setEdition(createBookRequest.getEdition());
            // 4. Update category if a new category ID is supplied
            if (createBookRequest.getLibraryCategoryId() != null) {
                LibraryCategory category = libraryCategoryRepository
                        .findById(createBookRequest.getLibraryCategoryId())
                        .orElseThrow(() ->
                                new RuntimeException("Category not found"));
                existingBook.setCategory(category);
            }

            bookRepository.save(existingBook);
            response.setStatusCode(200);
            response.setMessage("Book updated successfully");
            response.setBook(existingBook);
            return response;

        } catch (RuntimeException e) {

            e.printStackTrace();

            response.setStatusCode(500);
            response.setMessage(e.getMessage());

            return response;
        }
    }


    @Override
    public DeleteBookResponse deleteBook( Long id) {
        DeleteBookResponse deleteBookResponse = new DeleteBookResponse();
        try {
            Optional<Book> existingBook = bookRepository.findById(id);
            if(existingBook.isEmpty()) {
                deleteBookResponse.setStatusCode(400);
                deleteBookResponse.setMessage("Book not found");
                return deleteBookResponse;
            }
            Book bookToDelete = existingBook.get();

            boolean hasActiveLoan = loanRepository.existsByBook_IdAndIsReturnedBookFalse(bookToDelete.getId());

            if(hasActiveLoan) {
                deleteBookResponse.setStatusCode(400);
                deleteBookResponse.setMessage("Book cannot be deleted as it is currently loaned");
                return deleteBookResponse;
            }
            if(bookToDelete.getStatus().equals(BookStatus.RESERVED)) {
                deleteBookResponse.setStatusCode(400);
                deleteBookResponse.setMessage("Book cannot be deleted as it is currently reserved");
                return deleteBookResponse;
            }
            bookRepository.delete(bookToDelete);
            deleteBookResponse.setStatusCode(200);
            deleteBookResponse.setMessage("Book deleted successfully");
            return deleteBookResponse;
        } catch (Exception e) {
            deleteBookResponse.setStatusCode(500);
            deleteBookResponse.setMessage("Internal server error,please try again later");
            return deleteBookResponse;
        }
    }

    @Override
    public GetUserResponse viewAvailableBooks() {
        GetUserResponse getUserResponse = new GetUserResponse();
        List<Book> books = bookRepository.findByStatusAndAvailableTrue(BookStatus.AVAILABLE);
        if (books.isEmpty()) {
            getUserResponse.setStatusCode(400);
            getUserResponse.setMessage("No books available");
            getUserResponse.setData(new ArrayList<>());
            return getUserResponse;
        }

        List<BookResponse> bookResponses = books.stream()
                .map(book -> new BookResponse(
                        book.getId(),
                        book.getTitle(),
                        book.getAuthor(),
                        book.getPublisher(),
                        book.getIsbn(),
                        book.getStatus(),
                        book.getEdition(),
                        book.isAvailable(),
                        book.getBookUUID(),
                        book.getCategory()
                                != null
                        ? book.getCategory().getId() : null
                ))
                .toList();

        getUserResponse.setStatusCode(200);
        getUserResponse.setMessage("Available books found successfully");
        getUserResponse.setData(bookResponses);

        return getUserResponse;
    }

    @Override
    public GetBookResponse searchBook(String keyword) {
        GetBookResponse getBookResponse = new GetBookResponse();
        try {

            if(keyword == null || keyword.isBlank()) {
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Please enter a valid keyword to search for books");
                return getBookResponse;
            }
            List<Book> book = bookRepository.searchBookByKeyword(keyword.trim());
            if(book.isEmpty()) {
                getBookResponse.setStatusCode(404);
                getBookResponse.setMessage("No book found matching " + keyword + "keyword");
                getBookResponse.setData(new ArrayList<>());
                return getBookResponse;
            }

            getBookResponse.setStatusCode(200);
            getBookResponse.setMessage("Book found successfully");
            getBookResponse.setData(book);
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

        try {
            if(author == null || author.isBlank()) {
                getBookResponse.setStatusCode(400);
                getBookResponse.setMessage("Please enter a valid author to search for books");
                return getBookResponse;
            }
            List<Book> book = bookRepository.searchBookByAuthor(author.trim());
            if(book.isEmpty()) {
                getBookResponse.setStatusCode(404);
                getBookResponse.setMessage("No book found matching " + author + "author");
                getBookResponse.setData(new ArrayList<>());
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
                getBookResponse.setMessage("Book or user not found!");
                return getBookResponse;
            }
            Book bookToReserve = book.get();
            User userToReserve = user.get();
            if(!bookToReserve.getStatus().equals(BookStatus.AVAILABLE) || !bookToReserve.isAvailable()) {
                getBookResponse.setStatusCode(409);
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

