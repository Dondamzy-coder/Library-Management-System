package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import lombok.Data;

@Data
public class UpdateLoanResponse {
    private int statusCode;
    private String message;
    private Long loanId;
}
