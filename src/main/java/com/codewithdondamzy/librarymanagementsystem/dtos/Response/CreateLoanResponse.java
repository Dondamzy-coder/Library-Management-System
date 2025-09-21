package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateLoanResponse {
    private int statusCode;
    private String message;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private Long userId;
    private String libraryCategory;
}
