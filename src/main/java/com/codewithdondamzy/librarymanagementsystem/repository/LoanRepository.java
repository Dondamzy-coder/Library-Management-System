package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Loan;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
public interface LoanRepository extends JpaRepository<Loan, Long> {
    Optional<Loan> findById(Long id);
    Optional<Loan> findLoanByUserId(Long userId);
    List<Loan> findByFineAmountGreaterThan(double amount);

//    Loan monitorFine();
//    Loan monitorOverdueBooks();
    Optional<Loan> findByBookAndUserAndReturnDateIsNull(Book book, User user);

    Optional<Loan> findLoanByUserPhoneNumber(String phoneNumber);

    Optional<Loan> findLoanByReturnDate(LocalDate returnDate);

    Optional<Loan> findActiveLoanByUserIdAndBookId(Long id, Long bookId);

    Optional<Loan> findLoanByUser_UserNameAndBook_Id(String userName, Long bookId);

    long countByIsReturnedBookFalse();

    long countByIsReturnedBookFalseAndDueDateBefore(LocalDate now);

    boolean existsByBook_IdAndIsReturnedBookFalse(Long bookId);
}