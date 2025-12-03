package org.example.model;

public class NavUpdate {
    private String fundCode;
    private String fundName;
    private double nav;
    private double previousNav;
    private double changeAmount;
    private double changePercent;
    private String timestamp;
    private String category;
    
    public NavUpdate(MutualFund fund) {
        this.fundCode = fund.getFundCode();
        this.fundName = fund.getFundName();
        this.nav = fund.getNav();
        this.previousNav = fund.getPreviousNav();
        this.changeAmount = fund.getChangeAmount();
        this.changePercent = fund.getChangePercent();
        this.timestamp = fund.getLastUpdated().toString();
        this.category = fund.getCategory();
    }
    
    // Getters and Setters
    public String getFundCode() { return fundCode; }
    public void setFundCode(String fundCode) { this.fundCode = fundCode; }
    
    public String getFundName() { return fundName; }
    public void setFundName(String fundName) { this.fundName = fundName; }
    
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
}
