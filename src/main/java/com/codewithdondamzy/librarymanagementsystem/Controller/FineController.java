package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateFineRequest;
import com.codewithdondamzy.librarymanagementsystem.service.FineService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class FineController {
    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @PostMapping("/createFine")
    public ResponseEntity<?> createFine(@RequestBody CreateFineRequest createFineRequest) {
        return ResponseEntity.ok(fineService.createFine(createFineRequest));
    }

    @PutMapping("/updateFineById/{id}")
    public ResponseEntity<?> updateFineById(@RequestBody CreateFineRequest createFineRequest, @PathVariable Long id) {
        return ResponseEntity.ok(fineService.updateFine(id,createFineRequest));
    }
    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @GetMapping("/getFineById/{id}")
    public ResponseEntity<?> getFineById(@PathVariable Long id) {
        return ResponseEntity.ok(fineService.getFineById(id));
    }
    @DeleteMapping("/deleteFineById/{id}")
    public ResponseEntity<?> deleteFineById(@PathVariable Long id) {
        return ResponseEntity.ok(fineService.deleteFine(id));
    }
}
