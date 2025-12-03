package org.example.model;

import java.time.LocalDateTime;

public class MutualFund {
    private String fundCode;
    private String fundName;
    private double nav;
    private double previousNav;
    private LocalDateTime lastUpdated;
    private String category;
    
    public MutualFund(String fundCode, String fundName, double initialNav, String category) {
        this.fundCode = fundCode;
        this.fundName = fundName;
        this.nav = initialNav;
        this.previousNav = initialNav;
        this.category = category;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public void updateNav(double newNav) {
        this.previousNav = this.nav;
        this.nav = newNav;
        this.lastUpdated = LocalDateTime.now();
    }
    
    public double getChangePercent() {
        if (previousNav == 0) return 0;
        return ((nav - previousNav) / previousNav) * 100;
    }
    
    public double getChangeAmount() {
        return nav - previousNav;
    }
    
    // Getters
    public String getFundCode() { return fundCode; }
    public String getFundName() { return fundName; }
    public double getNav() { return nav; }
    public double getPreviousNav() { return previousNav; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public String getCategory() { return category; }
    
    // Setters
    public void setFundCode(String fundCode) { this.fundCode = fundCode; }
    public void setFundName(String fundName) { this.fundName = fundName; }
    public void setNav(double nav) { this.nav = nav; }
    public void setPreviousNav(double previousNav) { this.previousNav = previousNav; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    public void setCategory(String category) { this.category = category; }
}
