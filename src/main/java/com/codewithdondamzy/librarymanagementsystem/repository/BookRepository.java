package com.codewithdondamzy.librarymanagementsystem.repository;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByAvailableTrue();

    Optional<Book> findBookById(Long id);

    Optional<Book> findBookByTitle(String title);

    List<Book> searchBookByTitle(String title);
    @Query("SELECT b FROM Book b WHERE " +
            "LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Book> searchBookByKeyword(@Param("keyword") String keyword);

    List<Book> searchBookByAuthor(@Param("author") String author);

    List<Book> findByAuthorContainingIgnoreCase(String author);

    List<Book> findBookByTitleIn(List<Book> titles);

    boolean existsByIsbnIgnoreCase(String isbn);

    boolean existsByIsbnIgnoreCaseAndIdNot(String isbn, Long id);

    List<Book> findByStatusAndAvailableTrue(BookStatus status);

}
