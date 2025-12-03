# Mutual Fund NAV Simulator

A real-time mutual fund NAV (Net Asset Value) simulator that broadcasts live updates using WebSockets.

## Features

- 📊 **Real-time NAV Updates**: Simulates 6 different mutual funds with live NAV changes
- 🔄 **WebSocket Broadcasting**: Pushes updates to all connected clients every 3 seconds
- 📈 **Multiple Fund Categories**: Equity, Debt, and Hybrid funds with realistic volatility
- 🎨 **Beautiful Web Dashboard**: Real-time visualization with color-coded changes
- 💹 **Realistic Simulation**: Different volatility levels based on fund type

## Project Structure

```
Fund_Sim/
├── src/main/java/org/example/
│   ├── Main.java                    # Application entry point
│   ├── model/
│   │   ├── MutualFund.java         # Fund data model
│   │   └── NavUpdate.java          # NAV update message model
│   ├── simulator/
│   │   └── NavSimulator.java       # NAV simulation engine
│   └── websocket/
│       └── FundWebSocketServer.java # WebSocket endpoint
├── src/main/resources/
│   └── client.html                  # Web dashboard client
└── pom.xml                          # Maven dependencies
```

## Technologies Used

- **Java 25**
- **WebSocket API (Jakarta WebSocket)**
- **Tyrus** - WebSocket implementation
- **Gson** - JSON serialization
- **HTML/CSS/JavaScript** - Web client

## Getting Started

### 1. Build the Project

```bash
mvn clean install
```

### 2. Run the Server

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

Or run `Main.java` directly from your IDE.

### 3. Open the Client

Open `src/main/resources/client.html` in your web browser. The client will automatically connect to the WebSocket server at `ws://localhost:8080/ws/funds`.

## Simulated Funds

The simulator includes 6 mutual funds:

1. **EQUITY001** - Large Cap Growth Fund (₹125.50)
2. **EQUITY002** - Mid Cap Value Fund (₹89.75)
3. **EQUITY003** - Small Cap Fund (₹156.80)
4. **DEBT001** - Government Securities Fund (₹52.30)
5. **DEBT002** - Corporate Bond Fund (₹38.95)
6. **HYBRID001** - Balanced Advantage Fund (₹45.60)

Each fund has different volatility based on its category:
- **Equity**: ±0.5% typical change
- **Debt**: ±0.1% typical change
- **Hybrid**: ±0.3% typical change

## WebSocket Endpoint

**URL**: `ws://localhost:8080/ws/funds`

### Message Format

The server broadcasts JSON messages with the following structure:

```json
{
  "fundCode": "EQUITY001",
  "fundName": "Large Cap Growth Fund",
  "nav": 125.50,
  "previousNav": 125.25,
  "changeAmount": 0.25,
  "changePercent": 0.20,
  "timestamp": "2025-12-03T10:30:45.123",
  "category": "Equity"
}
```

## Customization

### Change Update Interval

Edit `Main.java` and modify the interval parameter:

```java
simulator.start(3); // Update every 3 seconds
```

### Add More Funds

Edit `NavSimulator.java` in the `initializeFunds()` method:

```java
funds.add(new MutualFund("CODE", "Fund Name", initialNav, "Category"));
```

### Adjust Volatility

Modify the volatility values in `NavSimulator.java`:

```java
case "Equity":
    volatility = 0.5; // Adjust this value
    break;
```

## How to Stop

Press **Enter** in the console where the server is running to gracefully shut down the simulator and WebSocket server.

## License

This project is for educational and demonstration purposes.
