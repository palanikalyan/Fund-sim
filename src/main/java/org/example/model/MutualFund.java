package org.example.model;

import java.time.LocalDateTime;

public class MutualFund {
    private String schemeCode;
    private String isinGrowth;
    private String isinDividend;
    private String fundName;
    private String fundHouse;
    private String category;
    private double nav;
    private double previousNav;
    private LocalDateTime lastUpdated;
    private String navDate;
    
    public MutualFund(String schemeCode, String isinGrowth, String isinDividend, 
                     String fundName, String fundHouse, String category, 
                     double initialNav, String navDate) {
        this.schemeCode = schemeCode;
        this.isinGrowth = isinGrowth;
        this.isinDividend = isinDividend;
        this.fundName = fundName;
        this.fundHouse = fundHouse;
        this.category = category;
        this.nav = initialNav;
        this.previousNav = initialNav;
        this.navDate = navDate;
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
    public String getSchemeCode() { return schemeCode; }
    public String getIsinGrowth() { return isinGrowth; }
    public String getIsinDividend() { return isinDividend; }
    public String getFundName() { return fundName; }
    public String getFundHouse() { return fundHouse; }
    public String getCategory() { return category; }
    public double getNav() { return nav; }
    public double getPreviousNav() { return previousNav; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public String getNavDate() { return navDate; }
    
    // For backwards compatibility
    public String getFundCode() { return schemeCode; }
    
    // Setters
    public void setSchemeCode(String schemeCode) { this.schemeCode = schemeCode; }
    public void setIsinGrowth(String isinGrowth) { this.isinGrowth = isinGrowth; }
    public void setIsinDividend(String isinDividend) { this.isinDividend = isinDividend; }
    public void setFundName(String fundName) { this.fundName = fundName; }
    public void setFundHouse(String fundHouse) { this.fundHouse = fundHouse; }
    public void setCategory(String category) { this.category = category; }
    public void setNav(double nav) { this.nav = nav; }
    public void setPreviousNav(double previousNav) { this.previousNav = previousNav; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    public void setNavDate(String navDate) { this.navDate = navDate; }
}
