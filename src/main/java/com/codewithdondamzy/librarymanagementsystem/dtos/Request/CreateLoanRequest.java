package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateLoanRequest {
    private String bookTitle;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private String userFirstName;
    private String userLastName;
    private Long userId;
    private String LibraryCategory;
}
