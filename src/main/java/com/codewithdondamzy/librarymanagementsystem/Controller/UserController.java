package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserLoginRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.service.BookService;
import com.codewithdondamzy.librarymanagementsystem.service.UserService;
import jakarta.validation.Valid;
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
    public ResponseEntity<?> getUserById(@PathVariable Long id,Authentication authentication) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/getAllUsers")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PreAuthorize("hasAuthority('STAFF')")
    @GetMapping("/borrowBookByBookTitle")
    public ResponseEntity<?> borrowBookByBookTitle(@RequestParam String title) {
        return ResponseEntity.ok(userService.borrowBookByBookTitle(title));
    }
    @GetMapping("/returnBookById/{id}")
    public ResponseEntity<?> returnBookById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.returnBookById(id));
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
    @PreAuthorize("hasAuthority('ADMIN,LIBRARIAN')")
    @DeleteMapping("/deleteUserById/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.deleteUser(id));
    }

    @GetMapping("/findUserByEmail")
    public ResponseEntity<?> findUserByEmail(@RequestParam String emailAddress) {
        return ResponseEntity.ok(userService.findUserByEmail(emailAddress));
    }
    @GetMapping("/searchBooks/{title}")
    public ResponseEntity<?> searchBooks(@PathVariable String title) {
        return ResponseEntity.ok(userService.searchBooks(title));
    }
    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/viewBrowsingHistory/{id}")
    public ResponseEntity<?> viewBrowsingHistory(@PathVariable Long id) {
        return ResponseEntity.ok(userService.viewBurrowingHistory(id));
    }
//    @GetMapping("/checkSearchHistory")
//    public ResponseEntity<?> viewSearchHistory() {
//        return ResponseEntity.ok(userService.checkSearchHistory());
//    }
    @PutMapping("payFine")
    public ResponseEntity<?> payFine(@PathVariable Long id,@RequestParam Double fineAmount) {
        return ResponseEntity.ok(userService.payFine(id,fineAmount));
    }
}

