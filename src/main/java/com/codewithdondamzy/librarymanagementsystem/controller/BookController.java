package com.codewithdondamzy.librarymanagementsystem.controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.service.BookService;
import com.codewithdondamzy.librarymanagementsystem.service.LibraryCategoryService;
import com.codewithdondamzy.librarymanagementsystem.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class BookController {
    private final BookService bookService;
    private final LibraryCategoryService libraryCategoryService;
    private final UserService userService;

    public BookController(BookService bookService, LibraryCategoryService libraryCategoryService, UserService userService) {
        this.bookService = bookService;
        this.libraryCategoryService = libraryCategoryService;
        this.userService = userService;
    }

    @PostMapping("/createBook")
    public ResponseEntity<?> createBook(
           @Valid @RequestBody CreateBookRequest createBookRequest) {

        CreateLibraryCategoryRequest categoryRequest =
                new CreateLibraryCategoryRequest();

        return ResponseEntity.ok(
                bookService.createBook(createBookRequest, categoryRequest)
        );
    }

//    @GetMapping("/getBookById/{id}")
//    public ResponseEntity<?> getBookById(@PathVariable Long id) {
//        return ResponseEntity.ok(bookService.getBookById(id));
//    }
    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/updateBookById/{id}")
    public ResponseEntity<?> updateBookById(@RequestBody CreateBookRequest createBookRequest,@PathVariable Long id) {
        return ResponseEntity.ok(bookService.updateBookById(createBookRequest,id));
    }
//    @PreAuthorize("hasAuthority('LIBRARIAN')")
//    @DeleteMapping("/deleteBookById/{id}")
//    public ResponseEntity<?> deleteBook(@PathVariable Long id) {
//        return ResponseEntity.ok(bookService.deleteBook(id));
//    }

    @PreAuthorize("hasAnyAuthority('STUDENT','LIBRARIAN','STAFF')")
    @GetMapping("/viewAvailableBooks")
    public ResponseEntity<?> viewAvailableBooks() {
        return ResponseEntity.ok(userService.viewAvailableBooks());
    }

    @PreAuthorize("hasAnyAuthority('STUDENT','LIBRARIAN','STAFF')")
    @GetMapping("/viewAllBooks")
    public ResponseEntity<?> viewAllBooks() {
        return ResponseEntity.ok(bookService.viewAllBooks());
        }

    @GetMapping("/searchBook")
    public ResponseEntity<?> searchBook(@RequestParam String keyword) {
        return ResponseEntity.ok(bookService.searchBook(keyword));
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/searchBookByAuthorName")
    public ResponseEntity<?> searchBookByAuthorName(@RequestParam String authorName) {
        return ResponseEntity.ok(bookService.searchBookByKeyword(authorName));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @GetMapping("/reserveBook/{id}/{userId}")
    public ResponseEntity<?> reserveBook(@PathVariable Long id,@PathVariable Long userId) {
        return ResponseEntity.ok(bookService.reserveBook(id,userId));
    }

    @PutMapping("/returnBook/{id}")
    public ResponseEntity<?> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.returnBook(id));
    }
}
