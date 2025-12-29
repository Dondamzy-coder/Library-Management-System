package com.codewithdondamzy.librarymanagementsystem.Controller;

import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateLibraryRequest;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.service.OnboardingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/LibraryMgtSysTest")
public class OnboardingController {
    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/onboardNewUser")
    public ResponseEntity<?> onboardNewUser(@RequestBody User user,@RequestParam String libraryName) {
        return ResponseEntity.ok(onboardingService.onboardNewUser(user,libraryName));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/onboardNewLibrary")
    public ResponseEntity<?> onboardNewLibrary(@RequestBody CreateLibraryRequest request) {
        return ResponseEntity.ok(onboardingService.onboardNewLibrary(request));
    }


    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/assignUserToLibrary/{userId}/{libraryId}")
    public ResponseEntity<?> assignUserToLibrary(@PathVariable Long userId, @PathVariable Long libraryId) {
        return ResponseEntity.ok(onboardingService.assignUserToLibrary(userId,libraryId));
    }


    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/initializeDefaultLibraryCategorySetup/{libraryId}")
    public  ResponseEntity<?> initializeDefaultLibraryCategorySetup(@PathVariable Long libraryId) {
        return ResponseEntity.ok(onboardingService.initializeDefaultLibraryCategorySetup(libraryId));
    }

    @PreAuthorize("hasAuthority('LIBRARIAN')")
    @PutMapping("/onboardAdminUser")
    public ResponseEntity<?> onboardAdminUser(@RequestBody CreateUserRequest createUserRequest) {
        return ResponseEntity.ok(onboardingService.onboardAdminUser(createUserRequest));
    }
}
