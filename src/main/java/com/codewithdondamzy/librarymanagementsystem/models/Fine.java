package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Fine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fineId;
    @ManyToOne
    private User user;
    private BigDecimal amount;
    private FineStatus fineStatus = FineStatus.PENDING;
    private String fineUUID;
    @ManyToOne
    @JoinColumn(name = "loan_id")
    private Loan loan;


}
