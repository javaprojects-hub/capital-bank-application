package com.captialbank.transaction_service.service;

import com.captialbank.transaction_service.entity.Transaction;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import com.lowagie.text.Document;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GeneratePdfService {

    public byte[] generateStatementPdf(List<Transaction> transactions,
                                       String accountNumber,
                                       LocalDateTime fromDate,
                                       LocalDateTime toDate) {

        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

            Document document = new Document();
            PdfWriter.getInstance(document, byteArrayOutputStream);
            document.open();

            Font tittle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph paragraphTittle = new Paragraph("Transaction Statement", tittle);
            paragraphTittle.setAlignment(Paragraph.ALIGN_CENTER);
            document.add(paragraphTittle);

            document.add(new Paragraph(" "));

            document.add(
                    new Paragraph(
                            "Account Number: "  + accountNumber
                    ));
            document.add(
                    new Paragraph(
                            "From Date: " + fromDate
                    )
            );

            document.add(
                    new Paragraph(
                            "To Date: " + toDate
                    )
            );

            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);

            table.addCell("Reference Id");
            table.addCell("Type");
            table.addCell("Amount");
            table.addCell("Date");
            double totalAmount = 0;

            for (Transaction transaction : transactions) {

                table.addCell(transaction.getTransactionReferenceId());
                table.addCell(transaction.getTransactionType().name().toLowerCase());
                table.addCell(String.valueOf(transaction.getAmount()));
                table.addCell(transaction.getTransactionDate().toString());

                totalAmount += transaction.getAmount().doubleValue();
            }

            document.add(table);
            document.add(new Paragraph(" "));

            document.add(
                    new Paragraph(
                            "Total Transaction Amount : "
                                    + totalAmount
                    )
            );

            document.close();

            return byteArrayOutputStream.toByteArray();
        } catch(Exception e) {
            throw new RuntimeException("Error while generating PDF");
        }

    }
}
