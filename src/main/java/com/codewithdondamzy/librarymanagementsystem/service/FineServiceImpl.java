package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateFineRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateFineResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Fine;
import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import com.codewithdondamzy.librarymanagementsystem.repository.FineRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
@Service
public class FineServiceImpl implements FineService {
    private final FineRepository fineRepository;

    public FineServiceImpl(FineRepository fineRepository) {
        this.fineRepository = fineRepository;
    }

    @Override
    public CreateFineResponse createFine(CreateFineRequest createFineRequest) {
        CreateFineResponse createFineResponse = new CreateFineResponse();
        try {
            Fine fine = new Fine();
            fine.setUserId(createFineRequest.getUserId());
            fine.setLoanId(createFineRequest.getLoanId());
            fine.setAmount(createFineRequest.getAmount());
            fine.setFineStatus(createFineRequest.getFineStatus());
            fineRepository.save(fine);
            createFineResponse.setStatusCode(200);
            createFineResponse.setMessage("Fine created successfully");
            createFineResponse.setFineStatus(FineStatus.PENDING);
            return createFineResponse;
        } catch (Exception e) {
            createFineResponse.setStatusCode(500);
            createFineResponse.setMessage("Error while creating fine");
            createFineResponse.setFineStatus(FineStatus.PENDING);
        }
        return createFineResponse;
    }

    @Override
    public CreateFineResponse updateFine(Long id, CreateFineRequest createFineRequest) {
        CreateFineResponse createFineResponse = new CreateFineResponse();
        try {
            Optional<Fine> fine = fineRepository.findById(id);
            if (fine.isEmpty()) {
                createFineResponse.setStatusCode(404);
                createFineResponse.setMessage("Fine not found");
                return createFineResponse;
            }
            Fine fineToUpdate = fine.get();
            fineToUpdate.setAmount(createFineRequest.getAmount());
            fineToUpdate.setUserId(createFineRequest.getUserId());
            fineToUpdate.setLoanId(createFineRequest.getLoanId());
            fineToUpdate.setFineStatus(createFineRequest.getFineStatus());
            fineRepository.save(fineToUpdate);
            createFineResponse.setStatusCode(200);
            createFineResponse.setMessage("Fine updated successfully");
            return createFineResponse;
        } catch (Exception e) {
            createFineResponse.setStatusCode(500);
            createFineResponse.setMessage("Error while updating fine");
            createFineResponse.setFineStatus(FineStatus.PENDING);
        }
        return createFineResponse;
    }

    @Override
    public CreateFineResponse getFineById(Long id) {
        CreateFineResponse createFineResponse = new CreateFineResponse();
        try {
            Optional<Fine> fine = fineRepository.findById(id);
            if (fine.isEmpty()) {
                createFineResponse.setStatusCode(404);
                createFineResponse.setMessage("Fine not found");
                return createFineResponse;
            }
            createFineResponse.setStatusCode(200);
            createFineResponse.setFineStatus(FineStatus.PENDING);
            return createFineResponse;
        } catch (Exception e) {
            createFineResponse.setStatusCode(500);
            createFineResponse.setMessage("Error while retrieving fine");
        }
        return createFineResponse;
    }

    @Override
    public CreateFineResponse deleteFine(Long id) {
        CreateFineResponse createFineResponse = new CreateFineResponse();
        try {
            Optional<Fine> fine = fineRepository.findById(id);
            if (fine.isEmpty()) {
                createFineResponse.setStatusCode(404);
                createFineResponse.setMessage("Fine not found");
                return createFineResponse;
            }
            fineRepository.deleteById(id);
            createFineResponse.setStatusCode(200);
            createFineResponse.setMessage("Fine deleted successfully");
            return createFineResponse;
        } catch (Exception e) {
            createFineResponse.setStatusCode(500);
            createFineResponse.setMessage("Error while deleting fine");
        }
        return createFineResponse;
    }

    @Override
    public CreateFineResponse getAllFines() {
        CreateFineResponse createFineResponse = new CreateFineResponse();
        List<Fine> allFine = fineRepository.findAll();
        if(allFine.isEmpty()) {
            createFineResponse.setStatusCode(404);
            createFineResponse.setMessage("Fines not found");
        }
        List<Fine> sortedFineList = new ArrayList<>(allFine);
        createFineResponse.setStatusCode(200);
        createFineResponse.setMessage("Fines found successfully!");
        createFineResponse.setData(sortedFineList);

    }
}