package com.codewithdondamzy.librarymanagementsystem.dtos.Response;

import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

@Data
public class CreateFineResponse {
    private int statusCode;
    @Enumerated(value = EnumType.STRING)
    private FineStatus fineStatus = FineStatus.PENDING;
    private String message;
    private Object data;
}
