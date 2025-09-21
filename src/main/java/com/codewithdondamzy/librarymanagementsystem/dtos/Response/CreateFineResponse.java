package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import lombok.Data;

@Data
public class CreateFineResponse {
    private int statusCode;
    private FineStatus fineStatus = FineStatus.PENDING;
    private String message;
    private Object data;
}
