package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateLibraryCategoryRequest {
    @NotBlank(message = "Category name is required")
    private String categoryName;
    private Long libraryId;
    private List<Book> book;
}
