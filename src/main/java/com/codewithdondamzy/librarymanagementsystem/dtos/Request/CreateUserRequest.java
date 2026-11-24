package com.codewithdondamzy.librarymanagementsystem.dtos.Request;

import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.Library;
import com.codewithdondamzy.librarymanagementsystem.models.UserMembershipType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.hibernate.annotations.processing.Pattern;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

@Data
public class CreateUserRequest {

    private String firstName;
    private String lastName;
    @NotBlank(message = "This field is required")
    private String emailAddress;
    @NotBlank(message = "This field is required")
    private String phoneNumber;
    private String username;
    private String password;
    private UserMembershipType userMembershipType;
    @Enumerated(value = EnumType.STRING)
    private Boolean isPaidFine = false;
    @Enumerated(value = EnumType.STRING)
    private String lastFinePaidDate = null;
    @Enumerated(value = EnumType.STRING)
    private Double lastFineAmount = null;
    private String libraryName;

    private static boolean isValidPassword(String password) {
        if(password == null) {
            return false;
        }
        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[@#$%^&+=!]).{8,}$");
    }
}
