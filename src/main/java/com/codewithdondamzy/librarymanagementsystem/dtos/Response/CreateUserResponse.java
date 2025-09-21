package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

@Data
public class CreateUserResponse {
    private int statusCode;
    private String message;
    private User user;
    private Book book;
    private Double fineAmount;
}
