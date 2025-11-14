package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateLoanRequest {
    @NotBlank(message = "This field is required")
    private String bookTitle;
    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "yyyy-MM-dd")
    private LocalDate loanDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING,pattern = "yyyy-MM-dd")
    private LocalDate returnDate;
    @NotBlank(message = "This field is mandatory")
    private String userFirstName;
    private String userLastName;
    private Long userId;
    private Long bookId;
    private String LibraryCategory;
    private double fineAmount;
    private boolean isReturnedBook = false;
}
