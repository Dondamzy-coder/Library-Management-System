//package com.codewithdondamzy.librarymanagementsystem.dtos.Request;
//
//import com.codewithdondamzy.librarymanagementsystem.models.Book;
//import jakarta.validation.constraints.NotBlank;
//import lombok.Data;
//import org.mindrot.jbcrypt.BCrypt;
//
//import java.util.List;
//
//@Data
//public class CreateLibrarianRequest {
//    @NotBlank(message = "This field is required")
//    private String firstName;
//    private String lastName;
//    @NotBlank(message = "This field is required")
//    private String email;
//    private String password;
//    private List<Book> books;
//    private String LibraryName;
//
//    public String getPassword() {
//        if (CreateLibrarianRequest.isValidPassword(password))
//            return BCrypt.hashpw(password, BCrypt.gensalt());
//        else
//            throw new RuntimeException("password must contain at least one " +
//                    "capital letter, small letter and special characters");
//    }
//
//
//    private static boolean isValidPassword(String password) {
//        if(password == null) {
//            return false;
//        }
//        return password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*[@#$%^&+=!]).{8,}$");
//    }
//}
