package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserLoginRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetUserResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateUserResponse;
import org.springframework.security.core.Authentication;

public interface UserService {
    CreateUserResponse createUser(CreateUserRequest createUserRequest);

    CreateUserResponse userLogin(CreateUserLoginRequest createUserLoginRequest);

    CreateUserResponse verifyUser(CreateUserLoginRequest createUserLoginRequest, Authentication authentication);

    GetUserResponse getUserById(Long id);

    UpdateUserResponse updateUser(CreateUserRequest createUserRequest, Long id);

    DeleteUserResponse deleteUser(Long id);

    GetUserResponse getAllUsers();

    GetUserResponse borrowBookByBookTitle(String bookTitle);

    GetUserResponse returnBookById(Long id);

    GetUserResponse viewAvailableBooks();

    GetUserResponse searchBooks(String title);

    GetUserResponse viewBurrowingHistory(Long userId);

    CreateUserResponse findUserByEmail(String emailAddress);

    GetUserResponse viewBorrowingHistory(Long userId);

    GetUserResponse payFine(Long id,Double fineAmount);


}
