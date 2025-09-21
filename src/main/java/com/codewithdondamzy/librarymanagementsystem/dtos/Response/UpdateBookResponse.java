package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import lombok.Data;

@Data
public class UpdateBookResponse {
    private int statusCode;
    private String message;
    private Book book;
}
