package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

import java.util.UUID;

@Service
public class LoanServiceImpl implements LoanService {
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final LibraryRepository libraryRepository;
    private final UserRepository userRepository;
    private final FineRepository fineRepository;

    public LoanServiceImpl(LoanRepository loanRepository, BookRepository bookRepository,
                           LibraryRepository libraryRepository, UserRepository userRepository, FineRepository fineRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.libraryRepository = libraryRepository;
        this.userRepository = userRepository;
        this.fineRepository = fineRepository;
    }

    @Override
    public CreateLoanResponse createLoan(CreateLoanRequest createLoanRequest) {

        CreateLoanResponse createLoanResponse = new CreateLoanResponse();
        try {
            Optional<User> userToFind = userRepository.findUserById(createLoanRequest.getUserId());

            Optional<Book> bookToFind = bookRepository.findBookById(createLoanRequest.getBookId());
            if(bookToFind.isEmpty() && userToFind.isEmpty()) {
                createLoanResponse.setStatusCode(400);
                createLoanResponse.setMessage("Book or User not found,loan cannot be created!!");
                return createLoanResponse;
            }
                User user = userToFind.get();
                Book book = bookToFind.get();
            Loan loan = Loan.builder()
                    .loanDate(LocalDate.now())
                    .returnDate(createLoanRequest.getReturnDate())
                    .userFirstName(createLoanRequest.getUserFirstName())
                    .userLastName(createLoanRequest.getUserLastName())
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
            if(myLoan.isPresent()) {
                Loan loanToGet = myLoan.get();
                loanRepository.save(loanToGet);
                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Loan found and gotten successfully");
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
    public GetLoanResponse borrowBookById(Long id) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            Optional<Book> book = bookRepository.findBookById(id);
            if (book.isEmpty()) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Book not found");
                return getLoanResponse;
            }
            Book bookToReturn = book.get();
            bookRepository.save(bookToReturn);
            getLoanResponse.setStatusCode(200);
            getLoanResponse.setMessage("Book borrowed successfully");
            getLoanResponse.setBookToReturn(bookToReturn);
            return getLoanResponse;
        } catch (Exception e) {
            getLoanResponse.setStatusCode(400);
            getLoanResponse.setMessage("Book with id " + id + " " +
                    "already borrowed or book not available in the library");
            return getLoanResponse;
        }
    }

