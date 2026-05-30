package com.healthcare.utils;

import com.healthcare.models.Bill;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class ReceiptGenerator {
    /**
     * Generates a clean text receipt and writes it to a file.
     */
    public static File generateReceiptFile(Bill bill, String patientName, String doctorName, String dateStr, String diagnosis, String medications) throws IOException {
        String receiptContent = 
            "====================================================\n" +
            "            METROPOLITAN HEALTHCARE CENTER          \n" +
            "                 INVOICE & RECEIPT                  \n" +
            "====================================================\n" +
            "Invoice ID   : INV-" + String.format("%06d", bill.getId()) + "\n" +
            "Date         : " + dateStr + "\n" +
            "Patient Name : " + patientName + "\n" +
            "Doctor Name  : " + doctorName + "\n" +
            "----------------------------------------------------\n" +
            "VISIT DETAILS:\n" +
            "Diagnosis    : " + (diagnosis == null || diagnosis.isEmpty() ? "General Consultation" : diagnosis) + "\n" +
            "Prescribed   : " + (medications == null || medications.isEmpty() ? "None" : medications.replace("\n", ", ")) + "\n" +
            "----------------------------------------------------\n" +
            "CHARGES SUMMARY:\n" +
            "Consultation & Services : $" + String.format("%.2f", bill.getTotalAmount()) + "\n" +
            "Total Amount Due        : $" + String.format("%.2f", bill.getTotalAmount()) + "\n" +
            "Amount Paid             : $" + String.format("%.2f", bill.getPaidAmount()) + "\n" +
            "----------------------------------------------------\n" +
            "Status                  : " + bill.getStatus().toUpperCase() + "\n" +
            "====================================================\n" +
            "        Thank you for choosing Metropolitan!        \n" +
            "             For inquiries: (555) 019-9000          \n" +
            "====================================================\n";

        // Save receipt to a temporary text file inside the project directory
        File receiptsDir = new File("receipts");
        if (!receiptsDir.exists()) {
            receiptsDir.mkdirs();
        }
        
        File receiptFile = new File(receiptsDir, "Receipt_INV_" + bill.getId() + ".txt");
        try (FileWriter writer = new FileWriter(receiptFile)) {
            writer.write(receiptContent);
        }
        return receiptFile;
    }
}
