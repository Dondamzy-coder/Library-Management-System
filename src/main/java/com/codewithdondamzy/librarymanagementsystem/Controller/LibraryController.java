package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.service.LibraryService;
import org.springframework.http.ResponseEntity;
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
    @GetMapping("/getLibraryById/{id}")
    public ResponseEntity<?> getLibraryById(@PathVariable Long id) {
        return ResponseEntity.ok(libraryService.getLibrary(id));
    }
    @GetMapping("/getLibraryByName")
    public ResponseEntity<?> getLibraryByName(@RequestParam String libraryName) {
        return ResponseEntity.ok(libraryService.getLibraryByName(libraryName));
    }
    @PostMapping("/updateLibraryById/{id}")
    public ResponseEntity<?> updateLibrary(@RequestBody CreateLibraryRequest createLibraryRequest,@PathVariable Long id ) {
        return ResponseEntity.ok(libraryService.updateLibrary(createLibraryRequest, id));
    }
    @DeleteMapping("/deleteLibraryById{id}")
    public ResponseEntity<?> deleteLibrary(CreateLibraryRequest createLibraryRequest,@PathVariable Long id) {
        return ResponseEntity.ok(libraryService.deleteLibrary(createLibraryRequest, id));
    }
}
