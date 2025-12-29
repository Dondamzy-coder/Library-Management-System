package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

@Data
public class UpdateUserResponse {
    private int statusCode;
    private String message;
    private Object data;
}
