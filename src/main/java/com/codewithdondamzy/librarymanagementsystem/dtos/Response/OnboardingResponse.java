package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import lombok.Data;

import java.time.LocalDate;
@Data
public class OnboardingResponse {
    private int statusCode;
    private String message;
    private String userName;
    private String libraryName;
    private int borrowLimit;
    private String membershipId;
    private LocalDate registrationDate;
}
