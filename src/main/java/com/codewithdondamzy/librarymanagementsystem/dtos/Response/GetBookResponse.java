package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

import java.util.List;

@Data
public class GetBookResponse {
    private int statusCode;
    private String message;
    private Book book;
    private List<Book> bookList;
    private BookStatus status;
    private User user;
    private Object Data;
}
