package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateLoanResponse {
    private int statusCode;
    private String message;
    private Long loanId;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private boolean isReturnedBook = false;
}
