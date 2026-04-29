package com.UrbanPrimedev.UrbanPrimeHotel.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendBookingConfirmationWithInvoice(
            String toEmail,
            String guestName,
            String roomType,
            String checkIn,
            String checkOut,
            String confirmationCode,
            byte[] pdfInvoice) {

        try {

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setTo(toEmail);
            helper.setSubject("Hotel Booking Confirmation");

            helper.setText(
                    "Hello " + guestName + ",\n\n" +
                    "Your booking has been confirmed.\n\n" +
                    "Room Type: " + roomType + "\n" +
                    "Check-in: " + checkIn + "\n" +
                    "Check-out: " + checkOut + "\n\n" +
                    "Confirmation Code: " + confirmationCode + "\n\n" +
                    "Please find the attached invoice.\n\n" +
                    "Thank you for choosing Phegon Hotel."
            );

            helper.addAttachment(
                    "BookingInvoice.pdf",
                    new ByteArrayResource(pdfInvoice)
            );

            mailSender.send(message);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}