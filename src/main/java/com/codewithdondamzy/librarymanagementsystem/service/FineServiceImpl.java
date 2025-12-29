package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateFineRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Response.CreateFineResponse;
import com.codewithdondamzy.librarymanagementsystem.models.Fine;
import com.codewithdondamzy.librarymanagementsystem.models.FineStatus;
import com.codewithdondamzy.librarymanagementsystem.models.Loan;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.repository.FineRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LoanRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class FineServiceImpl implements FineService {
    private final FineRepository fineRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    public FineServiceImpl(FineRepository fineRepository, LoanRepository loanRepository, UserRepository userRepository) {
        this.fineRepository = fineRepository;
        this.loanRepository = loanRepository;

        this.userRepository = userRepository;
    }

    @Override
    public CreateFineResponse createFine(CreateFineRequest createFineRequest) {
        CreateFineResponse createFineResponse = new CreateFineResponse();
        Optional<Loan> loan = loanRepository.findById(createFineRequest.getLoanId());
        if(loan.isEmpty()) {
            createFineResponse.setStatusCode(404);
            createFineResponse.setMessage("Loan not found");
            return createFineResponse;
        }
        Optional<User> user = userRepository.findUserById(createFineRequest.getUserId());
        if(user.isEmpty()) {
            createFineResponse.setStatusCode(404);
            createFineResponse.setMessage("User cannot be found with loan + loan id: " + createFineRequest.getLoanId() + "" +
                    " and user id: " + createFineRequest.getUserId());
            return createFineResponse;
        }
        Loan loanToFind = loan.get();
        User userToFind = user.get();
//        Optional<Fine> newFine = Optional.ofNullable(fineRepository.
//        if(newFine.isEmpty()) {
//            createFineResponse.setStatusCode(400);
//            createFineResponse.setMessage("Fine for this user already exists");
//            return createFineResponse;
        try {
            Fine fine = Fine.builder()
                    .user(userToFind)
                    .loan(loanToFind)
                    .fineUUID(UUID.randomUUID().toString())
                    .amount(createFineRequest.getAmount())
                    .fineStatus(createFineRequest.getFineStatus())
                    .build();
//            fine.setFirstName(createFineRequest.getFirstName());
//            fine.setLoanId(createFineRequest.getLoanId());
//            fine.setAmount(createFineRequest.getAmount());
//            fine.setFineStatus(createFineRequest.getFineStatus());
//            fine.setFineUUID(UUID.randomUUID().toString());
            fineRepository.save(fine);
            createFineResponse.setStatusCode(200);
            createFineResponse.setMessage("Fine created successfully");
            createFineResponse.setFineStatus(FineStatus.PENDING);
            createFineResponse.setData(fine);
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
            Loan loanToUpdate = fineToUpdate.getLoan();
            fineToUpdate.setAmount(createFineRequest.getAmount());
            fineToUpdate.setUser(fineToUpdate.getUser());
            fineToUpdate.setLoan(loanToUpdate);
            fineToUpdate.setFineStatus(createFineRequest.getFineStatus());
            fineRepository.save(fineToUpdate);
            createFineResponse.setStatusCode(200);
            createFineResponse.setMessage("Fine updated successfully");
            createFineResponse.setData(fineToUpdate);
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
            createFineResponse.setFineStatus(FineStatus.UNPAID);
            createFineResponse.setMessage("Fine gotten successfully!!");
            createFineResponse.setData(fine);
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
            if(!(fine.get().getFineStatus() == FineStatus.PAID)) {
                createFineResponse.setStatusCode(403);
                createFineResponse.setMessage("Fine cannot be deleted as it is not paid yet");
                createFineResponse.setData(fine);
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
        return createFineResponse;
    }
}