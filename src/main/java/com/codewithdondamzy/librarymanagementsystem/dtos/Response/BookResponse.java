package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookResponse {
    private Long id;
    private String title;
    private String author;
    private String publisher;
    private String isbn;
    private BookStatus status;
    private String edition;
    private boolean available;
    private String bookUUID;
    private Long categoryId;
}
