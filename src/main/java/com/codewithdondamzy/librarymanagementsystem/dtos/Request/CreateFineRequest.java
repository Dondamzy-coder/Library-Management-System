package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import com.codewithdondamzy.librarymanagementsystem.models.Loan;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class CreateFineRequest {
    @NotBlank(message = "The field is required")
    private Long userId;
    private FineStatus fineStatus;
    private Long loanId;
    private BigDecimal amount;
}
