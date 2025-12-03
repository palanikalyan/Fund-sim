package org.example.simulator;

import org.example.model.MutualFund;
import org.example.model.NavUpdate;
import org.example.websocket.FundWebSocketServer;
import com.google.gson.Gson;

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
    
    public NavSimulator() {
        this.funds = new ArrayList<>();
        this.random = new Random();
        this.gson = new Gson();
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.running = false;
        initializeFunds();
    }
    
    private void initializeFunds() {
        // Real-world inspired NAV values (as of common mutual funds in India)
        
        // Large Cap Equity Funds (typically 40-80 range)
        funds.add(new MutualFund("ICICI001", "ICICI Prudential Bluechip Fund", 68.45, "Equity"));
        funds.add(new MutualFund("HDFC001", "HDFC Top 100 Fund", 823.67, "Equity"));
        funds.add(new MutualFund("SBI001", "SBI Bluechip Fund", 71.32, "Equity"));
        
        // Mid Cap Equity Funds (typically 50-150 range)
        funds.add(new MutualFund("AXIS001", "Axis Midcap Fund", 94.18, "Equity"));
        funds.add(new MutualFund("KOTAK001", "Kotak Emerging Equity Fund", 67.89, "Equity"));
        
        // Small Cap Equity Funds (typically 60-200 range)
        funds.add(new MutualFund("NIPPON001", "Nippon India Small Cap Fund", 128.54, "Equity"));
        funds.add(new MutualFund("DSP001", "DSP Small Cap Fund", 156.23, "Equity"));
        
        // Debt Funds (typically 20-50 range, lower volatility)
        funds.add(new MutualFund("ICICI002", "ICICI Prudential Gilt Fund", 42.87, "Debt"));
        funds.add(new MutualFund("HDFC002", "HDFC Corporate Bond Fund", 24.56, "Debt"));
        funds.add(new MutualFund("SBI002", "SBI Magnum Gilt Fund", 51.34, "Debt"));
        
        // Hybrid/Balanced Funds (typically 30-100 range)
        funds.add(new MutualFund("HYBRID001", "HDFC Balanced Advantage Fund", 287.45, "Hybrid"));
        funds.add(new MutualFund("HYBRID002", "ICICI Prudential Equity & Debt Fund", 198.76, "Hybrid"));
        
        // Index Funds (typically follow Nifty/Sensex levels divided by 100)
        funds.add(new MutualFund("INDEX001", "UTI Nifty Index Fund", 156.89, "Equity"));
        funds.add(new MutualFund("INDEX002", "HDFC Index Fund Sensex Plan", 678.34, "Equity"));
        
        // ELSS Tax Saving Funds (typically 40-150 range)
        funds.add(new MutualFund("ELSS001", "Axis Long Term Equity Fund", 88.92, "Equity"));
        funds.add(new MutualFund("ELSS002", "Mirae Asset Tax Saver Fund", 45.67, "Equity"));
    }
    
    public void start(long updateIntervalSeconds) {
        if (running) {
            System.out.println("Simulator is already running");
            return;
        }
        
        running = true;
        System.out.println("Starting NAV Simulator with " + funds.size() + " funds");
        System.out.println("Update interval: " + updateIntervalSeconds + " seconds");
        
        scheduler.scheduleAtFixedRate(() -> {
            try {
                simulateNavChanges();
            } catch (Exception e) {
                System.err.println("Error in NAV simulation: " + e.getMessage());
                e.printStackTrace();
            }
        }, 0, updateIntervalSeconds, TimeUnit.SECONDS);
    }
    
    private void simulateNavChanges() {
        for (MutualFund fund : funds) {
            // Generate realistic NAV changes based on fund category
            double changePercent = generateChangePercent(fund.getCategory());
            double currentNav = fund.getNav();
            double newNav = currentNav * (1 + changePercent / 100);
            
            // Round to 2 decimal places
            newNav = Math.round(newNav * 100.0) / 100.0;
            
            fund.updateNav(newNav);
            
            // Create update message
            NavUpdate update = new NavUpdate(fund);
            String json = gson.toJson(update);
            
            // Broadcast to all connected WebSocket clients
            FundWebSocketServer.broadcast(json);
            
            System.out.printf("[%s] %s: NAV %.2f (%.2f%%)%n", 
                fund.getFundCode(), 
                fund.getFundName(), 
                fund.getNav(), 
                fund.getChangePercent());
        }
        System.out.println("---");
    }
    
    private double generateChangePercent(String category) {
        // Realistic volatility based on actual market behavior
        double volatility;
        double trend = 0.0;
        
        switch (category) {
            case "Equity":
                // Equity funds: -2% to +3% daily (realistic market movement)
                volatility = 0.8; // Standard deviation
                trend = 0.05; // Slight positive bias (markets generally trend up)
                break;
            case "Debt":
                // Debt funds: -0.2% to +0.3% daily (very low volatility)
                volatility = 0.08;
                trend = 0.01; // Very slight positive bias
                break;
            case "Hybrid":
                // Hybrid funds: -1% to +1.5% daily (medium volatility)
                volatility = 0.4;
                trend = 0.03; // Moderate positive bias
                break;
            default:
                volatility = 0.2;
                trend = 0.0;
        }
        
        // Generate random change with normal distribution + trend
        // Gaussian distribution centered around the trend
        return (random.nextGaussian() * volatility) + trend;
    }
    
    public void stop() {
        running = false;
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
