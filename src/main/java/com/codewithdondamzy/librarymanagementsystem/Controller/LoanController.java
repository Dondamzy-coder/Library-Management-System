package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/libraryMgtSys")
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
    @GetMapping("/returnBookById/{id}")
    public ResponseEntity<?> returnBookById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.returnBookById(id));
    }
    @GetMapping("/getLoanBYuserId{id}")
    public ResponseEntity<?> getLoanByUserId(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanByUserId(id));
    }
    @PutMapping("/updateLoanById/{id}")
    public ResponseEntity<?> updateLoanById(@RequestBody CreateLoanRequest createLoanRequest, @PathVariable Long id) {
        return ResponseEntity.ok(loanService.updateLoanById(createLoanRequest, id));
    }
    @DeleteMapping("/deleteLoanById/{id}")
    public ResponseEntity<?> deleteLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.deleteLoanById(id));
    }
    @PostMapping("manageLoanTransactions")
    public <userId> ResponseEntity<?> manageLoanTransactions(@PathVariable Long id, Long userId, @RequestParam Boolean isBorrowing) {
        return ResponseEntity.ok(loanService.manageTransactions(id, id, isBorrowing));
    }
}
