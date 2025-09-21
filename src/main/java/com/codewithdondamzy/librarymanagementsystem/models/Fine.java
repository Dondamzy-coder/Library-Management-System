package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
public class Fine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fineId;

    @ManyToOne
    @JoinColumn(name = "user_id_id")
    private User userId;
    private BigDecimal amount;
    private FineStatus fineStatus = FineStatus.PAID;

    @ManyToOne
    @JoinColumn(name = "loan_id_id")
    private Loan loanId;


}
