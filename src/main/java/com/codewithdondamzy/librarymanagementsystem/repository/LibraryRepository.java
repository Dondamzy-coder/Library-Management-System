package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LibraryRepository extends JpaRepository<Library, Long> {
    Optional<Library> findLibrariesByLibraryName(String libraryName);



//    Library manageLibraryTransactions();

//    Library monitorOverdueBooks();



}
