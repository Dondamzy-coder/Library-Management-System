package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserLoginRequest {
    @NotBlank(message = "This field is mandatory")
    private String username;
//    private String email;
    private String password;
}
