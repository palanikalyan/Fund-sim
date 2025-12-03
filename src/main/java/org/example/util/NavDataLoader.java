package org.example.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class NavDataLoader {
    
    public static Map<String, Double> loadInitialNavValues() {
        Map<String, Double> navMap = new HashMap<>();
        
        try {
            // Load JSON file from resources
            InputStream is = NavDataLoader.class.getResourceAsStream("/nav-data.json");
            if (is == null) {
                System.err.println("Warning: nav-data.json not found. Using default values.");
                return navMap;
            }
            
            InputStreamReader reader = new InputStreamReader(is);
            Gson gson = new Gson();
            JsonObject root = gson.fromJson(reader, JsonObject.class);
            JsonArray funds = root.getAsJsonArray("funds");
            
            for (JsonElement fundElement : funds) {
                JsonObject fund = fundElement.getAsJsonObject();
                String fundCode = fund.get("fundCode").getAsString();
                double currentNav = fund.get("currentNav").getAsDouble();
                navMap.put(fundCode, currentNav);
            }
            
            System.out.println("Loaded " + navMap.size() + " NAV values from nav-data.json");
            
        } catch (Exception e) {
            System.err.println("Error loading NAV data: " + e.getMessage());
        }
        
        return navMap;
    }
    
    public static String getFundDetails() {
        StringBuilder details = new StringBuilder();
        details.append("\n=== Fund Portfolio ===\n");
        
        try {
            InputStream is = NavDataLoader.class.getResourceAsStream("/nav-data.json");
            if (is == null) return "No data available";
            
            InputStreamReader reader = new InputStreamReader(is);
            Gson gson = new Gson();
            JsonObject root = gson.fromJson(reader, JsonObject.class);
            JsonArray funds = root.getAsJsonArray("funds");
            
            for (JsonElement fundElement : funds) {
                JsonObject fund = fundElement.getAsJsonObject();
                details.append(String.format("%-12s | %-40s | %-8s | NAV: ₹%.2f | AUM: %s%n",
                    fund.get("fundCode").getAsString(),
                    fund.get("fundName").getAsString(),
                    fund.get("category").getAsString(),
                    fund.get("currentNav").getAsDouble(),
                    fund.get("aum").getAsString()
                ));
            }
            
            JsonObject market = root.getAsJsonObject("marketConditions");
            details.append("\n=== Market Conditions ===\n");
            details.append(String.format("Nifty 50: %.2f | Sensex: %.2f | VIX: %.1f | Trend: %s%n",
                market.get("nifty50").getAsDouble(),
                market.get("sensex").getAsDouble(),
                market.get("volatilityIndex").getAsDouble(),
                market.get("trend").getAsString()
            ));
            
        } catch (Exception e) {
            details.append("Error loading details: ").append(e.getMessage());
        }
        
        return details.toString();
    }
}
