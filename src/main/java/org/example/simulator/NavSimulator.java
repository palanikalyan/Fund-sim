package org.example.simulator;

import org.example.model.MutualFund;
import org.example.model.NavUpdate;
import org.example.util.S3UploadManager;
import org.example.util.SqsManager;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class NavSimulator {
    private final List<MutualFund> funds;
    private final Random random;
    private final Gson gson;
    private final ScheduledExecutorService scheduler;
    private volatile boolean running;
    private final S3UploadManager s3Manager;
    private int uploadCounter;
    
    public NavSimulator() {
        this.funds = new ArrayList<>();
        this.random = new Random();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.running = false;
        this.s3Manager = new S3UploadManager();
        this.uploadCounter = 0;
        initializeFunds();
    }
    
    private void initializeFunds() {
        // Load funds from JSON data - Real NAV values from Indian mutual fund schemes
        
        // Banking and PSU Debt Funds
        funds.add(new MutualFund("119551", "INF209KA12Z1", "INF209KA13Z9", 
                "Aditya Birla Sun Life Banking & PSU Debt Fund - DIRECT - IDCW", 
                "Aditya Birla Sun Life Mutual Fund", "Banking and PSU Fund", 110.235, "04-Dec-2025"));
                
        funds.add(new MutualFund("119550", "INF209K01YN0", "-", 
                "Aditya Birla Sun Life Banking & PSU Debt Fund- Direct Plan-Growth", 
                "Aditya Birla Sun Life Mutual Fund", "Banking and PSU Fund", 391.2702, "04-Dec-2025"));
                
        funds.add(new MutualFund("120438", "INF846K01CR6", "-", 
                "Axis Banking & PSU Debt Fund - Direct Plan - Growth Option", 
                "Axis Mutual Fund", "Banking and PSU Fund", 2795.5984, "04-Dec-2025"));
                
        funds.add(new MutualFund("120256", "INF109K010A6", "-", 
                "ICICI Prudential Banking and PSU Debt Fund - Direct Plan - Growth", 
                "ICICI Prudential Mutual Fund", "Banking and PSU Fund", 35.1298, "04-Dec-2025"));
                
        funds.add(new MutualFund("125503", "INF200K01V08", "-", 
                "SBI BANKING & PSU FUND - Direct Plan - Growth", 
                "SBI Mutual Fund", "Banking and PSU Fund", 3406.5410, "04-Dec-2025"));
                
        funds.add(new MutualFund("128629", "INF179KA1IZ7", "-", 
                "HDFC Banking and PSU Debt Fund - Growth Option - Direct Plan", 
                "HDFC Mutual Fund", "Banking and PSU Fund", 24.6495, "04-Dec-2025"));
        
        // Corporate Bond Funds
        funds.add(new MutualFund("119533", "INF209K01S38", "-", 
                "Aditya Birla Sun Life Corporate Bond Fund - Growth - Direct Plan", 
                "Aditya Birla Sun Life Mutual Fund", "Corporate Bond Fund", 117.9854, "04-Dec-2025"));
                
        funds.add(new MutualFund("141588", "INF846K01ZM8", "-", 
                "Axis Corporate Bond Fund - Direct Plan Growth", 
                "Axis Mutual Fund", "Corporate Bond Fund", 18.6472, "04-Dec-2025"));
                
        funds.add(new MutualFund("118987", "INF179K01XD8", "-", 
                "HDFC Corporate Bond Fund - Growth Option - Direct Plan", 
                "HDFC Mutual Fund", "Corporate Bond Fund", 34.1564, "04-Dec-2025"));
                
        funds.add(new MutualFund("120692", "INF109K016B1", "-", 
                "ICICI Prudential Corporate Bond Fund - Direct Plan - Growth", 
                "ICICI Prudential Mutual Fund", "Corporate Bond Fund", 32.2158, "04-Dec-2025"));
        
        // Credit Risk Funds
        funds.add(new MutualFund("134387", "INF209KA1K88", "-", 
                "Aditya Birla Sun Life Credit Risk Fund - Direct Plan - Growth", 
                "Aditya Birla Sun Life Mutual Fund", "Credit Risk Fund", 25.5922, "04-Dec-2025"));
                
        funds.add(new MutualFund("130314", "INF846K01PJ5", "-", 
                "Axis Credit Risk Fund - Direct Plan - Growth", 
                "Axis Mutual Fund", "Credit Risk Fund", 24.9006, "04-Dec-2025"));
                
        funds.add(new MutualFund("128051", "INF179KA1FZ3", "-", 
                "HDFC Credit Risk Debt Fund - Growth Option - Direct Plan", 
                "HDFC Mutual Fund", "Credit Risk Fund", 26.8728, "04-Dec-2025"));
        
        // Dynamic Bond Funds
        funds.add(new MutualFund("119505", "INF209K01N82", "-", 
                "Aditya Birla Sun Life Dynamic Bond Fund - Growth - Direct Plan", 
                "Aditya Birla Sun Life Mutual Fund", "Dynamic Bond Fund", 50.7555, "04-Dec-2025"));
                
        funds.add(new MutualFund("120451", "INF846K01DI3", "-", 
                "Axis Dynamic Bond Fund - Direct Plan - Growth Option", 
                "Axis Mutual Fund", "Dynamic Bond Fund", 33.2148, "04-Dec-2025"));
                
        funds.add(new MutualFund("119075", "INF179K01WB4", "-", 
                "HDFC Dynamic Debt Fund - Growth Option - Direct Plan", 
                "HDFC Mutual Fund", "Dynamic Bond Fund", 99.4427, "04-Dec-2025"));
    }
    
    public void start(long updateIntervalSeconds) {
        if (running) {
            System.out.println("Simulator is already running");
            return;
        }
        
        running = true;
        System.out.println("Starting NAV Simulator with " + funds.size() + " funds");
            System.out.println("Update interval: 1 day");
            System.out.println("S3 Upload enabled - NAV data will be saved once per day");

            // Schedule NAV update and S3 upload once per day
            scheduler.scheduleAtFixedRate(() -> {
                try {
                    simulateNavChanges();
                    saveAndUploadNavData();
                } catch (Exception e) {
                    System.err.println("Error in daily NAV update/upload: " + e.getMessage());
                    e.printStackTrace();
                }
            }, 0, 1, TimeUnit.DAYS);
    }
    
    private void simulateNavChanges() {
        for (MutualFund fund : funds) {
              // Simulate NAV change once per day
              double changePercent = generateChangePercent(fund.getCategory());
              double currentNav = fund.getNav();
              double newNav = Math.round(currentNav * (1 + changePercent / 100) * 100.0) / 100.0;
              fund.updateNav(newNav);
        }
        System.out.println("---");
    }
    
    private double generateChangePercent(String category) {
        // Realistic volatility based on actual mutual fund categories
        double volatility;
        double trend = 0.0;
        
        switch (category) {
            case "Banking and PSU Fund":
                // Banking & PSU Debt funds: very low volatility (government backed)
                volatility = 0.05; // ±0.05% typical change
                trend = 0.01; // Very slight positive bias
                break;
            case "Corporate Bond Fund":
                // Corporate Bond funds: low volatility but slightly higher than PSU
                volatility = 0.08; // ±0.08% typical change
                trend = 0.015; // Slight positive bias
                break;
            case "Credit Risk Fund":
                // Credit Risk funds: higher volatility due to credit risk
                volatility = 0.15; // ±0.15% typical change
                trend = 0.02; // Small positive bias for risk premium
                break;
            case "Dynamic Bond Fund":
                // Dynamic Bond funds: medium volatility (duration management)
                volatility = 0.12; // ±0.12% typical change
                trend = 0.018; // Slight positive bias
                break;
            case "Equity":
                // Equity funds (if any): higher volatility
                volatility = 0.6; // ±0.6% typical change
                trend = 0.03; // Moderate positive bias
                break;
            default:
                // Default for unknown categories
                volatility = 0.1;
                trend = 0.01;
        }
        
        // Generate random change with normal distribution + trend
        // Gaussian distribution centered around the trend
        return (random.nextGaussian() * volatility) + trend;
    }
    
    /**
     * Save current NAV data and upload to S3
     */
    private void saveAndUploadNavData() {
        try {
            uploadCounter++;
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            String fileName = "nav-data-" + timestamp + ".json";
            String filePath = "target/" + fileName;
            
            // Create target directory if it doesn't exist
            Files.createDirectories(Paths.get("target"));
            
            // Output only time, fundId, navValue for each fund
            StringBuilder json = new StringBuilder();
            json.append("[");
            String time = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
            for (int i = 0; i < funds.size(); i++) {
                MutualFund fund = funds.get(i);
                if (i > 0) json.append(",");
                json.append("{");
                json.append("\"time\":\"").append(time).append("\",");
                json.append("\"fundId\":\"").append(fund.getSchemeCode()).append("\",");
                json.append("\"navValue\":").append(fund.getNav());
                json.append("}");
            }
            json.append("]");
            
            // Save to file
            try (FileWriter writer = new FileWriter(filePath)) {
                writer.write(json.toString());
            }

            System.out.println("[" + timestamp + "] Saved NAV data to: " + filePath);

            // Upload to S3
            boolean uploaded = s3Manager.uploadNAVData(filePath);
            if (uploaded) {
                System.out.println("[" + timestamp + "] Successfully uploaded #" + uploadCounter + " to S3 ✓");
                // Send SQS message
                String queueUrl = "https://sqs.us-east-2.amazonaws.com/706740899487/sqsfund";
                SqsManager sqsManager = new SqsManager(queueUrl);
                String sqsMessage = String.format("{\"fileName\":\"%s\",\"timestamp\":\"%s\"}", fileName, timestamp);
                boolean sent = sqsManager.sendMessage(sqsMessage);
                if (sent) {
                    System.out.println("SQS message sent: " + sqsMessage);
                } else {
                    System.err.println("Failed to send SQS message");
                }
                sqsManager.close();
                // Delete temp file
                java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(filePath));
                System.out.println("Temp file deleted: " + filePath);
            }
        } catch (Exception e) {
            System.err.println("Error in saveAndUploadNavData: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void stop() {
        running = false;
        s3Manager.close();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
            System.out.println("NAV Simulator stopped");
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    public List<MutualFund> getFunds() {
        return new ArrayList<>(funds);
    }
}
