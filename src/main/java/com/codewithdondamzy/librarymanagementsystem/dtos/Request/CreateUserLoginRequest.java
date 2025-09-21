package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import lombok.Data;

@Data
public class CreateUserLoginRequest {
    private String email;
    private String password;
}
