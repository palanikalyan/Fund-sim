package org.example.model;

public class NavUpdate {
    private String schemeCode;
    private String fundCode; // For backwards compatibility
    private String fundName;
    private String fundHouse;
    private String isinGrowth;
    private String isinDividend;
    private double nav;
    private double previousNav;
    private double changeAmount;
    private double changePercent;
    private String timestamp;
    private String category;
    private String navDate;
    
    public NavUpdate(MutualFund fund) {
        this.schemeCode = fund.getSchemeCode();
        this.fundCode = fund.getFundCode(); // Backwards compatibility
        this.fundName = fund.getFundName();
        this.fundHouse = fund.getFundHouse();
        this.isinGrowth = fund.getIsinGrowth();
        this.isinDividend = fund.getIsinDividend();
        this.nav = fund.getNav();
        this.previousNav = fund.getPreviousNav();
        this.changeAmount = fund.getChangeAmount();
        this.changePercent = fund.getChangePercent();
        this.timestamp = fund.getLastUpdated().toString();
        this.category = fund.getCategory();
        this.navDate = fund.getNavDate();
    }
    
    // Getters and Setters
    public String getSchemeCode() { return schemeCode; }
    public void setSchemeCode(String schemeCode) { this.schemeCode = schemeCode; }
    
    public String getFundCode() { return fundCode; }
    public void setFundCode(String fundCode) { this.fundCode = fundCode; }
    
    public String getFundName() { return fundName; }
    public void setFundName(String fundName) { this.fundName = fundName; }
    
    public String getFundHouse() { return fundHouse; }
    public void setFundHouse(String fundHouse) { this.fundHouse = fundHouse; }
    
    public String getIsinGrowth() { return isinGrowth; }
    public void setIsinGrowth(String isinGrowth) { this.isinGrowth = isinGrowth; }
    
    public String getIsinDividend() { return isinDividend; }
    public void setIsinDividend(String isinDividend) { this.isinDividend = isinDividend; }
    
    public double getNav() { return nav; }
    public void setNav(double nav) { this.nav = nav; }
    
    public double getPreviousNav() { return previousNav; }
    public void setPreviousNav(double previousNav) { this.previousNav = previousNav; }
    
    public double getChangeAmount() { return changeAmount; }
    public void setChangeAmount(double changeAmount) { this.changeAmount = changeAmount; }
    
    public double getChangePercent() { return changePercent; }
    public void setChangePercent(double changePercent) { this.changePercent = changePercent; }
    
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getNavDate() { return navDate; }
    public void setNavDate(String navDate) { this.navDate = navDate; }
}
