package com.codewithdondamzy.librarymanagementsystem.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
    @OneToMany(mappedBy = "library")
    @JsonManagedReference("library-category")
    private List<LibraryCategory> libraryCategory;
    @OneToMany(mappedBy = "library", cascade = CascadeType.ALL)
    @JsonManagedReference("library-book")
    private List<Book> books;
    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "Library_id")
    @JsonIgnore
    private List<User> user;
}
