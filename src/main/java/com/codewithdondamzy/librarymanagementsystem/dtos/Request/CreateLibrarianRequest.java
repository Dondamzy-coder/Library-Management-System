package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import lombok.Data;

import java.util.List;

@Data
public class CreateLibrarianRequest {
    private String firstName;
    private String lastName;
    private String email;
    private List<Book> books;
    private String LibraryName;
}
