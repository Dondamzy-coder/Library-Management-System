package com.codewithdondamzy.librarymanagementsystem.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "book")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "This field is required")
    private String title;
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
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
