//package com.codewithdondamzy.librarymanagementsystem.utils;

//import com.codewithdondamzy.librarymanagementsystem.Utils.EmailValidator;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.params.ParameterizedTest;
//import org.junit.jupiter.params.provider.CsvSource;
//
//import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
//
//class EmailValidatorTest {
//
//    private EmailValidator emailValidator;
//    @BeforeEach
//    void setUp() {
//        emailValidator = new EmailValidator();
//    }
//
//
//    @ParameterizedTest
//    @CsvSource({"dondamzy99@gmail.com, true",
//            "dondamzy99gmail.com, false"})
//    void itShouldValidateEmail(String emailAddress,boolean expected) {
////        When
//        boolean isValid = emailValidator.test(emailAddress);
////        Then
//        assertThat(isValid).isEqualTo(expected);
//    }
//}
