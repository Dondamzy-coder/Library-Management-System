package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.LibraryCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibraryCategoryRepository extends JpaRepository <LibraryCategory, Long> {
    Optional<LibraryCategory> findLibraryCategoryById(Long id);

    Optional<LibraryCategory> findLibraryCategoriesByCategoryName(String categoryName);

    Optional<LibraryCategory> findByIdAndLibrary_Id(Long id, Long libraryId);
}
