package com.hospital.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username:noreply@hospital.com}")
    private String fromEmail;

    @Value("${spring.mail.host:}")
    private String mailHost;

    private boolean isMailConfigured() {
        boolean hasCustomHost = mailHost != null
                && !mailHost.isBlank()
                && !"smtp.gmail.com".equals(mailHost);
        boolean hasCustomSender = fromEmail != null
                && !"noreply@hospital.com".equals(fromEmail)
                && !"your_email@gmail.com".equals(fromEmail);
        return hasCustomHost || hasCustomSender;
    }

    @Async
    public void sendAppointmentConfirmation(String toEmail, String patientName, String doctorName,
            String department, LocalDate appointmentDate, String timeSlot, String bookingCode) {
        Context context = new Context();
        context.setVariable("patientName", patientName);
        context.setVariable("doctorName", doctorName);
        context.setVariable("department", department);
        context.setVariable("appointmentDate", appointmentDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        context.setVariable("timeSlot", timeSlot);
        context.setVariable("bookingCode", bookingCode);

        sendTemplateEmail(toEmail, "Appointment Confirmation - " + bookingCode,
                "email/appointment-confirmation", context);
    }

    @Async
    public void sendPaymentReceipt(String toEmail, String patientName, String invoiceNumber,
            BigDecimal amount, String paymentMethod, String transactionRef) {
        Context context = new Context();
        context.setVariable("patientName", patientName);
        context.setVariable("invoiceNumber", invoiceNumber);
        context.setVariable("amount", amount.toString());
        context.setVariable("paymentMethod", paymentMethod);
        context.setVariable("transactionRef", transactionRef);
        context.setVariable("paidAt", LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy HH:mm")));

        sendTemplateEmail(toEmail, "Payment Receipt - " + transactionRef,
                "email/payment-receipt", context);
    }

    @Async
    public void sendPostVisitSummary(String toEmail, String patientName, String doctorName,
            String invoiceNumber, String paymentReference, String invoiceHtml,
            String prescriptionHtml, String adviceSummary) {
        Context context = new Context();
        context.setVariable("patientName", patientName);
        context.setVariable("doctorName", doctorName);
        context.setVariable("invoiceNumber", invoiceNumber);
        context.setVariable("paymentReference", paymentReference);
        context.setVariable("invoiceHtml", invoiceHtml);
        context.setVariable("prescriptionHtml", prescriptionHtml);
        context.setVariable("adviceSummary", adviceSummary);

        sendTemplateEmail(toEmail, "Post-Visit Summary - " + invoiceNumber,
                "email/post-visit-summary", context);
    }

    @Async
    public void sendLabResultAlert(String toEmail, String patientName, String testName,
            String result, boolean isAbnormal) {
        Context context = new Context();
        context.setVariable("patientName", patientName);
        context.setVariable("testName", testName);
        context.setVariable("result", result);
        context.setVariable("isAbnormal", isAbnormal);

        sendTemplateEmail(toEmail, "Lab Result Available: " + testName,
                "email/lab-result-alert", context);
    }

    @Async
    public void sendCheckInReminder(String toEmail, String patientName, String doctorName,
            LocalDate appointmentDate, String timeSlot, String bookingCode) {
        Context context = new Context();
        context.setVariable("patientName", patientName);
        context.setVariable("doctorName", doctorName);
        context.setVariable("appointmentDate", appointmentDate.format(DateTimeFormatter.ofPattern("MMMM d, yyyy")));
        context.setVariable("timeSlot", timeSlot);
        context.setVariable("bookingCode", bookingCode);

        sendTemplateEmail(toEmail, "Appointment Reminder - Tomorrow",
                "email/check-in-reminder", context);
    }

    @Async
    public void sendPrescriptionEmail(String toEmail, String patientName, String doctorName,
            String diagnosis, String prescriptionHtml) {
        Context context = new Context();
        context.setVariable("patientName", patientName);
        context.setVariable("doctorName", doctorName);
        context.setVariable("diagnosis", diagnosis);
        context.setVariable("prescriptionHtml", prescriptionHtml);

        sendTemplateEmail(toEmail, "Your Prescription from " + doctorName + " - Hospital Management System",
                "email/prescription-delivery", context);
    }

    private void sendTemplateEmail(String toEmail, String subject, String templateName, Context context) {
        if (!isMailConfigured()) {
            String htmlContent = templateEngine.process(templateName, context);
            log.info("DEV MODE email skipped");
            log.info("To: {}", toEmail);
            log.info("Subject: {}", subject);
            log.info("Template: {}", templateName);
            log.info("Content length: {} chars", htmlContent.length());
            return;
        }

        sendWithRetry(toEmail, subject, templateName, context, 3);
    }

    private void sendWithRetry(String toEmail, String subject, String templateName, Context context, int maxRetries) {
        int attempt = 0;
        while (attempt < maxRetries) {
            try {
                String htmlContent = templateEngine.process(templateName, context);

                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setFrom(fromEmail);
                helper.setTo(toEmail);
                helper.setSubject(subject);
                helper.setText(htmlContent, true);

                mailSender.send(message);
                log.info("Email sent to {} with subject {}", toEmail, subject);
                return;
            } catch (MessagingException e) {
                attempt++;
                if (attempt >= maxRetries) {
                    log.error("Failed to send email to {} after {} attempts: {}", toEmail, maxRetries, e.getMessage());
                } else {
                    long backoff = (long) Math.pow(2, attempt) * 1000;
                    log.warn("Email attempt {} failed for {}, retrying in {}ms", attempt, toEmail, backoff);
                    try {
                        Thread.sleep(backoff);
                    } catch (InterruptedException interruptedException) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }
    }
}
