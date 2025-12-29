package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

import java.util.List;

@Data
public class CreateLibraryResponse {
    private int statusCode;
    private String message;
    private Library libraryInfo;
    private List<LibraryCategory> libraryCategories;
    private List<Book> books;
    private List<User> users;
}
