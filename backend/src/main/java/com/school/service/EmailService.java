package com.school.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
    void sendHtmlEmail(String to, String subject, String htmlContent);
    
    // Automatic alerts
    void sendAccountCredentialsEmail(String to, String name, String username, String tempPassword);
    void sendFeeAlertEmail(String to, String studentName, String feeName, BigDecimal amount, LocalDate dueDate);
    void sendPaymentConfirmationEmail(String to, String studentName, String feeName, BigDecimal paidAmount, String receiptNumber);
    void sendExamScheduledEmail(String to, String studentName, String examName, String subjectName, LocalDate date, LocalTime time);
}
