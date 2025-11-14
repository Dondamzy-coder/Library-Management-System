package com.codewithdondamzy.librarymanagementsystem.service;
//
//import com.codewithdondamzy.librarymanagementsystem.Utils.EmailValidator;
import com.codewithdondamzy.librarymanagementsystem.dtos.Request.CreateUserRequest;
import com.codewithdondamzy.librarymanagementsystem.models.Book;
import com.codewithdondamzy.librarymanagementsystem.models.BookStatus;
import com.codewithdondamzy.librarymanagementsystem.models.User;
import com.codewithdondamzy.librarymanagementsystem.repository.BookRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.LoanRepository;
import com.codewithdondamzy.librarymanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.awaitility.Awaitility.given;
import static org.junit.jupiter.api.Assertions.*;

class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    private BookRepository bookRepository;
    private LoanRepository loanRepository;

//    @Mock
//    private EmailValidator emailValidator;

    @Captor
    private ArgumentCaptor<User> userArgumentCaptor;

    private UserService userService;

//    @BeforeEach
//    void setUp() {
//        MockitoAnnotations.initMocks(this);
//        userService = new UserServiceImpl(userRepository,bookRepository,
//                loanRepository,emailValidator);
    }
//    @Test
//    void itShouldCreateUser() {
////        Given an email address and a user
//        String emailAddress = "dondamzy99@gmail.com";
//        User user = new User();
//        CreateUserRequest createUserRequest = new CreateUserRequest("Oluwadamilola","Taiwo","dondamzy99@gmail.com"
//                ,"07049952558", 5000.00);
////         No user with email passed
//        given(userRepository.findUserByEmailAddress(emailAddress))
//    }
  
//}