    @Override
    public GetLoanResponse returnBookByBookTitle(String bookTitle) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            Optional<Book> myBook = bookRepository.findBookByTitle(bookTitle);
            if (myBook.isEmpty() || !BookStatus.BORROWED.equals(myBook.get().getStatus())) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Book not found");
                return getLoanResponse;
            }
            Book bookToReturn = myBook.get();
            bookRepository.save(bookToReturn);
            getLoanResponse.setStatusCode(200);
            getLoanResponse.setMessage("Book returned successfully");
            return getLoanResponse;
        }    catch(Exception e){
                getLoanResponse.setStatusCode(400);
                getLoanResponse.setMessage("Book with id " + bookTitle + " not borrowed");
                return getLoanResponse;
            }
        }

    @Override
    public GetLoanResponse getLoanByUserPhoneNumber(String phoneNumber) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            Optional<Loan> myLoan = loanRepository.findLoanByUserPhoneNumber(phoneNumber);
            if (myLoan.isEmpty()) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Loan not found");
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
    public UpdateLoanResponse updateLoanById(CreateLoanRequest createLoanRequest, Long id) {
        UpdateLoanResponse updateLoanResponse = new UpdateLoanResponse();
        try {
            Optional<User> existingUser = userRepository.findUserById(createLoanRequest.getUserId());

            Optional<Book> existingBook = bookRepository.findBookById(createLoanRequest.getBookId());
            Optional<Loan> existingLoan = loanRepository.findById(id);
            if (existingLoan.isEmpty()) {
                updateLoanResponse.setStatusCode(404);
                updateLoanResponse.setMessage("Loan not found");
                return updateLoanResponse;
            }
            Loan loanToUpdate = existingLoan.get();

            loanToUpdate.setLoanDate(LocalDate.now());
            loanToUpdate.setReturnDate(createLoanRequest.getReturnDate());
            loanToUpdate.setUserFirstName(createLoanRequest.getUserFirstName());
            loanToUpdate.setUserLastName(createLoanRequest.getUserLastName());
            loanToUpdate.setBookTitle(createLoanRequest.getBookTitle());
            loanToUpdate.setLibraryCategory(createLoanRequest.getLibraryCategory());
            loanToUpdate.setBook(existingBook.get());
            loanToUpdate.setUser(existingUser.get());
            loanRepository.save(loanToUpdate);
            updateLoanResponse.setStatusCode(200);
            updateLoanResponse.setMessage("Loan updated successfully");
            updateLoanResponse.setLoanDate(LocalDate.now());
            updateLoanResponse.setReturnDate(createLoanRequest.getReturnDate());
            return updateLoanResponse;
        } catch (Exception e) {
            updateLoanResponse.setStatusCode(400);
            updateLoanResponse.setMessage("Loan to update not found");
            return updateLoanResponse;
        }
    }
    @Override
    public DeleteLoanResponse deleteLoanById(Long id) {
        DeleteLoanResponse deleteLoanResponse = new DeleteLoanResponse();
        Optional<Loan> existingLoan = loanRepository.findById(id);
        if (existingLoan.isEmpty()) {
            deleteLoanResponse.setStatusCode(404);
            deleteLoanResponse.setMessage("Loan not found");
            return deleteLoanResponse;
        }
        Loan loanToDelete = existingLoan.get();
        loanRepository.delete(loanToDelete);
        return deleteLoanResponse;
    }

    @Override
    public GetLoanResponse manageTransactions(Long id,Long userId,boolean isBorrowing) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        try {
            Optional<Book> myBook = bookRepository.findBookById(id);
            Optional<User> user = userRepository.findUserById(userId);

            if (myBook.isEmpty() || user.isEmpty()) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Book or User not found");
            }
            Book bookToReturn = myBook.get();
            User userToReturn = user.get();
            if (isBorrowing) {
                if (!bookToReturn.isAvailable()) {
                    getLoanResponse.setStatusCode(400);
                    getLoanResponse.setMessage("Book not available for borrowing");
                }
                Loan loan = new Loan();
                loan.setBookTitle(bookToReturn.getTitle());
                loan.setUserFirstName(userToReturn.getFirstName());
                loan.setUserLastName(userToReturn.getLastName());
                loan.setLoanDate(LocalDate.now());
                loan.setReturnDate(null);
                loanRepository.save(loan);

                bookToReturn.setAvailable(false);
                bookRepository.save(bookToReturn);
                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Book borrowed successfully");
            } else {
                Optional<Loan> loan = loanRepository.findByBookAndUserAndReturnDateIsNull(bookToReturn, userToReturn);
            }
        } catch (Exception e) {
            getLoanResponse.setStatusCode(500);
            getLoanResponse.setMessage("Invalid input");
        }
        return getLoanResponse;
    }

    @Override
    public GetLoanResponse checkIfOverdue(Long id) {
        GetLoanResponse getLoanResponse = new GetLoanResponse();
        Loan loan = loanRepository.findById(id).orElseThrow(() -> new RuntimeException("Loan not found"));
        try {
            if (loan.getReturnDate().isBefore(LocalDate.now())) {
                getLoanResponse.setStatusCode(400);
                getLoanResponse.setMessage("Return Date is in the future,Loan is not yet overdue");
                return getLoanResponse;
            }
            if (loan.getReturnDate().isAfter(LocalDate.now())) {
                Fine fineToPay = new Fine();
                fineToPay.setAmount(fineToPay.getAmount());
                fineRepository.save(fineToPay);
                getLoanResponse.setStatusCode(200);
                getLoanResponse.setMessage("Fine added successfully");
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
            Optional<?> loanToGet = loanRepository.findLoanByReturnDate(returnDate);
            if(loanToGet.isEmpty()|| returnDate.isAfter(LocalDate.now())) {
                getLoanResponse.setStatusCode(404);
                getLoanResponse.setMessage("Loan not found");
            }
            getLoanResponse.setStatusCode(200);
            getLoanResponse.setMessage("Loan found successfully");
            return getLoanResponse;
        } catch (Exception e) {
            getLoanResponse.setStatusCode(401);
            getLoanResponse.setMessage("Unexpected error occur,try again");
            return getLoanResponse;
        }
    }
}
