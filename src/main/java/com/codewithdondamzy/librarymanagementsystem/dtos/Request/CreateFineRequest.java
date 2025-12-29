package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class CreateFineRequest {
    @NotBlank(message = "The field is required")
    private Long userId;
    @Enumerated(value = EnumType.STRING)
    private FineStatus fineStatus;
    private Long loanId;
    private double amount;
}
