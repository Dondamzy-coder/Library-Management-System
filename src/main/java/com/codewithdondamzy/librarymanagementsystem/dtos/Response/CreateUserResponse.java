package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.models.UserMembershipType;
import lombok.Data;

@Data
public class CreateUserResponse {
    private String token;
    private int statusCode;
    private String message;
    private Object data;
}
