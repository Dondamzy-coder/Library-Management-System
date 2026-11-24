package com.codewithdondamzy.librarymanagementsystem.controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class LibraryController {
    private final LibraryService libraryService;

    public LibraryController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }


    @PostMapping("/createLibrary")
    public ResponseEntity<?> createLibrary(@RequestBody CreateLibraryRequest createLibraryRequest) {
        return ResponseEntity.ok(libraryService.createLibrary(createLibraryRequest));
    }
    @PreAuthorize("hasAuthority('STUDENT')")
    @GetMapping("/getLibraryById/{id}")
    public ResponseEntity<?> getLibraryById(@PathVariable Long id) {
        return ResponseEntity.ok(libraryService.getLibrary(id));
    }

    @GetMapping("/getAllLibraries")
    public ResponseEntity<?> getAllLibraries() {
        return ResponseEntity.ok(libraryService.getAllLibraries());
    }
    @PreAuthorize("hasAnyAuthority('LIBRARIAN','STUDENT')")
    @GetMapping("/getLibraryByName")
    public ResponseEntity<?> getLibraryByName(@RequestParam String libraryName) {
        return ResponseEntity.ok(libraryService.getLibraryByName(libraryName));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @PutMapping("/updateLibraryById/{id}")
    public ResponseEntity<?> updateLibrary(@RequestBody CreateLibraryRequest createLibraryRequest,@PathVariable Long id ) {
        return ResponseEntity.ok(libraryService.updateLibrary(createLibraryRequest, id));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @DeleteMapping("/deleteLibraryById{id}")
    public ResponseEntity<?> deleteLibrary(CreateLibraryRequest createLibraryRequest,@PathVariable Long id) {
        return ResponseEntity.ok(libraryService.deleteLibrary(createLibraryRequest, id));
    }
}
