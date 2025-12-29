package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LibraryCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class LibraryCategoryController {
    private final LibraryCategoryService libraryCategoryService;

    public LibraryCategoryController(LibraryCategoryService libraryCategoryService) {
        this.libraryCategoryService = libraryCategoryService;
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/createLibraryCategory")
    public ResponseEntity<?> createLibraryCategory(@RequestBody CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        return ResponseEntity.ok(libraryCategoryService.createLibraryCategory(createLibraryCategoryRequest));
    }
    @PreAuthorize("permitAll()")
    @GetMapping("/getLibraryCategoryById/{id}")
    public ResponseEntity<?> getLibraryCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(libraryCategoryService.getLibraryCategoryById(id));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @PutMapping("/updateLibraryCategoryById/{id}/{libraryId}")
    public ResponseEntity<?> updateLibraryCategoryById(@RequestBody CreateLibraryCategoryRequest createLibraryCategoryRequest,
                                                       @PathVariable Long id,@PathVariable Long libraryId) {
        return ResponseEntity.ok(libraryCategoryService.updateLibraryCategoryById(createLibraryCategoryRequest,id,libraryId));
    }


    @GetMapping("/getAllLibraryCategory")
    public ResponseEntity<?> getAllLibraryCategory() {
        return ResponseEntity.ok(libraryCategoryService.getAllLibraryCategory());
    }

    @GetMapping("/getAllLibraryCategoryByName")
    public ResponseEntity<?> getAllLibraryCategoryByName(@RequestParam String libraryName) {
        return ResponseEntity.ok(libraryCategoryService.getLibraryCategoryByName(libraryName));
    }

    @PreAuthorize("hasAnyAuthority('LIBRARIAN','STUDENT')")
    @GetMapping("/getAllBooksInLibraryCategory")
    public ResponseEntity<?> getAllBooksInLibraryCategory() {
        return ResponseEntity.ok(libraryCategoryService.getListOfBooksInCategory());
    }


    @PreAuthorize("hasAnyAuthority('LIBRARIAN','ADMIN')")
    @DeleteMapping("/deleteLibraryCategoryById/{id}")
    public ResponseEntity<?> deleteLibraryCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(libraryCategoryService.deleteLibraryCategory(id));
    }
}
