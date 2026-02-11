package com.krish.arms.service;

import com.krish.arms.entity.Booking;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

// EmailService.java
// This service handles sending boarding pass emails to users after successful bookings.
// It generates HTML emails with flight and passenger details and uses JavaMailSender for delivery.

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendBoardingPass(Booking booking) throws MessagingException {
        logger.info("Preparing to send boarding pass email to: {}", booking.getPassengerEmail());
        
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(booking.getPassengerEmail());
            helper.setFrom(fromEmail);
            helper.setSubject("Your Boarding Pass - Flight " + booking.getFlightNumber());
            helper.setText(generateBoardingPassHtml(booking), true);

            logger.info("Attempting to send email for flight: {}", booking.getFlightNumber());
            mailSender.send(message);
            logger.info("Email sent successfully to: {}", booking.getPassengerEmail());
        } catch (MailException e) {
            logger.error("MailException occurred while sending email: {}", e.getMessage(), e);
            throw new MessagingException("Failed to send email due to mail server error: " + e.getMessage());
        } catch (MessagingException e) {
            logger.error("MessagingException occurred while sending email: {}", e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            logger.error("Unexpected error occurred while sending email: {}", e.getMessage(), e);
            throw new MessagingException("Failed to send boarding pass email: " + e.getMessage());
        }
    }

    public void sendAllBoardingPasses(String toEmail, java.util.List<Booking> bookings) throws jakarta.mail.MessagingException {
        StringBuilder html = new StringBuilder();
        html.append("<html><body>");
        for (Booking booking : bookings) {
            html.append(generateBoardingPassHtml(booking));
            html.append("<hr style='margin:40px 0;'>");
        }
        html.append("</body></html>");
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setTo(toEmail);
        helper.setFrom(fromEmail);
        helper.setSubject("Your Boarding Passes - KUB Airlines");
        helper.setText(html.toString(), true);
        mailSender.send(message);
    }

    private String generateBarcodeUrl(Booking booking) {
        // Create a unique booking identifier
        String barcodeData = booking.getFlightNumber() + "-" + booking.getPassengerName();
        try {
            String encodedData = java.net.URLEncoder.encode(barcodeData, "UTF-8");
            return "https://barcodeapi.org/api/128/" + encodedData;
        } catch (Exception e) {
            logger.error("Error generating barcode URL: {}", e.getMessage());
            return "";
        }
    }

    private String generateBoardingPassHtml(Booking booking) {
        String barcodeUrl = generateBarcodeUrl(booking);
        
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body {
                        font-family: 'Segoe UI', Arial, sans-serif;
                        line-height: 1.6;
                        color: #333;
                        margin: 0;
                        padding: 20px;
                        background: #f5f5f5;
                    }
                    .boarding-pass {
                        max-width: 600px;
                        margin: 0 auto;
                        background: white;
                        border-radius: 16px;
                        box-shadow: 0 4px 12px rgba(0,0,0,0.1);
                        overflow: hidden;
                    }
                    .header {
                        background: #f8f9fa;
                        padding: 20px;
                        border-bottom: 1px solid #eee;
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                    }
                    .airline-logo {
                        display: flex;
                        align-items: center;
                        gap: 12px;
                    }
                    .airline-logo i {
                        color: #4CAF50;
                        font-size: 24px;
                    }
                    .airline-name {
                        font-size: 20px;
                        font-weight: 600;
                        color: #333;
                    }
                    .boarding-title {
                        color: #666;
                        font-size: 14px;
                        text-align: right;
                    }
                    .content {
                        padding: 24px;
                    }
                    .info-grid {
                        display: grid;
                        grid-template-columns: repeat(2, 1fr);
                        gap: 24px;
                        margin-bottom: 24px;
                    }
                    .info-item {
                        margin-bottom: 16px;
                    }
                    .info-label {
                        font-size: 12px;
                        color: #666;
                        margin-bottom: 4px;
                        text-transform: uppercase;
                        letter-spacing: 0.5px;
                    }
                    .info-value {
                        font-size: 16px;
                        color: #333;
                        font-weight: 500;
                    }
                    .flight-info {
                        display: flex;
                        justify-content: space-between;
                        align-items: center;
                        margin-bottom: 24px;
                    }
                    .barcode {
                        text-align: center;
                        padding: 24px;
                        background: #f8f9fa;
                        border-top: 1px solid #eee;
                    }
                    .barcode img {
                        max-width: 300px;
                        height: 80px;
                    }
                    .barcode-text {
                        font-size: 12px;
                        color: #666;
                        margin-top: 8px;
                    }
                    .baggage-info {
                        display: flex;
                        align-items: center;
                        gap: 8px;
                        font-size: 14px;
                        color: #666;
                        margin-top: 16px;
                        padding: 12px;
                        background: #f8f9fa;
                        border-radius: 8px;
                    }
                </style>
                <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
            </head>
            <body>
                <div class="boarding-pass">
                    <div class="header">
                        <div class="airline-logo">
                            <i class="fas fa-plane"></i>
                            <span class="airline-name">KUB Airlines</span>
                        </div>
                        <div class="boarding-title">Boarding Pass</div>
                    </div>
                    
                    <div class="content">
                        <div class="info-grid">
                            <div class="info-item">
                                <div class="info-label">Passenger Name</div>
                                <div class="info-value">%s</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">Seat</div>
                                <div class="info-value">%s</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">From</div>
                                <div class="info-value">%s</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">To</div>
                                <div class="info-value">%s</div>
                            </div>
                        </div>
                        
                        <div class="info-grid">
                            <div class="info-item">
                                <div class="info-label">Flight</div>
                                <div class="info-value">%s</div>
                            </div>
                            <div class="info-item">
                                <div class="info-label">Date</div>
                                <div class="info-value">%s</div>
                            </div>
                        </div>
                        
                        <div class="baggage-info">
                            <i class="fas fa-suitcase"></i>
                            <span>Baggage Limit: 28kg</span>
                        </div>
                    </div>
                    
                    <div class="barcode">
                        <img src="%s" alt="Boarding Pass Barcode">
                        <div class="barcode-text">%s</div>
                    </div>
                </div>
            </body>
            </html>
            """,
            booking.getPassengerName(),
            booking.getSeatNumber(),
            booking.getFromLocation(),
            booking.getToLocation(),
            booking.getFlightNumber(),
            booking.getTravelDate(),
            barcodeUrl,
            booking.getFlightNumber() + "-" + booking.getPassengerName()
        );
    }
} 