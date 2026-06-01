package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.*;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteBookResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetUserResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.models.UserMembershipType;
import com.codewithdondamzy.librarymanagementsystem.service.BookService;
import com.codewithdondamzy.librarymanagementsystem.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class UserController {
    private final UserService userService;
    private final BookService bookService;

    public UserController(UserService userService,BookService bookService) {
        this.userService = userService;
        this.bookService = bookService;
    }
    @PreAuthorize("permitAll()")
    @PostMapping("/createUser")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest createUserRequest) {
        return ResponseEntity.ok(userService.createUser(createUserRequest));
    }

    @PostMapping("/loginUser")
    public ResponseEntity<?> loginUser(@Valid @RequestBody CreateUserLoginRequest createUserLoginRequestRequest) {
        return ResponseEntity.ok(userService.userLogin(createUserLoginRequestRequest));
    }

    @PostMapping("/verifyUser")
    public ResponseEntity<?> verifyUser(@RequestBody CreateUserLoginRequest createUserLoginRequest, Authentication authentication) {
        return ResponseEntity.ok(userService.verifyUser(createUserLoginRequest,authentication));
    }


    @GetMapping("/getUserByid/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @GetMapping("/getAllUsers")
    public ResponseEntity<?> getAllUsers(Pageable pageable) {
        return ResponseEntity.ok(userService.getAllUsers(pageable));
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/borrowBookByBookTitle")
    public ResponseEntity<?> borrowBookByBookTitle(@RequestParam String title,Authentication authentication) {
        return ResponseEntity.ok(userService.borrowBookByBookTitle(title,authentication));
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/returnBookById/{id}")
    public ResponseEntity<?> returnBookById(@PathVariable Long id,Authentication authentication) {
        return ResponseEntity.ok(userService.returnBookById(id,authentication));
    }
//    @GetMapping("/viewAvailableBooks")
//    public ResponseEntity<?> viewAvailableBooks() {
//        return ResponseEntity.ok(userService.viewAvailableBooks());
//    }
    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/updateUserById/{id}")
    public ResponseEntity<?> updateUser(@RequestBody CreateUserRequest createUserRequest,
                                        @PathVariable Long id) {
        return ResponseEntity.ok(userService.updateUser(createUserRequest, id));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','LIBRARIAN')")
    @DeleteMapping("/deleteUserById/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }

    @PreAuthorize("hasAnyAuthority('ADMIN','LIBRARIAN')")
    @GetMapping("/findUserByEmail")
    public ResponseEntity<?> findUserByEmail(@RequestParam String emailAddress) {
        return ResponseEntity.ok(userService.findUserByEmail(emailAddress));
    }


    @GetMapping("/searchBooks")
    public ResponseEntity<?> searchBooks(@RequestParam String title) {
        return ResponseEntity.ok(userService.searchBooks(title));
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/viewBorrowingHistory/{UserId}")
    public ResponseEntity<?> viewBorrowingHistory(@PathVariable Long UserId,Authentication authentication) {
        return ResponseEntity.ok(userService.viewBorrowingHistory(UserId,authentication));
    }
//    @GetMapping("/checkSearchHistory")
//    public ResponseEntity<?> viewSearchHistory() {
//        return ResponseEntity.ok(userService.checkSearchHistory());
//    }
    @PreAuthorize("hasAuthority('STUDENT')")
    @PutMapping("/payFine/{fineId}/{loanId}")
    public ResponseEntity<?> payFine(Authentication authentication,@PathVariable Long fineId,@PathVariable Long loanId) {
        return ResponseEntity.ok(userService.payFine(authentication,fineId,loanId));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @GetMapping("/getBookStatus/{id}")
    public ResponseEntity<?> getBookStatus(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookStatus(id));
    }

    @GetMapping("/getBookById/{id}")
    public ResponseEntity<?> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }
    @GetMapping("/getBookByTitle/{title}")
    public ResponseEntity<?> getBookByTitle(@PathVariable String title) {
        return ResponseEntity.ok(userService.getBookByTitle(title));
    }
    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @DeleteMapping("/deleteLibrarianById/{id}")
    public ResponseEntity<?> deleteLibrarianById(@PathVariable Long id,@RequestParam UserMembershipType userMembershipType) {
        return ResponseEntity.ok(userService.deleteLibrarianById(id,userMembershipType));
    }
    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @PostMapping("/addBook")
    public ResponseEntity<?> addBook(@RequestBody CreateBookRequest createBookRequest,
                                     CreateLibraryRequest createLibraryRequest,
                                     CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        return ResponseEntity.ok(userService.addBook(createBookRequest, createLibraryRequest, createLibraryCategoryRequest));
    }
    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @DeleteMapping("/deleteBookById/{id}")
    public ResponseEntity<?> deleteBookById(@PathVariable Long id) {
        DeleteUserResponse bookToDelete = userService.deleteBookById(id);
        return ResponseEntity.ok(bookToDelete);
    }


    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @GetMapping("/receiveBookById/{userId}/{id}")
    public ResponseEntity<?> receiveBook(@PathVariable Long userId,@PathVariable Long id) {
        GetUserResponse bookToReceive = userService.receiveBook(userId,id);
        return ResponseEntity.ok(bookToReceive);
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @GetMapping("/manageUser")
    public ResponseEntity<?> manageUser(@RequestParam String emailAddress, Authentication authentication) {
        return ResponseEntity.ok(userService.manageUser(emailAddress,authentication));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @GetMapping("/issueBook")
    public ResponseEntity<?> issueBookById(@RequestParam String bookTitle, @RequestParam String userName) {
        return ResponseEntity.ok(userService.issueBookById(bookTitle,userName));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN','STUDENT')")
    @GetMapping("/checkFine")
    public ResponseEntity<?> checkFine(@RequestParam String userName) {
        GetUserResponse fineToCheck = userService.checkFine(userName);
        return ResponseEntity.ok(fineToCheck);
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @GetMapping("/organiseInventory")
    public ResponseEntity<?> organiseInventory(@RequestParam String category) {
        return ResponseEntity.ok(userService.organiseInventory(category));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @GetMapping("/calculateFine/{userId}/{loanId}/{fineId}")
    public ResponseEntity<?> calculateFine(@PathVariable Long userId,@PathVariable Long loanId,@PathVariable Long fineId) {
        return ResponseEntity.ok(userService.calculateFine(userId,loanId,fineId));
    }
}

