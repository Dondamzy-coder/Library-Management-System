package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DashboardStatResponse;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LoanRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@AllArgsConstructor
public class DashBoardManagementServiceImpl implements DashBoardService {

    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final LoanRepository loanRepository;

    @Override
    public DashboardStatResponse getDashboardStats() {
        DashboardStatResponse dashboardStatResponse = new DashboardStatResponse();
        long totalBooks = bookRepository.count();

        long totalUsers = userRepository.count();

        long borrowedBooks = loanRepository.countByIsReturnedBookFalse();

        long overdueBooks =
                loanRepository.countByIsReturnedBookFalseAndDueDateBefore(LocalDate.now());
        dashboardStatResponse.setTotalBooks(totalBooks);
        dashboardStatResponse.setTotalUsers(totalUsers);
        dashboardStatResponse.setBorrowedBooks(borrowedBooks);
        dashboardStatResponse.setOverdueBooks(overdueBooks);
       return dashboardStatResponse;
    }
}
