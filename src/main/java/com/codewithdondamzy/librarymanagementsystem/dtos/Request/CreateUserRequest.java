package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import lombok.Data;

@Data
public class CreateUserRequest {
    public Long id;
    public String firstName;
    public String lastName;
    public String emailAddress;
    public String phoneNumber;
    public Book book;
    private Double fineAmount;

}
