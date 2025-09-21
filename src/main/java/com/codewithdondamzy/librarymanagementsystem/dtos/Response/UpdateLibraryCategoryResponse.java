package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import lombok.Data;

@Data
public class UpdateLibraryCategoryResponse {
    private int statusCode;
    private String message;
    private LibraryCategory libraryCategory;
}
