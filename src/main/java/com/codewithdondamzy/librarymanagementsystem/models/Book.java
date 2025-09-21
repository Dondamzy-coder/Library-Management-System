package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private String author;
    private String publisher;
    private String isbn;
    private BookStatus status = BookStatus.AVAILABLE;
    private String edition;
    @ManyToOne
    @JoinColumn(name = "libraryCategory_id")
    private LibraryCategory libraryCategory;
    @Column(nullable = false)
    private boolean available;
    private String bookUUID;
}
