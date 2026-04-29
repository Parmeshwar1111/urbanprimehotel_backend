package com.UrbanPrimedev.UrbanPrimeHotel.service;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfInvoiceService {

    public byte[] generateInvoice(String guestName,
                                  String roomType,
                                  String checkIn,
                                  String checkOut,
                                  String confirmationCode,
                                  String paymentId) {

        try {

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            document.add(new Paragraph("PHEGON HOTEL BOOKING INVOICE"));
            document.add(new Paragraph("------------------------------------"));
            document.add(new Paragraph("Guest Name: " + guestName));
            document.add(new Paragraph("Room Type: " + roomType));
            document.add(new Paragraph("Check-in Date: " + checkIn));
            document.add(new Paragraph("Check-out Date: " + checkOut));
            document.add(new Paragraph("Confirmation Code: " + confirmationCode));
            document.add(new Paragraph("Payment ID: " + paymentId));
            document.add(new Paragraph("------------------------------------"));
            document.add(new Paragraph("Thank you for choosing Phegon Hotel!"));

            document.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating invoice PDF");
        }
    }
}