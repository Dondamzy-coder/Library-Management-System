//package com.codewithdondamzy.librarymanagementsystem.service;
//
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibrarianRequest;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLibrarianResponse;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLibrarianResponse;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLibrarianResponse;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLibrarianResponse;
//import com.codewithdondamzy.librarymanagementsystem.models.*;
//import com.codewithdondamzy.librarymanagementsystem.repository.*;
//import org.springframework.stereotype.Service;
//
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//@Service
//public class LibrarianServiceImpl implements LibrarianService {
//    private final LibrarianRepository librarianRepository;
//    private final BookRepository bookRepository;
//    private final LoanRepository loanRepository;
//    private final UserRepository userRepository;
//    private final LibraryCategoryRepository libraryCategoryRepository;
//    private final LibraryRepository libraryRepository;
//    private FineRepository fineRepository;
//
//    public LibrarianServiceImpl(LibrarianRepository librarianRepository, BookRepository bookRepository, LoanRepository loanRepository, UserRepository userRepository, LibraryCategoryRepository libraryCategoryRepository, LibraryRepository libraryRepository) {
//        this.librarianRepository = librarianRepository;
//        this.bookRepository = bookRepository;
//        this.loanRepository = loanRepository;
//        this.userRepository = userRepository;
//        this.libraryCategoryRepository = libraryCategoryRepository;
//        this.libraryRepository = libraryRepository;
//    }
//
//    @Override
//    public CreateLibrarianResponse createLibrarian(CreateLibrarianRequest createLibrarianRequest) {
//        CreateLibrarianResponse createLibrarianResponse = new CreateLibrarianResponse();
//        Optional<Library> library = libraryRepository.findLibrariesByLibraryName(createLibrarianRequest.getLibraryName());
//        Optional<Librarian> newLibrarian = librarianRepository.findLibrarianByEmail(createLibrarianRequest.getEmail());
//        if(newLibrarian.isPresent()) {
//            createLibrarianResponse.setStatusCode(400);
//            createLibrarianResponse.setMessage("There is already a librarian with the same email address.");
//            return createLibrarianResponse;
//        }
//        if(library.isPresent()) {
//            createLibrarianResponse.setStatusCode(400);
//            createLibrarianResponse.setMessage("This library already exist and has a librarian");
//            return createLibrarianResponse;
//        }
//        Librarian librarian = Librarian.builder()
//                .firstName(createLibrarianRequest.getFirstName())
//                .lastName(createLibrarianRequest.getLastName())
//                .email(createLibrarianRequest.getEmail())
//                .password(createLibrarianRequest.getPassword())
//                .librarianUUID(UUID.randomUUID().toString())
//                .library(createLibrarianRequest.getLibraryName())
//                .build();
////        librarian.setFirstName(createLibrarianRequest.getFirstName());
////        librarian.setLastName(createLibrarianRequest.getLastName());
////        librarian.setEmail(createLibrarianRequest.getEmail());
////        librarian.setLibrary(createLibrarianRequest.getLibraryName());
////        librarian.setLibrarianUUID(UUID.randomUUID().toString());
//        createLibrarianResponse.setStatusCode(200);
//        createLibrarianResponse.setMessage("Librarian created successfully!!");
//        createLibrarianResponse.setLibrarianInfo(librarian);
//        librarianRepository.save(librarian);
//        return createLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse getLibrarianById(Long id) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        Optional<Librarian> existingLibrarian = librarianRepository.findById(id);
//        if(existingLibrarian.isEmpty()) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("Librarian with id" + id + "not found");
//            return getLibrarianResponse;
//        }
//        Librarian librarianToGet = existingLibrarian.get();
//        getLibrarianResponse.setStatusCode(200);
//        getLibrarianResponse.setMessage("Librarian gotten successfully");
//        getLibrarianResponse.setLibrarian(librarianToGet);
//        return getLibrarianResponse;
//    }
//
//    @Override
//    public UpdateLibrarianResponse updateLibrarian(CreateLibrarianRequest createLibrarianRequest, Long id) {
//        UpdateLibrarianResponse updateLibrarianResponse = new UpdateLibrarianResponse();
//        Optional<Librarian> existingLibrarian = librarianRepository.findById(id);
//        if(existingLibrarian.isEmpty()){
//            updateLibrarianResponse.setStatusCode(404);
//            updateLibrarianResponse.setMessage("Librarian with id " + id + " not found");
//            return updateLibrarianResponse;
//        }
//        Librarian librarianToUpdate = existingLibrarian.get();
//        librarianToUpdate.setFirstName(createLibrarianRequest.getFirstName());
//        librarianToUpdate.setLastName(createLibrarianRequest.getLastName());
//        librarianToUpdate.setEmail(createLibrarianRequest.getEmail());
//        librarianRepository.save(librarianToUpdate);
//        updateLibrarianResponse.setStatusCode(200);
//        updateLibrarianResponse.setMessage("Librarian updated successfully!!");
//        updateLibrarianResponse.setUpdatedLibrarianInfo(librarianToUpdate);
//        return updateLibrarianResponse;
//    }
//
//    @Override
//    public DeleteLibrarianResponse deleteLibrarianById(Long id) {
//        DeleteLibrarianResponse deleteLibrarianResponse =  new DeleteLibrarianResponse();
//        try {
//            Optional<Librarian> existingLibrarian = librarianRepository.findById(id);
//            if(existingLibrarian.isEmpty()) {
//                deleteLibrarianResponse.setStatusCode(404);
//                deleteLibrarianResponse.setMessage("Librarian to delete not found");
//                return deleteLibrarianResponse;
//            } else {
//                Librarian librarianToDelete = existingLibrarian.get();
//                librarianRepository.delete(librarianToDelete);
//            }
//            deleteLibrarianResponse.setStatusCode(200);
//            deleteLibrarianResponse.setMessage("Librarian deleted successfully!!");
//            return deleteLibrarianResponse;
//        } catch (Exception e) {
//            deleteLibrarianResponse.setStatusCode(500);
//            deleteLibrarianResponse.setMessage("Invalid input");
//            return deleteLibrarianResponse;
//        }
//    }
//
//    @Override
//    public CreateLibrarianResponse addBook(CreateBookRequest createBookRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest) {
//        CreateLibrarianResponse createLibrarianResponse = new CreateLibrarianResponse();
//        Optional<Book> newBook = bookRepository.findBookByTitle(createBookRequest.getTitle());
//        Optional<LibraryCategory> bookLibraryCategory = libraryCategoryRepository.
//                findLibraryCategoriesByCategoryName(createLibraryCategoryRequest.getCategoryName());
//        if(newBook.isPresent()) {
//            createLibrarianResponse.setStatusCode(400);
//            createLibrarianResponse.setMessage("This book exist already in the library,cannot be added again");
//            return createLibrarianResponse;
//        }
//        if(bookLibraryCategory.isEmpty()) {
//            createLibrarianResponse.setStatusCode(400);
//            createLibrarianResponse.setMessage("This category exist already in the library");
//            return createLibrarianResponse;
//        }
//        LibraryCategory libraryCategory = bookLibraryCategory.get();
//        Book book = Book.builder()
//                .title(createBookRequest.getTitle())
//                .author(createBookRequest.getAuthor())
//                .publisher(createBookRequest.getPublisher())
//                .isbn(createBookRequest.getIsbn())
//                .edition(createBookRequest.getEdition())
//                .status(createBookRequest.getStatus())
//                .libraryCategory(libraryCategory)
//                .build();
////        book.setAuthor(createBookRequest.getAuthor());
////        book.setTitle(createBookRequest.getTitle());
////        book.setPublisher(createBookRequest.getPublisher());
////        book.setIsbn(createBookRequest.getIsbn());
//        bookRepository.save(book);
//        createLibrarianResponse.setStatusCode(200);
//        createLibrarianResponse.setMessage("Book added successfully!!");
//        return createLibrarianResponse;
//    }
//
//    @Override
//    public DeleteLibrarianResponse deleteBookById(Long id) {
//        DeleteLibrarianResponse deleteLibrarianResponse = new DeleteLibrarianResponse();
//        Optional<Book> existingBook = bookRepository.findById(id);
//        if(existingBook.isEmpty()) {
//            deleteLibrarianResponse.setStatusCode(404);
//            deleteLibrarianResponse.setMessage("Book to delete not found");
//            return deleteLibrarianResponse;
//        }
//        Book bookToDelete = existingBook.get();
//        bookRepository.delete(bookToDelete);
//        deleteLibrarianResponse.setStatusCode(200);
//        deleteLibrarianResponse.setMessage("Book deleted successfully!!");
//        return deleteLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse receiveBook(Long userId, Long id) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        User userToReturnBook = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
//        Book bookToReceive = bookRepository.findById(id).orElseThrow(() -> new RuntimeException("Book not found"));
//
//        if(!bookToReceive.getStatus().equals(BookStatus.AVAILABLE)) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("Book with id " + id + " not available");
//            return getLibrarianResponse;
//        }
////        update book status
//        bookToReceive.setStatus(BookStatus.AVAILABLE);
//        bookRepository.save(bookToReceive);
////        update user status
//        getLibrarianResponse.setStatusCode(200);
//        getLibrarianResponse.setMessage("Book received successfully!!");
//        return getLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse manageUser(String emailAddress) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        User existingUser = userRepository.findUserByEmailAddress(emailAddress).orElseThrow(()
//                -> new RuntimeException("User not found"));
//        if(!existingUser.getUserMembershipType().equals(UserMembershipType.STAFF) &&
//                existingUser.getUserMembershipType().equals(UserMembershipType.STUDENT)) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("User with email " + emailAddress + " not found");
//            return getLibrarianResponse;
//        }
//        existingUser.setUserMembershipType(UserMembershipType.GUEST);
//        userRepository.save(existingUser);
//        getLibrarianResponse.setStatusCode(200);
//        getLibrarianResponse.setMessage("User managed successfully!!");
//        return getLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse issueBookById(Long id) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        Optional<Book>  existingBook = bookRepository.findBookById(id);
//        if(existingBook.isEmpty()) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("Book with id " + id + " not found");
//            return getLibrarianResponse;
//        }
//        Book bookToIssue = existingBook.get();
//        if(!bookToIssue.isAvailable()) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("Book with id " + id + " not available");
//            return getLibrarianResponse;
//        }
//        bookToIssue.setAvailable(false);
//        bookRepository.save(bookToIssue);
//        getLibrarianResponse.setStatusCode(200);
//        getLibrarianResponse.setMessage("Book issued successfully!!");
//        getLibrarianResponse.setBookTitle(bookToIssue.getTitle());
//        return getLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse returnBookById(Long id) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        Optional<Book> borrowedBook = bookRepository.findBookById(id);
//        if(borrowedBook.isEmpty()) {
//            getLibrarianResponse.setStatusCode(400);
//            getLibrarianResponse.setMessage("Book with id " + id + " not found");
//            return getLibrarianResponse;
//        }
//        Book bookToReturn = borrowedBook.get();
//        if(!bookToReturn.isAvailable()) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("Book with id " + id + " not available");
//            return getLibrarianResponse;
//        } else {
//            getLibrarianResponse.setStatusCode(200);
//            getLibrarianResponse.setMessage("Book with id " + id + " returned successfully!!");
//            return getLibrarianResponse;
//        }
//    }
//
//    @Override
//    public GetLibrarianResponse getBookByTitle(String title) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        try {
//            Optional<Book> bookToSearch = bookRepository.findBookByTitle(title);
//            if(bookToSearch.isEmpty()) {
//                getLibrarianResponse.setStatusCode(404);
//                getLibrarianResponse.setMessage("Book with title " + getBookByTitle(title) + " not found");
//                return getLibrarianResponse;
//            }
//            Book bookToGet = bookToSearch.get();
//            getLibrarianResponse.setStatusCode(200);
//            getLibrarianResponse.setMessage("Book found successfully!!");
//            getLibrarianResponse.setBookTitle(String.valueOf(bookToGet));
//            return getLibrarianResponse;
//        } catch (Exception e) {
//            getLibrarianResponse.setStatusCode(500);
//            getLibrarianResponse.setMessage("Error occurred while searching for book");
//            return getLibrarianResponse;
//        }
//    }
//
//    @Override
//    public GetLibrarianResponse getLibrarianByNameOfLibrary(String libraryName) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        Optional<Librarian> existingLibrarian = librarianRepository.findLibrarianByLibrary(libraryName);
//        if(existingLibrarian.isEmpty()) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("Librarian in such library found!!");
//            return getLibrarianResponse;
//        }
//        Librarian librarian = existingLibrarian.get();
//        getLibrarianResponse.setStatusCode(404);
//        getLibrarianResponse.setMessage("Librarian found by library name");
//        getLibrarianResponse.setLibrarian(librarian);
//        return getLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse checkFine() {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        double amount = 0.0;
//        try {
//            List<Loan> loanList = loanRepository.findByFineAmountGreaterThan(amount);
//            if(loanList.isEmpty()) {
//                getLibrarianResponse.setStatusCode(400);
//                getLibrarianResponse.setMessage("No user with pending fines");
//                return getLibrarianResponse;
//            }
//            Loan fineToGet = loanList.get(50000);
//            getLibrarianResponse.setStatusCode(200);
//            getLibrarianResponse.setMessage("Fine gotten");
//            getLibrarianResponse.setLoan(fineToGet);
//            return getLibrarianResponse;
//        } catch (Exception e) {
//            getLibrarianResponse.setStatusCode(500);
//            getLibrarianResponse.setMessage("Invalid");
//            return getLibrarianResponse;
//        }
//    }
//
//    @Override
//    public GetLibrarianResponse organiseInventory(String category) {
//        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
//        Optional<LibraryCategory> libraryCategory = libraryCategoryRepository.findLibraryCategoriesByCategoryName(category);
//        if(libraryCategory.isEmpty()) {
//            getLibrarianResponse.setStatusCode(404);
//            getLibrarianResponse.setMessage("No library inventory found!!");
//        }
//
//        getLibrarianResponse.setStatusCode(200);
//        getLibrarianResponse.setMessage("Library inventory organized successfully!!");
//        getLibrarianResponse.setData(libraryCategory);
//        return getLibrarianResponse;
//    }
//
//    @Override
//    public GetLibrarianResponse calculateFine(Long userId, Long fineId, Long loanId) {
//        return null;
//    }
//
////    @Override
////    public GetLibrarianResponse calculateFine(Long userId,Long fineId,Long loanId) {
////        GetLibrarianResponse getLibrarianResponse = new GetLibrarianResponse();
////        Optional<User> user = userRepository.findById(userId);
////        Optional<Fine> fine = fineRepository.findById(fineId);
////        Loan loan = loanRepository.findById(loanId).orElseThrow(()
////                -> new RuntimeException("Loan with id " + loanId + " not found"));
////        if(user.isPresent() && !fine.getUserId().getId().equals(user.get().getId())) {
////            getLibrarianResponse.setStatusCode(404);
////            getLibrarianResponse.setMessage("User does not have a fine");
////            return getLibrarianResponse;
////        }
////       long daysOverdue = ChronoUnit.DAYS.between(loan.getLoanDate(),loan.getReturnDate() != null?
////               loan.getReturnDate() : java.time.LocalDate.now());
////            if(daysOverdue <= 0) {
////                return getLibrarianResponse;
////        }
////            double fineAmount = daysOverdue * loan.getFineAmount();
////            loan.setFineAmount(fineAmount);
////            fineRepository.save(fine);
////        return getLibrarianResponse;
////    }
//}
