package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String bookTitle;
    private LocalDate loanDate;
    private LocalDate returnDate;
    private String userFirstName;
    private String userLastName;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    @ManyToOne
    private Book book;
    private String libraryCategory;
    private double fineAmount = 5000;
    private boolean isReturnedBook = false;
    private String loanUUID;
}
