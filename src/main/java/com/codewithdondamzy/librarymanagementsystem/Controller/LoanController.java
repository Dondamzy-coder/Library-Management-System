package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanservice) {
        this.loanService = loanservice;
    }
    @PostMapping("/createLoan")
    public ResponseEntity<?> createLoan(@RequestBody CreateLoanRequest createLoanRequest) {
        return ResponseEntity.ok(loanService.createLoan(createLoanRequest));
    }
    @GetMapping("/getLoanById/{id}")
    public ResponseEntity<?> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }
    @GetMapping("/borrowBookById/{id}")
    public ResponseEntity<?> borrowBookById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.borrowBookById(id));
    }
    @GetMapping("/returnBookByBookTitle")
    public ResponseEntity<?> returnBookById(@RequestParam String title) {
        return ResponseEntity.ok(loanService.returnBookByBookTitle(title));
    }
    @GetMapping("/getLoanBYuserPhoneNumber")
    public ResponseEntity<?> getLoanByUserPhoneNumber(@RequestParam String phoneNumber) {
        return ResponseEntity.ok(loanService.getLoanByUserPhoneNumber(phoneNumber));
    }
    @PutMapping("/updateLoanById/{id}")
    public ResponseEntity<?> updateLoanById(@RequestBody CreateLoanRequest createLoanRequest, @PathVariable Long id) {
        return ResponseEntity.ok(loanService.updateLoanById(createLoanRequest, id));
    }
    @DeleteMapping("/deleteLoanById/{id}")
    public ResponseEntity<?> deleteLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.deleteLoanById(id));
    }
    @PostMapping("manageLoanTransactions{id}")
    public <userId> ResponseEntity<?> manageLoanTransactions(@PathVariable Long id, Long userId, @RequestParam Boolean isBorrowing) {
        return ResponseEntity.ok(loanService.manageTransactions(id, id, isBorrowing));
    }
    @GetMapping("/checkIfLoanIsOverdue")
    public ResponseEntity<?> checkIfLoanIsOverdue(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.checkIfOverdue(id));
    }
}
