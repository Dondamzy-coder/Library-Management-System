package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

import java.util.List;

@Data
public class GetUserResponse {
    private int statusCode;
    private String message;
    private User user;
    private Object Data;

}
