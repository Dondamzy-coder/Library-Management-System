package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Loan;
import lombok.Data;

@Data
public class GetLoanResponse {
    private int statusCode;
    private String message;
    private double loanAmount;
    private Book bookToReturn;

    public void setLoan(Loan loanToGet) {
        this.getLoanAmount();
    }
}
