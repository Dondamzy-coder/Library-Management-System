package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@Table(name = "users")
@NoArgsConstructor
@Getter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String LastName;
    private String emailAddress;
    private String phoneNumber;
    private String password;
    @ManyToOne
    @JoinColumn(name = "Library_id")
    private Library library;
    private Double fineAmount;
    private boolean isPaidFine;
    private Double lastFineAmount;
    private String lastFinePaidDate;
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Book> browsingHistory = new ArrayList<>();

    private UserMembershipType userMembershipType = UserMembershipType.STUDENT;


}
