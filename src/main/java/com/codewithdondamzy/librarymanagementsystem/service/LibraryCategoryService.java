package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLibraryCategoryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLibraryCategoryResponse;

public interface LibraryCategoryService {
    CreateLibraryCategoryResponse createLibraryCategory(CreateLibraryCategoryRequest createLibraryCategoryRequest);

    GetLibraryCategoryResponse getLibraryCategoryById(Long id);

    GetLibraryCategoryResponse getAllLibraryCategory();

    UpdateLibraryCategoryResponse updateLibraryCategoryById(CreateLibraryCategoryRequest createLibraryCategoryRequest, Long id);

    DeleteLibraryCategoryResponse deleteLibraryCategory(Long id);

    GetLibraryCategoryResponse getLibraryCategoryByName(String categoryName);

    GetLibraryCategoryResponse getListOfBooksInCategory();

}
