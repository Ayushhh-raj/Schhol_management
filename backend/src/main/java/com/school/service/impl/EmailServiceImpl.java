package com.school.service.impl;

import com.school.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    @Async
    public void sendEmail(String to, String subject, String body) {
        log.info("Sending text email to: {}, Subject: {}", to, subject);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.info("Text email successfully sent to {}", to);
        } catch (Exception ex) {
            log.error("Failed to send text email to {}: {}", to, ex.getMessage());
        }
    }

    @Override
    @Async
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        log.info("Sending HTML email to: {}, Subject: {}", to, subject);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("HTML email successfully sent to {}", to);
        } catch (Exception ex) {
            log.error("Failed to send HTML email to {}: {}", to, ex.getMessage());
        }
    }

    @Override
    @Async
    public void sendAccountCredentialsEmail(String to, String name, String username, String tempPassword) {
        String htmlContent = "<h3>Welcome to Smart School Management System!</h3>" +
                "<p>Dear " + name + ",</p>" +
                "<p>Your user profile has been successfully created. You can log in using the following portal credentials:</p>" +
                "<ul>" +
                "<li><b>Username:</b> " + username + "</li>" +
                "<li><b>Password:</b> " + tempPassword + "</li>" +
                "</ul>" +
                "<p>Please change your password immediately after logging in for safety.</p>" +
                "<br/><p>Best regards,<br/>School IT Administration</p>";
        sendHtmlEmail(to, "Your School Portal Login Credentials", htmlContent);
    }

    @Override
    @Async
    public void sendFeeAlertEmail(String to, String studentName, String feeName, BigDecimal amount, LocalDate dueDate) {
        String htmlContent = "<h3>School Fee Invoice Notice</h3>" +
                "<p>Dear Parent,</p>" +
                "<p>This is to inform you that a fee invoice has been generated for your child <b>" + studentName + "</b>:</p>" +
                "<ul>" +
                "<li><b>Fee Type:</b> " + feeName + "</li>" +
                "<li><b>Outstanding Amount:</b> $" + amount.toString() + "</li>" +
                "<li><b>Due Date:</b> " + dueDate.toString() + "</li>" +
                "</ul>" +
                "<p>Please pay the dues on or before the due date to avoid late fine charges.</p>" +
                "<br/><p>Best regards,<br/>Accounts Department</p>";
        sendHtmlEmail(to, "Fee Invoice Notification - " + feeName, htmlContent);
    }

    @Override
    @Async
    public void sendPaymentConfirmationEmail(String to, String studentName, String feeName, BigDecimal paidAmount, String receiptNumber) {
        String htmlContent = "<h3>School Fee Payment Confirmation</h3>" +
                "<p>Dear Parent,</p>" +
                "<p>We have successfully received the payment towards the fee invoice for <b>" + studentName + "</b>:</p>" +
                "<ul>" +
                "<li><b>Fee Type:</b> " + feeName + "</li>" +
                "<li><b>Amount Paid:</b> $" + paidAmount.toString() + "</li>" +
                "<li><b>Receipt Number:</b> " + receiptNumber + "</li>" +
                "</ul>" +
                "<p>You can download the official receipt copy directly from the student dashboard.</p>" +
                "<br/><p>Best regards,<br/>Accounts Department</p>";
        sendHtmlEmail(to, "Payment Confirmation Receipt - " + receiptNumber, htmlContent);
    }

    @Override
    @Async
    public void sendExamScheduledEmail(String to, String studentName, String examName, String subjectName, LocalDate date, LocalTime time) {
        String htmlContent = "<h3>Exam Schedule Alert</h3>" +
                "<p>Dear Student/Parent,</p>" +
                "<p>An exam slot has been scheduled for <b>" + studentName + "</b>:</p>" +
                "<ul>" +
                "<li><b>Exam:</b> " + examName + "</li>" +
                "<li><b>Subject:</b> " + subjectName + "</li>" +
                "<li><b>Date:</b> " + date.toString() + "</li>" +
                "<li><b>Time:</b> " + time.toString() + "</li>" +
                "</ul>" +
                "<p>We wish you the best of luck with your preparations.</p>" +
                "<br/><p>Best regards,<br/>Academic Office</p>";
        sendHtmlEmail(to, "Exam Scheduled: " + subjectName + " (" + examName + ")", htmlContent);
    }
}
