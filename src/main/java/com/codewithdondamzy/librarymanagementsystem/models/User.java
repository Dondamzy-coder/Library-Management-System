package com.codewithdondamzy.librarymanagementsystem.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@AllArgsConstructor
@Table(name = "users")
@NoArgsConstructor
@Getter
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String firstName;
    private String LastName;
    @Column(length = 50, nullable = false, unique = true)
//    @Pattern(({""}))
    private String emailAddress;
    @Column(unique = true,nullable = false)
    private String userName;
    private String phoneNumber;
    @JsonIgnore
    private String password;
    @ManyToOne
    @JoinColumn(name = "Library_id")
    @JsonIgnore
    private Library library;
    private Double fineAmount;
    private boolean isPaidFine = false;
    private Double lastFineAmount;
    private String lastFinePaidDate;
    private String userUUID;
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Loan> loans;
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Book> browsingHistory = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private UserMembershipType userMembershipType = UserMembershipType.STUDENT;


}
