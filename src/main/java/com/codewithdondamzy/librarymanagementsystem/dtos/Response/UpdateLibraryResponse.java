package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Library;
import lombok.Data;

@Data
public class UpdateLibraryResponse {
    private int statusCode;
    private String message;
    private Library libraryInfo;
}
