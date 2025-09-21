package com.codewithdondamzy.librarymanagementsystem.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
public class LibraryCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String categoryName;
//    @OneToMany(cascade = CascadeType.ALL)
//    @JoinColumn(name = "libraryCategory_id")
//    private List<Book> book;

}
