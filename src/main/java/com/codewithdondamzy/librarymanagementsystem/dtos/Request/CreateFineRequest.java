package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import com.codewithdondamzy.librarymanagementsystem.models.Loan;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class CreateFineRequest {
    private User firstName;
    private FineStatus fineStatus;
    private Loan loanId;
    private BigDecimal amount;
}
