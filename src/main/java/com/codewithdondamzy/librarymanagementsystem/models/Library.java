package com.codewithdondamzy.librarymanagementsystem.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Entity
@Table(name = "libraries")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Library {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String libraryName;
    private String UUID;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "library_id")
    @JsonManagedReference
    private List<LibraryCategory> libraryCategory;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "book_id")
    private List<Book> book;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "Library_id")
    private List<User> user;
}
