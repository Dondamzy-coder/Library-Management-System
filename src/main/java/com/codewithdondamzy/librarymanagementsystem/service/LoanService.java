package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLoanResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLoanResponse;

import java.time.LocalDate;

public interface LoanService {
    CreateLoanResponse createLoan(CreateLoanRequest createLoanRequest);

    GetLoanResponse getLoanById(Long id);

    GetLoanResponse borrowBookById(Long id);

    GetLoanResponse returnBookByBookTitle(String bookTitle);

    GetLoanResponse getLoanByUserPhoneNumber(String phoneNumber);

    UpdateLoanResponse updateLoanById(CreateLoanRequest createLoanRequest, Long id);

    DeleteLoanResponse deleteLoanById(Long id);

    GetLoanResponse manageTransactions(Long id,Long userId,boolean isBorrowing);

    GetLoanResponse checkIfOverdue(Long id);

    GetLoanResponse getLoanByReturnDate(LocalDate returnDate);


}
