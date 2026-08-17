package com.restaurant.util;

import com.restaurant.model.Order;
import com.restaurant.model.Transaction;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CSVExporter {
    private static final Logger logger = Logger.getLogger(CSVExporter.class.getName());

    public static String exportTransactions(List<Transaction> list, String destDir) {
        String fileName = "transactions_export_" + System.currentTimeMillis() + ".csv";
        File dir = new File(destDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File csvFile = new File(dir, fileName);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try (FileWriter writer = new FileWriter(csvFile)) {
            // Write CSV Header
            writer.write("Transaction ID,User ID,Amount (Rs),Type,Description,Timestamp\n");

            // Write Data
            for (Transaction tx : list) {
                writer.write(String.format("%d,%d,%.2f,%s,\"%s\",%s\n",
                    tx.getTransactionId(),
                    tx.getUserId(),
                    tx.getAmount(),
                    tx.getType(),
                    tx.getDescription().replace("\"", "\"\""), // Escape quotes
                    sdf.format(tx.getTimestamp())
                ));
            }
            logger.info("Transactions successfully exported to CSV at: " + csvFile.getAbsolutePath());
            return csvFile.getAbsolutePath();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to export transactions to CSV", e);
        }
        return null;
    }

    public static String exportOrders(List<Order> list, String destDir) {
        String fileName = "sales_report_export_" + System.currentTimeMillis() + ".csv";
        File dir = new File(destDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File csvFile = new File(dir, fileName);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        try (FileWriter writer = new FileWriter(csvFile)) {
            // Write CSV Header
            writer.write("Order ID,Date/Time,Payment Method,Total Amount (Rs),Status,Token Number\n");

            // Write Data
            for (Order o : list) {
                writer.write(String.format("%d,%s,%s,%.2f,%s,%d\n",
                    o.getOrderId(),
                    sdf.format(o.getOrderDate()),
                    o.getPaymentMethod(),
                    o.getTotalAmount(),
                    o.getStatus(),
                    o.getTokenNumber()
                ));
            }
            logger.info("Sales report successfully exported to CSV at: " + csvFile.getAbsolutePath());
            return csvFile.getAbsolutePath();
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to export orders to CSV", e);
        }
        return null;
    }
}
