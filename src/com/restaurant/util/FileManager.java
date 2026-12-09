package com.restaurant.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Handles beginner-friendly text file operations using FileWriter, BufferedWriter,
 * FileReader, and BufferedReader for receipts, reports, feedback exports, and logs.
 */
public class FileManager {
    private static final String RECEIPTS_DIR = "reports/receipts";
    private static final String REPORTS_DIR = "reports";
    private static final String LOGS_DIR = "logs";
    private static final String ACTIVITY_LOG_FILE = "logs/activity_log.txt";
    private static final String RESTAURANT_REPORT_FILE = "reports/restaurant_report.txt";
    private static final String FEEDBACK_REPORT_FILE = "reports/feedback_report.txt";

    public FileManager() {
        createFolderIfMissing(RECEIPTS_DIR);
        createFolderIfMissing(REPORTS_DIR);
        createFolderIfMissing(LOGS_DIR);
    }

    private void createFolderIfMissing(String path) {
        File folder = new File(path);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    public String saveReceipt(String orderId, String receiptContent) {
        String filePath = RECEIPTS_DIR + "/" + orderId + ".txt";
        if (writeTextFile(filePath, receiptContent)) {
            return filePath;
        }
        return null;
    }

    public boolean saveRestaurantReport(String reportContent) {
        return writeTextFile(RESTAURANT_REPORT_FILE, reportContent);
    }

    public boolean saveFeedbackReport(String feedbackContent) {
        return writeTextFile(FEEDBACK_REPORT_FILE, feedbackContent);
    }

    public void logActivity(String message) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String time = sdf.format(new Date());
        try (FileWriter fw = new FileWriter(ACTIVITY_LOG_FILE, true);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write("[" + time + "] " + message);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("[File Warning] Could not write to activity log.");
        }
    }

    public boolean writeTextFile(String filePath, String content) {
        try (FileWriter fw = new FileWriter(filePath);
             BufferedWriter bw = new BufferedWriter(fw)) {
            bw.write(content);
            return true;
        } catch (IOException e) {
            System.out.println("[File Error] Could not save file " + filePath + ": " + e.getMessage());
            return false;
        }
    }

    public void readAndPrintFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            System.out.println("[Notice] File not found: " + filePath);
            return;
        }

        System.out.println("\n--- Reading File: " + filePath + " ---");
        try (FileReader fr = new FileReader(file);
             BufferedReader br = new BufferedReader(fr)) {
            String line;
            while ((line = br.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.out.println("[File Error] Could not read file: " + e.getMessage());
        }
    }

    public String getReceiptPath(String orderId) { return RECEIPTS_DIR + "/" + orderId + ".txt"; }
    public String getRestaurantReportPath() { return RESTAURANT_REPORT_FILE; }
    public String getFeedbackReportPath() { return FEEDBACK_REPORT_FILE; }
    public String getActivityLogPath() { return ACTIVITY_LOG_FILE; }
}