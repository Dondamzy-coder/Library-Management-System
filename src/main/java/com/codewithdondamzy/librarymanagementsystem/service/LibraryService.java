package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.DeleteLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.GetLibraryResponse;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.UpdateLibraryResponse;

public interface LibraryService {
    CreateLibraryResponse createLibrary(CreateLibraryRequest createLibraryRequest);

    GetLibraryResponse getLibrary(Long id);

    UpdateLibraryResponse updateLibrary(CreateLibraryRequest createLibraryRequest, Long id);

    DeleteLibraryResponse deleteLibrary(CreateLibraryRequest createLibraryRequest, Long Id);

    GetLibraryResponse getLibraryByName(String libraryName);


    GetLibraryResponse getAllLibraries();
}
