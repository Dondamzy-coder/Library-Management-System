package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryCategoryRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LibraryCategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class LibraryCategoryController {
    private final LibraryCategoryService libraryCategoryService;

    public LibraryCategoryController(LibraryCategoryService libraryCategoryService) {
        this.libraryCategoryService = libraryCategoryService;
    }

    @PostMapping("/createLibraryCategory")
    public ResponseEntity<?> createLibraryCategory(@RequestBody CreateLibraryCategoryRequest createLibraryCategoryRequest) {
        return ResponseEntity.ok(libraryCategoryService.createLibraryCategory(createLibraryCategoryRequest));
    }
    @GetMapping("/geLibraryCategoryById/{id}")
    public ResponseEntity<?> getLibraryCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(libraryCategoryService.getLibraryCategoryById(id));
    }
    @PutMapping("/updateLibraryCategoryById/{id}")
    public ResponseEntity<?> updateLibraryCategoryById(@RequestBody CreateLibraryCategoryRequest createLibraryCategoryRequest, @PathVariable Long id) {
        return ResponseEntity.ok(libraryCategoryService.updateLibraryCategoryById(createLibraryCategoryRequest, id));
    }
    @DeleteMapping("/deleteLibraryCategoryById/{id}")
    public ResponseEntity<?> deleteLibraryCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(libraryCategoryService.deleteLibraryCategory(id));
    }
}
