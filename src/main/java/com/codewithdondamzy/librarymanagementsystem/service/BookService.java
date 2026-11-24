package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateBookRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.*;

public interface BookService {
    CreateBookResponse createBook(CreateBookRequest createBookRequest, CreateLibraryCategoryRequest createLibraryCategoryRequest);

    GetBookResponse getBookById(Long id);

    GetBookResponse viewAllBooks();

    UpdateBookResponse updateBookById(CreateBookRequest createBookRequest,Long id);

    DeleteBookResponse deleteBook( Long id);

    GetUserResponse viewAvailableBooks();

    GetBookResponse searchBook(String keyword);

    GetBookResponse searchBookByKeyword(String author);

    GetBookResponse getBookStatus(Long id);

    GetBookResponse reserveBook(Long id,Long userId);
    GetBookResponse returnBook(Long id);
}