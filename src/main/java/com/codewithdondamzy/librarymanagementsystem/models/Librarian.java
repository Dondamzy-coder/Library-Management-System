//package com.codewithdondamzy.librarymanagementsystem.models;
//
//import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Builder;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.util.List;
//
//@Data
//@Entity
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class Librarian {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//    private String firstName;
//    private String lastName;
//    private String email;
//    private String password;
//    private String librarianUUID;
//    @OneToMany(cascade = CascadeType.ALL)
//    private List<Book> book;
//    private String library;
//
//    private double calculateFine;
//
//}
