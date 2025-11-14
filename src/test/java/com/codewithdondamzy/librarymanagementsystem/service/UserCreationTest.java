package com.codewithdondamzy.librarymanagementsystem.service;

import com.codewithdondamzy.librarymanagementsystem.Utils.UserCreation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

public class UserCreationTest {

    private UserCreation userCreation;
    @BeforeEach
    void setUp() {
        userCreation = new UserCreation();
    }
    @Test
    void validateUserCreation() {
//        Given
        String firstName = "Oluwadamilola";
//        String lastName = "Taiwo";
//        String emailAddress = "dondamzy99@gmail.com";
//        String phoneNumber = "08149952558";
//        String password = "1234567";
//        When
        boolean isCreated = userCreation.test(firstName);
//        Then
        assertThat(isCreated).isTrue();

    }
}
