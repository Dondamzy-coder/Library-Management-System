package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "libraries")
public class Library {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String libraryName;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "library_category_id")
    private List<LibraryCategory> libraryCategory;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "book_id")
    private List<Book> book;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "Library_id")
    private List<User> user;
}
