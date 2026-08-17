package com.restaurant.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.restaurant.model.Order;
import com.restaurant.model.OrderItem;
import com.restaurant.model.User;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.List;

public class PDFReceiptGenerator {

    public static String generateReceipt(Order order, User user, List<OrderItem> items, String destDir) {
        String fileName = "receipt_order_" + order.getOrderId() + ".pdf";
        File dir = new File(destDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File pdfFile = new File(dir, fileName);
        String absolutePath = pdfFile.getAbsolutePath();

        Document document = new Document(PageSize.A6, 20, 20, 20, 20); // Compact receipt size

        try {
            PdfWriter.getInstance(document, new FileOutputStream(pdfFile));
            document.open();

            // Font Setup
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, BaseColor.DARK_GRAY);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.WHITE);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.BLACK);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.BLACK);
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, BaseColor.GRAY);

            // Restaurant Title
            Paragraph title = new Paragraph("CAMPUS CANTEEN", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Delicious Food, Instant Booking", FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY));
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(10);
            document.add(subtitle);

            // Divider Line
            document.add(new Paragraph("--------------------------------------------------", bodyFont));

            // Order Details
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy hh:mm a");
            String dateStr = sdf.format(order.getOrderDate());

            document.add(new Paragraph("Order ID: " + order.getOrderId(), boldFont));
            document.add(new Paragraph("Customer: " + user.getUsername() + " (" + user.getRole() + ")", bodyFont));
            document.add(new Paragraph("Date: " + dateStr, bodyFont));
            document.add(new Paragraph("Token Number: " + order.getTokenNumber(), boldFont));
            document.add(new Paragraph("Payment Method: " + order.getPaymentMethod(), bodyFont));
            document.add(new Paragraph("Status: " + order.getStatus(), bodyFont));
            document.add(Chunk.NEWLINE);

            // Table of items
            PdfPTable table = new PdfPTable(3); // Item, Qty, Price
            table.setWidthPercentage(100);
            table.setWidths(new float[]{60, 15, 25});

            // Headers
            PdfPCell cell1 = new PdfPCell(new Phrase("Item Name", headerFont));
            cell1.setBackgroundColor(BaseColor.DARK_GRAY);
            cell1.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell1);

            PdfPCell cell2 = new PdfPCell(new Phrase("Qty", headerFont));
            cell2.setBackgroundColor(BaseColor.DARK_GRAY);
            cell2.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell2);

            PdfPCell cell3 = new PdfPCell(new Phrase("Price (Rs)", headerFont));
            cell3.setBackgroundColor(BaseColor.DARK_GRAY);
            cell3.setHorizontalAlignment(Element.ALIGN_RIGHT);
            table.addCell(cell3);

            // Add items
            for (OrderItem item : items) {
                PdfPCell itemCell = new PdfPCell(new Phrase(item.getFoodName(), bodyFont));
                itemCell.setHorizontalAlignment(Element.ALIGN_LEFT);
                table.addCell(itemCell);

                PdfPCell qtyCell = new PdfPCell(new Phrase(String.valueOf(item.getQuantity()), bodyFont));
                qtyCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(qtyCell);

                PdfPCell priceCell = new PdfPCell(new Phrase(String.format("%.2f", item.getPrice() * item.getQuantity()), bodyFont));
                priceCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
                table.addCell(priceCell);
            }

            document.add(table);
            document.add(Chunk.NEWLINE);

            // Totals
            double subtotal = order.getTotalAmount() / 1.05; // Assuming 5% SGST/CGST inclusive
            double tax = order.getTotalAmount() - subtotal;

            PdfPTable totalsTable = new PdfPTable(2);
            totalsTable.setWidthPercentage(100);
            totalsTable.setWidths(new float[]{70, 30});

            addTotalRow(totalsTable, "Subtotal:", String.format("%.2f", subtotal), bodyFont);
            addTotalRow(totalsTable, "Tax (5% CGST/SGST Incl.):", String.format("%.2f", tax), bodyFont);
            addTotalRow(totalsTable, "Grand Total:", String.format("Rs. %.2f", order.getTotalAmount()), boldFont);

            document.add(totalsTable);

            document.add(new Paragraph("--------------------------------------------------", bodyFont));

            // Thank you message
            Paragraph footer = new Paragraph("Thank you for ordering with us!\nEnjoy your meal!", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(10);
            document.add(footer);

            System.out.println("Receipt PDF generated at: " + absolutePath);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }

        return absolutePath;
    }

    private static void addTotalRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, font));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(labelCell);

        PdfPCell valCell = new PdfPCell(new Phrase(value, font));
        valCell.setBorder(Rectangle.NO_BORDER);
        valCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(valCell);
    }
}
