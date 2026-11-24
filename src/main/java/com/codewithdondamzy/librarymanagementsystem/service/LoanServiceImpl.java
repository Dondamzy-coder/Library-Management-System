package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.time.LocalDate;
import java.util.Optional;

import java.util.UUID;

@Service
public class LoanServiceImpl implements LoanService {
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final LibraryCategoryRepository libraryCategoryRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;
    private final LibraryRepository libraryRepository;

    public LoanServiceImpl(LoanRepository loanRepository, BookRepository bookRepository,
                           LibraryRepository libraryRepository, LibraryCategoryRepository libraryCategoryRepository, UserRepository userRepository, FineRepository fineRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.libraryCategoryRepository = libraryCategoryRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
        this.libraryRepository = libraryRepository;

    }

    @Override
    public CreateLoanResponse createLoan(CreateLoanRequest createLoanRequest) {

        CreateLoanResponse createLoanResponse = new CreateLoanResponse();
        try {
            Optional<User> userToFind = userRepository.findUserByUserName(createLoanRequest.getUserName());

            Optional<Book> bookToFind = bookRepository.findBookByTitle(createLoanRequest.getBookTitle());
            Optional<LibraryCategory> libraryCategoryToFind = libraryCategoryRepository
                    .findLibraryCategoriesByCategoryName(createLoanRequest.getLibraryCategory());
            if (bookToFind.isEmpty() && userToFind.isEmpty()) {
                createLoanResponse.setStatusCode(400);
                createLoanResponse.setMessage("Book or User not found,loan cannot be created!!");
                return createLoanResponse;
            }
            User user = userToFind.get();
            Book book = bookToFind.get();
            Loan loan = Loan.builder()
                    .loanDate(LocalDate.now())
                    .returnDate(createLoanRequest.getReturnDate())
                    .bookTitle(createLoanRequest.getBookTitle())
                    .loanUUID(UUID.randomUUID().toString())
                    .fineAmount(createLoanRequest.getFineAmount())
                    .libraryCategory(createLoanRequest.getLibraryCategory())
                    .book(book)
                    .user(user)
                    .isReturnedBook(false)
                    .build();
//            loan.setLoanDate(LocalDate.now());
//            loan.setReturnDate(createLoanRequest.getReturnDate());
//            loan.setUserFirstName(createLoanRequest.getUserFirstName());
//            loan.setUserLastName(createLoanRequest.getUserLastName());
//            loan.setBookTitle(createLoanRequest.getBookTitle());
//            loan.setLoanUUID(UUID.randomUUID().toString());
//            loan.setFineAmount(createLoanRequest.getFineAmount());
//            loan.setLibraryCategory(createLoanRequest.getLibraryCategory());
            loanRepository.save(loan);
            createLoanResponse.setStatusCode(200);
            createLoanResponse.setMessage("Loan created successfully");
            createLoanResponse.setLoanDate(LocalDate.now());
            createLoanResponse.setReturnDate(createLoanRequest.getReturnDate());
            createLoanResponse.setLibraryCategory(createLoanRequest.getLibraryCategory());
            return createLoanResponse;
        } catch (Exception e) {
            e.printStackTrace();
            createLoanResponse.setStatusCode(400);
            createLoanResponse.setMessage("Loan could not be created successfully");
            return createLoanResponse;
        }
    }

