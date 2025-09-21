package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserLoginRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.service.BookService;
import com.codewithdondamzy.librarymanagementsystem.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSys")
public class UserController {
    private final UserService userService;
    private final BookService bookService;

    public UserController(UserService userService,BookService bookService) {
        this.userService = userService;
        this.bookService = bookService;
    }
    @PostMapping("/createUser")
    public ResponseEntity<?> createUser(@RequestBody CreateUserRequest createUserRequest) {
        return ResponseEntity.ok(userService.createUser(createUserRequest));
    }
    @PostMapping("/loginUser")
    public ResponseEntity<?> loginUser(@RequestBody CreateUserLoginRequest createUserLoginRequestRequest) {
        return ResponseEntity.ok(userService.userLogin(createUserLoginRequestRequest));
    }
    @GetMapping("/getUserByid/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
    @GetMapping("/getAllUsers")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
    @GetMapping("/borrowBookById/{id}")
    public ResponseEntity<?> borrowBookById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.borrowBookById(id));
    }
    @GetMapping("/returnBookById/{id}")
    public ResponseEntity<?> returnBookById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.returnBookById(id));
    }
//    @GetMapping("/viewAvailableBooks")
//    public ResponseEntity<?> viewAvailableBooks() {
//        return ResponseEntity.ok(userService.viewAvailableBooks());
//    }
    @PostMapping("/updateUserById{id}")
    public ResponseEntity<?> updateUser(@RequestBody CreateUserRequest createUserRequest,
                                        @PathVariable Long id) {
        return ResponseEntity.ok(userService.updateUser(createUserRequest, id));
    }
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
    @GetMapping("/viewBrowsingHistory{id}")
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

