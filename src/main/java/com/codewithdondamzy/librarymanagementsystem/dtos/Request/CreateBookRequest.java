package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CreateBookRequest {
    private UUID bookUuid;
    @NotBlank(message = "This field is required")
    private String title;
    private String author;
    private String publisher;
    private String isbn;
    private BookStatus status;
    @NotBlank(message = "This field is required")
    private long userId;
    private long libraryCategoryId;
    private String libraryName;
    private long loanId;
    private String edition;
    private boolean isAvailable;
}
