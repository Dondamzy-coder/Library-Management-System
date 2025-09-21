package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import lombok.Data;

@Data
public class CreateBookRequest {
    private Long id;
    private String title;
    private String author;
    private String publisher;
    private String isbn;
    private BookStatus status;
    private long libraryCategoryId;
}
