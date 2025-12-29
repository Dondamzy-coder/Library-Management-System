package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLoanRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LoanService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.AuthenticatedPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class LoanController {
    private final LoanService loanService;

    public LoanController(LoanService loanservice) {
        this.loanService = loanservice;
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @PostMapping("/createLoan")
    public ResponseEntity<?> createLoan(@RequestBody CreateLoanRequest createLoanRequest) {
        return ResponseEntity.ok(loanService.createLoan(createLoanRequest));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @GetMapping("/getLoanById/{id}")
    public ResponseEntity<?> getLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getLoanById(id));
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/borrowBookById/{id}")
    public ResponseEntity<?> borrowBookById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.borrowBookById(id));
    }

    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/returnBookByBookTitle")
    public ResponseEntity<?> returnBookByTitle(@RequestParam String title, Authentication authentication) {
        return ResponseEntity.ok(loanService.returnBookByBookTitle(title,authentication));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @GetMapping("/getLoanByUserPhoneNumber/{loanId}")
    public ResponseEntity<?> getLoanByUserPhoneNumber(@PathVariable Long loanId,Authentication authentication) {
        return ResponseEntity.ok(loanService.getLoanByUserPhoneNumber(loanId,authentication));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/updateLoanById/{id}")
    public ResponseEntity<?> updateLoanById(@RequestBody CreateLoanRequest createLoanRequest, @PathVariable Long id,Authentication authentication) {
        return ResponseEntity.ok(loanService.updateLoanById(createLoanRequest, id,authentication));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @DeleteMapping("/deleteLoanById/{id}")
    public ResponseEntity<?> deleteLoanById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.deleteLoanById(id));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PostMapping("manageLoanTransactions/{id}/{userId}")
    public <userId> ResponseEntity<?> manageLoanTransactions(@PathVariable Long id,@PathVariable Long userId, @RequestParam Boolean isBorrowing) {
        return ResponseEntity.ok(loanService.manageTransactions(id, userId, isBorrowing));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','STUDENT')")
    @GetMapping("/checkIfLoanIsOverdue/{id}")
    public ResponseEntity<?> checkIfLoanIsOverdue(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.checkIfOverdue(id));
    }

    @GetMapping("/getLoanByReturnDate")
    public ResponseEntity<?> getLoanByReturnDate(@RequestParam LocalDate returnDate) {
        return ResponseEntity.ok(loanService.getLoanByReturnDate(returnDate));
    }
}