    @Override
    public GetLoanResponse getLoanById(Long id) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            Optional<Loan> myLoan = loanRepository.findById(id);
            if (myLoan.isPresent()) {
                Loan loanToGet = myLoan.get();
                loanRepository.save(loanToGet);
                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Loan found and gotten successfully");
                getLoanResponse.setLoanAmount(loanToGet.getFineAmount());
                getLoanResponse.setLoan(loanToGet);
                return getLoanResponse;
            } else {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Loan not found");
                return getLoanResponse;
            }
        } catch (Exception e) {
            getLoanResponse.setStatusCode(500);
            getLoanResponse.setMessage("Invalid input");
            return getLoanResponse;
        }
    }

    @Override
    @Transactional
    public GetLoanResponse borrowBookById(Long id, Long userId) {

        GetLoanResponse response = new GetLoanResponse();

        try {

            // 1. Find the book
            Optional<Book> book = bookRepository.findBookById(id);

            if (book.isEmpty()) {
                response.setStatusCode(404);
                response.setMessage("Book not found");
                response.setBookToReturn(null);
                return response;
            }

            Book bookToBorrow = book.get();

            // 2. Find the student attempting to borrow the book
            Optional<User> user = userRepository.findById(userId);

            if (user.isEmpty()) {
                response.setStatusCode(404);
                response.setMessage("User not found");
                return response;
            }

            User userToBorrow = user.get();

            // 3. Check whether the book is already borrowed
            if (bookToBorrow.getStatus() == BookStatus.BORROWED) {
                response.setStatusCode(409);
                response.setMessage("Book has already been borrowed");
                return response;
            }

            // 4. Check whether the book is reserved
            if (bookToBorrow.getStatus() == BookStatus.RESERVED) {
                // Check whether the current student made the reservation
                if (bookToBorrow.getUser() == null
                        || !bookToBorrow.getUser().getId().equals(userId)) {
                    response.setStatusCode(409);
                    response.setMessage(
                            "This book is reserved by another student");
                    return response;
                }
            }
            // 5. Check whether the book is actually available
            if (bookToBorrow.getStatus() == BookStatus.AVAILABLE
                    && !bookToBorrow.isAvailable()) {
                response.setStatusCode(409);
                response.setMessage("Book is currently unavailable");
                return response;
            }

            // 6. Create a new loan
            Loan loan = new Loan();

            loan.setBook(bookToBorrow);
            loan.setBookTitle(bookToBorrow.getTitle());
            loan.setUser(userToBorrow);
            loan.setLoanDate(LocalDate.now());
            loan.setReturnDate(null);
            loan.setDueDate(LocalDate.now().plusDays(14));
            loan.setReturnedBook(false);
            loan.setLoanUUID(UUID.randomUUID().toString());

            // 7. Update the book status
            bookToBorrow.setAvailable(false);
            bookToBorrow.setStatus(BookStatus.BORROWED);

            // Associate the book with its current borrower
            bookToBorrow.setUser(userToBorrow);

            // 8. Save the loan and book
            loanRepository.save(loan);
            bookRepository.save(bookToBorrow);

            // 9. Return successful response
            response.setStatusCode(200);
            response.setMessage("Book borrowed successfully");
            response.setBookToReturn(bookToBorrow);

            return response;

        } catch (Exception e) {

            e.printStackTrace();

            // Ensure partial database changes are rolled back
            TransactionAspectSupport.currentTransactionStatus()
                    .setRollbackOnly();

            response.setStatusCode(500);
            response.setMessage(
                    "Unable to borrow book. Please try again later");

            return response;
        }
    }

    @Override
    @Transactional
    public GetLoanResponse returnBookByBookTitle(
            String bookTitle, Authentication authentication) {
        GetLoanResponse response = new GetLoanResponse();
        try {
            // Get the authenticated user's username
            String userName = authentication.getName();

            // Find the book
            Optional<Book> myBook =
                    bookRepository.findBookByTitle(bookTitle);
            if (myBook.isEmpty()) {
                response.setStatusCode(404);
                response.setMessage("Book not found");
                return response;
            }

            //  Find the authenticated user
            Optional<User> user =
                    userRepository.findUserByUserName(userName);
            if (user.isEmpty()) {
                response.setStatusCode(404);
                response.setMessage("User not found");
                return response;
            }

            Book bookToReturn = myBook.get();
            User userToReturn = user.get();

            //  Check whether the book is currently borrowed
            if (bookToReturn.getStatus() != BookStatus.BORROWED) {

                response.setStatusCode(409);
                response.setMessage(
                        "This book is not currently borrowed");
                return response;
            }

            // Find the active loan belonging to this user and book
            Optional<Loan> activeLoan =
                    loanRepository.findActiveLoanByUserIdAndBookId(
                            userToReturn.getId(),
                            bookToReturn.getId()
                    );

            //  Verify ownership
            if (activeLoan.isEmpty()) {
                response.setStatusCode(403);
                response.setMessage(
                        "You do not have an active loan for this book");
                return response;
            }

            // Update the loan record
            Loan loanToReturn = activeLoan.get();

            loanToReturn.setReturnedBook(true);
            loanToReturn.setReturnDate(LocalDate.now());

            loanRepository.save(loanToReturn);

            // Update the book record
            bookToReturn.setStatus(BookStatus.AVAILABLE);
            bookToReturn.setAvailable(true);
            bookToReturn.setUser(null);

            bookRepository.save(bookToReturn);

            // Return successful response
            response.setStatusCode(200);
            response.setMessage(
                    "Book returned successfully");
            return response;

        } catch (Exception e) {
            e.printStackTrace();

            // Roll back database changes if an exception occurs
            TransactionAspectSupport.currentTransactionStatus()
                    .setRollbackOnly();
            response.setStatusCode(500);
            response.setMessage(
                    "An error occurred while returning the book");
            return response;
        }
    }

    @Override
    public GetLoanResponse getLoanByUserPhoneNumber(Long loanId, Authentication authentication) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            String phoneNumber = authentication.getName();
            Optional<Loan> myLoan = loanRepository.findById(loanId);
            Optional<User> user = userRepository.findUserByPhoneNumber(phoneNumber);
            if (myLoan.isEmpty()) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Loan not found");
                return getLoanResponse;
            }
            if (user.isEmpty()) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("User with this phone number not found");
                return getLoanResponse;
            }
            if (!myLoan.get().getUser().getPhoneNumber().equals(phoneNumber)) {
                getLoanResponse.setStatusCode(403);
                getLoanResponse.setMessage("You are not allowed to get this loan!!");
                return getLoanResponse;
            }
            Loan loanToGet = myLoan.get();
            loanRepository.save(loanToGet);
            getLoanResponse.setStatusCode(200);
            getLoanResponse.setMessage("User with this Loan found and gotten successfully");
            return getLoanResponse;
        } catch (Exception e) {
            getLoanResponse.setStatusCode(400);
            getLoanResponse.setMessage("Invalid phone number for loan search!!");
            return getLoanResponse;
        }
    }

    @Override
    public UpdateLoanResponse updateLoanById(CreateLoanRequest createLoanRequest, Long id, Authentication authentication) {
        UpdateLoanResponse updateLoanResponse = new UpdateLoanResponse();
        try {
            String userName = authentication.getName();
            Optional<User> existingUser = userRepository.findUserByUserName(userName);

            Optional<Loan> existingLoan = loanRepository.findById(id);
            if (existingLoan.isEmpty()) {
                updateLoanResponse.setStatusCode(404);
                updateLoanResponse.setMessage("Loan not found");
                return updateLoanResponse;
            }
            if (!existingLoan.get().getUser().getUserName().equals(userName)) {
                updateLoanResponse.setStatusCode(403);
                updateLoanResponse.setMessage("You are not allowed to update someone else's loan!");
                return updateLoanResponse;
            }
            Loan loanToUpdate = existingLoan.get();

            loanToUpdate.setReturnDate(LocalDate.now().plusDays(20));
//            loanToUpdate.setReturnDate(createLoanRequest.getReturnDate());
//            loanToUpdate.setUserFirstName(createLoanRequest.getUserName());
//            loanToUpdate.setUserLastName(createLoanRequest.getUserLastName());
//            loanToUpdate.setBookTitle(createLoanRequest.getBookTitle());
//            loanToUpdate.setLibraryCategory(createLoanRequest.getLibraryCategory());
            loanRepository.save(loanToUpdate);
            updateLoanResponse.setStatusCode(200);
            updateLoanResponse.setMessage("Loan updated successfully");
            return updateLoanResponse;
        } catch (Exception e) {
            updateLoanResponse.setStatusCode(500);
            updateLoanResponse.setMessage("Internal server error,loan cannot be updated");
            return updateLoanResponse;
        }
    }

    @Override
    public DeleteLoanResponse deleteLoanById(Long id) {
        DeleteLoanResponse deleteLoanResponse = new DeleteLoanResponse();
        try {
            Optional<Loan> existingLoan = loanRepository.findById(id);
            if (existingLoan.isEmpty()) {
                deleteLoanResponse.setStatusCode(404);
                deleteLoanResponse.setMessage("Loan not found");
                return deleteLoanResponse;
            }
            Loan loanToDelete = existingLoan.get();
            loanRepository.delete(loanToDelete);
            deleteLoanResponse.setStatusCode(200);
            deleteLoanResponse.setMessage("Loan deleted successfully");
            return deleteLoanResponse;
        } catch (Exception e) {
            deleteLoanResponse.setStatusCode(500);
            deleteLoanResponse.setMessage("Loan cannot be deleted at this time,try again later");
            return deleteLoanResponse;
        }
    }

    @Override
    public GetLoanResponse manageTransactions(Long bookId, Long userId, boolean isBorrowing) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();

        try {
            // Validate user and book
            Book book = bookRepository.findById(bookId)
                    .orElseThrow(() -> new RuntimeException("Book not found"));

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Handle borrowing
            if (isBorrowing) {

                if (!book.isAvailable()) {
                    getLoanResponse.setStatusCode(400);
                    getLoanResponse.setMessage("Book not available for borrowing");
                    return getLoanResponse;
                }

                Loan loan = new Loan();
                loan.setBook(book);
                loan.setUser(user);
                loan.setBookTitle(book.getTitle());
                loan.setLoanDate(LocalDate.now());
                loan.setReturnDate(LocalDate.now().plusDays(10));
                loan.setFineAmount(0.0);
                loan.setLoanUUID(UUID.randomUUID().toString());
                loanRepository.save(loan);

                book.setAvailable(false);
                bookRepository.save(book);

                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Book borrowed successfully");
                getLoanResponse.setLoanAmount(loan.getFineAmount());
                return getLoanResponse;
            }
            // Handle returning a book
            Loan loan = loanRepository.findActiveLoanByUserIdAndBookId(userId, bookId)
                    .orElseThrow(() -> new RuntimeException("No active loan found for this user and book"));

            // Check if the user owns the loan
            if (!loan.getUser().getId().equals(userId)) {
                getLoanResponse.setStatusCode(403);
                getLoanResponse.setMessage("You cannot return a book you did not borrow");
                return getLoanResponse;
            }

            // Calculate fine
            double fine = 0.0;
            if (LocalDate.now().isAfter(loan.getReturnDate())) {
                long daysLate = LocalDate.now().toEpochDay() - loan.getReturnDate().toEpochDay();
                fine = daysLate * 50; // Example fine: ₦50 per day
            }

            loan.setFineAmount(fine);
            loan.setReturnedBook(true);
            loanRepository.save(loan);

            book.setAvailable(true);
            bookRepository.save(book);

            getLoanResponse.setStatusCode(200);
            getLoanResponse.setMessage("Book returned successfully");
            getLoanResponse.setLoanAmount(fine);
            return getLoanResponse;
        } catch (Exception e) {
            getLoanResponse.setStatusCode(500);
            getLoanResponse.setMessage(e.getMessage());
            return getLoanResponse;
        }
    }


    @Override
    public GetLoanResponse checkIfOverdue(Long id) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        Loan loan = loanRepository.findById(id).orElseThrow(() -> new RuntimeException("Loan not found"));
        try {
            LocalDate today = LocalDate.now();
            LocalDate returnDate = loan.getReturnDate();
            if (returnDate.isAfter(today)) {
                getLoanResponse.setStatusCode(400);
                getLoanResponse.setMessage("Return Date is in the future,Loan is not yet overdue");
                return getLoanResponse;
            }
            if (returnDate.isEqual(today)) {
                getLoanResponse.setStatusCode(400);
                getLoanResponse.setMessage("Return Date is today,Loan is not yet overdue");
                return getLoanResponse;
            }
            if (returnDate.isBefore(today)) {
                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Loan is overdue");
                Fine fineToPay = new Fine();
                fineToPay.setAmount(fineToPay.getAmount());
                fineToPay.setFineStatus(FineStatus.UNPAID);
                fineToPay.setFineUUID(UUID.randomUUID().toString());
                fineToPay.setLoan(loan);
                fineToPay.setUser(loan.getUser());
                fineRepository.save(fineToPay);
                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Fine added successfully");
                getLoanResponse.setLoanAmount(loan.getFineAmount());
                return getLoanResponse;
            }
        } catch (Exception e) {
            getLoanResponse.setStatusCode(500);
            getLoanResponse.setMessage("Invalid input!!Put in a correct date");
            return getLoanResponse;
        }
        return getLoanResponse;
    }

    @Override
    public GetLoanResponse getLoanByReturnDate(LocalDate returnDate) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            Optional<Loan> loanToGet = loanRepository.findLoanByReturnDate(returnDate);
            if (loanToGet.isEmpty() || returnDate.isAfter(LocalDate.now())) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Loan not found");
                return getLoanResponse;
            }
            Loan loan = loanToGet.get();
            getLoanResponse.setStatusCode(200);
            getLoanResponse.setMessage("Loan found successfully");
            getLoanResponse.setLoanAmount(loan.getFineAmount());
            return getLoanResponse;
        } catch (Exception e) {
            getLoanResponse.setStatusCode(401);
            getLoanResponse.setMessage("Unexpected error occur,try again");
            return getLoanResponse;
        }
    }
}
