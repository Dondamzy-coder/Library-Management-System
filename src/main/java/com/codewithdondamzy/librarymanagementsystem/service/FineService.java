package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateFineRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateFineResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Fine;
import org.springframework.stereotype.Service;

import java.util.List;


public interface FineService {
    CreateFineResponse createFine(CreateFineRequest createFineRequest);

    CreateFineResponse updateFine(Long id, CreateFineRequest createFineRequest);

    CreateFineResponse getFineById(Long id);

    CreateFineResponse deleteFine(Long id);

   CreateFineResponse getAllFines();

//    CreateFineResponse issueFine(Long id, Double fineAmount);
}
