//package com.codewithdondamzy.librarymanagementsystem.repository;
//
//import com.codewithdondamzy.librarymanagementsystem.models.Book;
//import com.codewithdondamzy.librarymanagementsystem.models.Librarian;
//import com.codewithdondamzy.librarymanagementsystem.models.User;
//import jakarta.validation.constraints.NotBlank;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.Optional;
//
//public interface LibrarianRepository extends JpaRepository<Librarian, Long> {
//    Optional<Librarian> findLibrarianByLibrary(String libraryName);
//
////    Librarian monitorFine(Long bookId, User user);
//
////    Librarian maintainInventory();
//
////    Librarian addBook(Book book);
//    Optional<Librarian> findById(Long id);
//
//
//    Optional<Librarian> findLibrarianByEmail(@NotBlank(message = "This field is required") String email);
//}
