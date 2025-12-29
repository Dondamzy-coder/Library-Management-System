package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.OnboardingResponse;
import com.codewithdondamzy.librarymanagementsystem.models.User;

public interface OnboardingService {
    OnboardingResponse onboardNewUser(User user,String libraryName);

    OnboardingResponse onboardNewLibrary(CreateLibraryRequest request);

    OnboardingResponse assignUserToLibrary(Long userId, Long libraryId);

    OnboardingResponse initializeDefaultLibraryCategorySetup(Long libraryId);
    // creates default categories, shelves, rules

    OnboardingResponse onboardAdminUser(CreateUserRequest createUserRequest);
}
