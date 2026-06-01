package com.codewithdondamzy.librarymanagementsystem.service;

import jakarta.mail.MessagingException;
import org.springframework.http.converter.json.GsonBuilderUtils;

public interface EmailService {
    void send(String toMail, String email);

    void sendEmail(String recipientEmail, String name, String link);

    void sendEmailForSuccessfulOrder(String recipientEmail, String name, Integer orderId) throws MessagingException;

    String buildEmail(String name, String link);

    void sendOtp(String toMail, String otp);

    void emailForAssignRole(String recipientEmail, String name) throws MessagingException;


}
