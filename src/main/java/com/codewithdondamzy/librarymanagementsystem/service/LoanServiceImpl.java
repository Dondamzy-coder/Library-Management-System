package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.models.*;
import com.codewithdondamzy.librarymanagementsystem.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Slf4j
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
            Loan loan = new Loan();
            loan.setLoanDate(LocalDate.now());
            loan.setReturnDate(createLoanRequest.getReturnDate());
            loan.setUserFirstName(createLoanRequest.getUserFirstName());
            loan.setUserLastName(createLoanRequest.getUserLastName());
            loan.setBookTitle(createLoanRequest.getBookTitle());
            loanRepository.save(loan);
            createLoanResponse.setStatusCode(200);
            createLoanResponse.setMessage("Loan created successfully");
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
            if (myLoan.isPresent()) {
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
            getLoanResponse.setMessage("Invalid user id for loan search!!");
            return getLoanResponse;
        }
    }

    @Override
    public UpdateLoanResponse updateLoanById(CreateLoanRequest createLoanRequest, Long id) {
        UpdateLoanResponse updateLoanResponse = new UpdateLoanResponse();
        try {
            Optional<Loan> existingLoan = loanRepository.findById(id);
            if (existingLoan.isEmpty()) {
                updateLoanResponse.setStatusCode(404);
                updateLoanResponse.setMessage("Loan not found");
                return updateLoanResponse;
            }
            Loan loanToUpdate = existingLoan.get();
            loanToUpdate.setLoanDate(createLoanRequest.getLoanDate());
            loanToUpdate.setReturnDate(createLoanRequest.getReturnDate());
            loanToUpdate.setUserFirstName(createLoanRequest.getUserFirstName());
            loanToUpdate.setUserLastName(createLoanRequest.getUserLastName());
            loanToUpdate.setBookTitle(createLoanRequest.getBookTitle());
            loanRepository.save(loanToUpdate);
            updateLoanResponse.setStatusCode(200);
            updateLoanResponse.setMessage("Loan updated successfully");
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
    if (loan.getReturnDate().isAfter(LocalDate.now())) {
        Fine fineToPay = new Fine();
        fineToPay.setAmount(fineToPay.getAmount());
        fineRepository.save(fineToPay);
        getLoanResponse.setStatusCode(200);
        getLoanResponse.setMessage("Fine added successfully");
        return getLoanResponse;
    }
        return getLoanResponse;
    }
}
