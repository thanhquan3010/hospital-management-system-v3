package com.hospital.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock private JavaMailSender mailSender;
    @Mock private TemplateEngine templateEngine;

    @InjectMocks private EmailService emailService;

    @Test
    void sendAppointmentConfirmation_DevMode_LogsInsteadOfSending() {
        // Default: mailHost is null (dev mode)
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@hospital.com");
        ReflectionTestUtils.setField(emailService, "mailHost", "");

        when(templateEngine.process(eq("email/appointment-confirmation"), any(Context.class)))
                .thenReturn("<html>Test</html>");

        emailService.sendAppointmentConfirmation(
                "patient@test.com", "John", "Dr. Smith",
                "Cardiology", LocalDate.now(), "09:00-09:30", "APT-001");

        // In dev mode, JavaMailSender.send() should never be called
        verify(mailSender, never()).send(any(jakarta.mail.internet.MimeMessage.class));
        verify(templateEngine).process(eq("email/appointment-confirmation"), any(Context.class));
    }

    @Test
    void sendPaymentReceipt_DevMode_ProcessesTemplate() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@hospital.com");
        ReflectionTestUtils.setField(emailService, "mailHost", "");

        when(templateEngine.process(eq("email/payment-receipt"), any(Context.class)))
                .thenReturn("<html>Receipt</html>");

        emailService.sendPaymentReceipt(
                "patient@test.com", "John", "INV-001",
                new BigDecimal("150.00"), "GATEWAY", "TXN-001");

        verify(templateEngine).process(eq("email/payment-receipt"), any(Context.class));
    }

    @Test
    void sendPostVisitSummary_DevMode_ProcessesTemplate() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@hospital.com");
        ReflectionTestUtils.setField(emailService, "mailHost", "");

        when(templateEngine.process(eq("email/post-visit-summary"), any(Context.class)))
                .thenReturn("<html>Summary</html>");

        emailService.sendPostVisitSummary(
                "patient@test.com", "John", "Dr. Smith", "INV-002", "TXN-002",
                "<table></table>", "<table></table>", "Rest and take medication as prescribed.");

        verify(templateEngine).process(eq("email/post-visit-summary"), any(Context.class));
    }

    @Test
    void sendLabResultAlert_DevMode_ProcessesTemplate() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@hospital.com");
        ReflectionTestUtils.setField(emailService, "mailHost", "");

        when(templateEngine.process(eq("email/lab-result-alert"), any(Context.class)))
                .thenReturn("<html>Alert</html>");

        emailService.sendLabResultAlert(
                "patient@test.com", "John", "Blood Sugar", "High", true);

        verify(templateEngine).process(eq("email/lab-result-alert"), any(Context.class));
    }
}
