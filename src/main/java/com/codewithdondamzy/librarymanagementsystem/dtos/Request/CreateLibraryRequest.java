package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CreateLibraryRequest {
    private String libraryName;
    private List<LibraryCategory> libraryCategories;
    private List<User> users = new ArrayList<>();
    private List<Book> books = new ArrayList<>();
}
