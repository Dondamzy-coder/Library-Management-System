//package com.codewithdondamzy.librarymanagementsystem.Controller;
//
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibrarianRequest;
//import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
//import com.codewithdondamzy.librarymanagementsystem.service.BookService;
//import com.codewithdondamzy.librarymanagementsystem.service.LibrarianService;
//import com.codewithdondamzy.librarymanagementsystem.service.LibraryCategoryService;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/LibraryMgtSysTest")
//public class LibrarianController {
//    private final LibrarianService librarianService;
//    private final LibraryCategoryService libraryCategoryService;
//    private final BookService bookService;
//
//    public LibrarianController(LibrarianService librarianService, LibraryCategoryService libraryCategoryService, BookService bookService) {
//        this.librarianService = librarianService;
//        this.libraryCategoryService = libraryCategoryService;
//        this.bookService = bookService;
//    }
//
//    @PostMapping("/createLibrarian")
//    public ResponseEntity<?> createLibrarian(@RequestBody CreateLibrarianRequest createLibrarianRequest) {
//        return ResponseEntity.ok(librarianService.createLibrarian(createLibrarianRequest));
//        }
//        @GetMapping("/getLibrarianById/{id}")
//    public ResponseEntity<?> getLibrarianById(@PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.getLibrarianById(id));
//        }
//        @PutMapping("/updateLibrarianById/{id}")
//         public ResponseEntity<?> updateLibrarian(@RequestBody CreateLibrarianRequest createLibrarianRequest, @PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.updateLibrarian(createLibrarianRequest, id));
//        }
//       @DeleteMapping("/deleteLibrarianById{id}")
//    public ResponseEntity<?> deleteLibrarian(@PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.deleteLibrarianById(id));
//       }
//       @PostMapping("/addBookById{id}")
//    public ResponseEntity<?> addBook(@RequestBody CreateBookRequest createBookRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest) {
//        return ResponseEntity.ok(librarianService.addBook(createBookRequest,createLibraryCategoryRequest));
//       }
//       @DeleteMapping("/deleteBookById{id}")
//       public ResponseEntity<?> deleteBook(@PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.deleteBookById(id));
//       }
//       @GetMapping("receiveBooks")
//       public ResponseEntity<?> receiveBooks(@PathVariable Long userId,@PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.receiveBook(userId,id));
//       }
//       @GetMapping("manageUsers")
//       public ResponseEntity<?> manageUsers(@RequestParam String emailAddress) {
//        return ResponseEntity.ok(librarianService.manageUser(emailAddress));
//       }
//       @GetMapping("/issueBookById{id}")
//    public ResponseEntity<?> issueBook(@PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.issueBookById(id));
//       }
//       @GetMapping("/getBookByTitle")
//    public ResponseEntity<?> getBookByTitle(@RequestParam String title) {
//        return ResponseEntity.ok(librarianService.getBookByTitle(title));
//       }
//       @GetMapping("/organiseInventory")
//    public ResponseEntity<?> organiseInventory(@RequestParam String category) {
//        return ResponseEntity.ok(librarianService.organiseInventory(category));
//       }
//       @GetMapping("/checkFine")
//    public ResponseEntity<?> checkFine() {
//        return ResponseEntity.ok(librarianService.checkFine());
//       }
//       @GetMapping("/getLibrarianByNameOfLibrary")
//    public ResponseEntity<?> getLibrarianByNameOfLibrary(@RequestParam String libraryName) {
//        return ResponseEntity.ok(librarianService.getLibrarianByNameOfLibrary(libraryName));
//    }
//    @GetMapping("/returnBookById{id}")
//    public ResponseEntity<?> returnBook(@PathVariable Long id) {
//        return ResponseEntity.ok(librarianService.returnBookById(id));
//    }
////    @GetMapping("/getBookById/{id}")
////    public ResponseEntity<?> getBookById(@PathVariable Long id) {
////        return ResponseEntity.ok(bookService.getBookById(id));
////    }
////    @PutMapping("/updateBookById/{id}")
////    public ResponseEntity<?> updateBookById(@RequestBody CreateBookRequest createBookRequest,@PathVariable Long id) {
////        return ResponseEntity.ok(bookService.updateBookById(createBookRequest,id));
////    }
//}
