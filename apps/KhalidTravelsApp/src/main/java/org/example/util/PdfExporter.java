package org.example.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import org.example.model.LedgerEntry;
import org.example.model.Party;

import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.List;

public class PdfExporter {

    public static void exportLedger(Party party, List<LedgerEntry> entries, String filePath) throws Exception {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        // Fonts
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Font headerFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);

        // Title
        Paragraph title = new Paragraph("Khalid Travels", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph subtitle = new Paragraph("Party Ledger: " + party.getName(), headerFont);
        subtitle.setAlignment(Element.ALIGN_CENTER);
        subtitle.setSpacingAfter(5);
        document.add(subtitle);

        Paragraph date = new Paragraph("Generated: " + LocalDate.now(), normalFont);
        date.setAlignment(Element.ALIGN_CENTER);
        date.setSpacingAfter(15);
        document.add(date);

        // Table
        PdfPTable table = new PdfPTable(5);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{15, 40, 15, 15, 15});

        // Headers
        String[] headers = {"Date", "Description", "Debit", "Credit", "Balance"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setPadding(5);
            table.addCell(cell);
        }

        // Rows
        for (LedgerEntry entry : entries) {
            table.addCell(new PdfPCell(new Phrase(entry.getDate().toString(), normalFont)));
            table.addCell(new PdfPCell(new Phrase(entry.getDescription(), normalFont)));

            String debit = entry.getDebit().compareTo(java.math.BigDecimal.ZERO) == 0
                    ? "" : entry.getDebit().toString();
            String credit = entry.getCredit().compareTo(java.math.BigDecimal.ZERO) == 0
                    ? "" : entry.getCredit().toString();

            PdfPCell debitCell = new PdfPCell(new Phrase(debit, normalFont));
            debitCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(debitCell);

            PdfPCell creditCell = new PdfPCell(new Phrase(credit, normalFont));
            creditCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(creditCell);

            PdfPCell balanceCell = new PdfPCell(new Phrase(entry.getBalance().toString(), normalFont));
            balanceCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(balanceCell);
        }

        // Final balance row
        if (!entries.isEmpty()) {
            PdfPCell finalLabel = new PdfPCell(new Phrase("Current Balance", boldFont));
            finalLabel.setColspan(4);
            finalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            finalLabel.setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.addCell(finalLabel);

            LedgerEntry last = entries.get(entries.size() - 1);
            PdfPCell finalBalance = new PdfPCell(
                    new Phrase(last.getBalance().toString(), boldFont));
            finalBalance.setHorizontalAlignment(Element.ALIGN_RIGHT);
            finalBalance.setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.addCell(finalBalance);
        }

        document.add(table);
        document.close();
    }
}