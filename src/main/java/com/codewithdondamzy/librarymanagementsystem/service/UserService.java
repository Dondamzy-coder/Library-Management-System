package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.*;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.*;
import com.codewithdondamzy.librarymanagementsystem.models.UserMembershipType;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface UserService {
    CreateUserResponse createUser(CreateUserRequest createUserRequest);

    CreateUserResponse userLogin(CreateUserLoginRequest createUserLoginRequest);

    CreateUserResponse verifyUser(CreateUserLoginRequest createUserLoginRequest, Authentication authentication);

    GetUserResponse getUserById(Long id);

    UpdateUserResponse updateUser(CreateUserRequest createUserRequest, Long id);

    DeleteUserResponse deleteUser(Long id);

    GetUserResponse getAllUsers(Pageable pageable);

    GetUserResponse borrowBookByBookTitle(String bookTitle, Authentication authentication);

    GetUserResponse returnBookById(Long id, Authentication authentication);

    GetUserResponse viewAvailableBooks();

    GetUserResponse searchBooks(String title);

    GetUserResponse viewBurrowingHistory(Long userId);

    CreateUserResponse findUserByEmail(String emailAddress);

    GetUserResponse viewBorrowingHistory(Long userId,Authentication authentication);

    GetUserResponse payFine(Authentication authentication,Long fineId,Long loanId);

    DeleteUserResponse deleteLibrarianById(Long id, UserMembershipType userMembershipType);

    CreateUserResponse addBook(CreateBookRequest createBookRequest, CreateLibraryRequest createLibraryRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest);

    DeleteUserResponse deleteBookById(Long id);

    GetUserResponse receiveBook(Long userId,Long id);

    GetUserResponse manageUser(String emailAddress,Authentication authentication);

    GetUserResponse issueBookById(String bookTitle,String userName);

    GetUserResponse getBookByTitle(String title);

    GetUserResponse checkFine(String userName);

    GetUserResponse organiseInventory(String category);

    GetUserResponse calculateFine(Long userId,Long fineId,Long loanId);



}
