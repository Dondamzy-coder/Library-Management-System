package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import lombok.Data;

import java.util.List;

@Data
public class CreateLibraryCategoryRequest {
    private String categoryName;
    private List<Book> book;
}
