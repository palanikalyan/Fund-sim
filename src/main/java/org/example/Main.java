
package org.example;

import org.example.simulator.NavSimulator;
import org.example.util.NavDataLoader;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║     MUTUAL FUND NAV SIMULATOR - S3 + SQS                  ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

        // Display fund portfolio details
        System.out.println(NavDataLoader.getFundDetails());

        // Create and start NAV simulator
        NavSimulator simulator = new NavSimulator();
        simulator.start(86400L); // 1 day in seconds
        System.out.println("\n✓ Simulator is running. NAV updates and uploads once per day.");
        System.out.println("✓ Using realistic NAV values from nav-data.json");
        System.out.println("\n⌨  Press Enter to stop the simulator...\n");

        // Wait for user input to stop
        Scanner scanner = new Scanner(System.in);
        scanner.nextLine();

        // Cleanup
        System.out.println("\n⏹ Shutting down...");
        simulator.stop();
        System.out.println("✓ Simulator stopped. Goodbye!");
    }
}
