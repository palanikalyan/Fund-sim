package org.example;

import org.example.simulator.NavSimulator;
import org.example.websocket.FundWebSocketServer;
import org.example.util.NavDataLoader;
import org.glassfish.tyrus.server.Server;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     MUTUAL FUND NAV SIMULATOR - Real-time WebSocket       ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        
        // Display fund portfolio details
        System.out.println(NavDataLoader.getFundDetails());
        
        System.out.println("\nStarting WebSocket Server...");
        
        // Create WebSocket server
        Server server = new Server("localhost", 8080, "/ws", null, FundWebSocketServer.class);
        
        try {
            // Start WebSocket server
            server.start();
            System.out.println("✓ WebSocket Server started at ws://localhost:8080/ws/funds");
            
            // Create and start NAV simulator
            NavSimulator simulator = new NavSimulator();
            simulator.start(3); // Update NAV every 3 seconds
            
            System.out.println("\n✓ Simulator is running. NAV updates broadcast every 3 seconds.");
            System.out.println("✓ Using realistic NAV values from nav-data.json");
            System.out.println("\n📊 Open client.html in your browser to see live updates");
            System.out.println("   File: " + System.getProperty("user.dir") + "\\src\\main\\resources\\client.html");
            System.out.println("\n⌨  Press Enter to stop the server...\n");
            
            // Wait for user input to stop
            Scanner scanner = new Scanner(System.in);
            scanner.nextLine();
            
            // Cleanup
            System.out.println("\n⏹ Shutting down...");
            simulator.stop();
            server.stop();
            System.out.println("✓ Server stopped. Goodbye!");
            
        } catch (Exception e) {
            System.err.println("❌ Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
