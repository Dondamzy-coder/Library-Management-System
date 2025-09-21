package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import lombok.Data;

import java.util.List;

@Data
public class CreateLibraryCategoryResponse {
    private int statusCode;
    private String message;
    private LibraryCategory libraryCategory;
    private List<Book> books;
}
