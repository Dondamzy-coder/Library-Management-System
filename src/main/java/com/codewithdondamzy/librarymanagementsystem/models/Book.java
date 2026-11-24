package com.codewithdondamzy.librarymanagementsystem.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
    @Enumerated(EnumType.STRING)
    private BookStatus status = BookStatus.AVAILABLE;
    @ManyToOne
    @JoinColumn(name = "registered_by_id")
    private User registeredBy;
    private String edition;
    @ManyToOne
    @JsonBackReference("category-book")
    @JoinColumn(name = "category_id")
    private LibraryCategory category;
    @Column(nullable = false)
    private boolean available;
    private String bookUUID;
    @ManyToOne
    @JoinColumn(name = "library_id")
    @JsonBackReference("library-book")
    private Library library;

    @OneToMany(mappedBy = "book")
    @JsonIgnore
    private List<Loan> loan;

}
