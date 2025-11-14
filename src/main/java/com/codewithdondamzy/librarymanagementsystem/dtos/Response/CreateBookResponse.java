package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class CreateBookResponse {
    private int statusCode;
    private String message;
    private Object data;
    private String edition;

}
