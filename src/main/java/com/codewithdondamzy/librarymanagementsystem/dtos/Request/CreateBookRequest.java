package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateBookRequest {
    private UUID bookUuid;
    @NotBlank(message = "Book title is required")
    private String title;
    @NotBlank(message = "Author name is required")
    private String author;
    private String publisher;
    private String isbn;
    private BookStatus status;
    @NotNull(message = "User Id is required")
    private Long userId;
    @NotNull(message = "Library Category is required")
    private Long libraryCategoryId;
    private String libraryName;
    private Long loanId;
    private String edition;
    private boolean isAvailable;
}
