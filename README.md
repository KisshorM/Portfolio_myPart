# Portfolio Manager - Stock Portfolio Management System

A comprehensive Spring Boot application for managing investment portfolios with real-time stock price tracking using Alpha Vantage API.

## 📋 Table of Contents
- [Overview](#overview)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [How It Works](#how-it-works)
- [API Endpoints](#api-endpoints)
- [Data Flow](#data-flow)
- [Configuration](#configuration)
- [Setup & Installation](#setup--installation)

---

## 🎯 Overview

Portfolio Manager is a RESTful API backend service that allows users to:
- Add, view, and delete portfolio assets (stocks, bonds, cash)
- Track real-time stock prices using Alpha Vantage API
- View portfolio dashboard with asset allocation
- Get detailed stock information and company data
- Calculate profit/loss and performance metrics
- Analyze portfolio sentiment

---

## 🏗️ Architecture

### Technology Stack
- **Backend Framework**: Spring Boot 4.0.2
- **Language**: Java 17
- **Database**: MySQL 8.0
- **ORM**: Hibernate/JPA
- **External API**: Alpha Vantage (Stock Market Data)
- **Documentation**: SpringDoc OpenAPI (Swagger)
- **Build Tool**: Maven

### Design Pattern
The application follows a **layered architecture** with clear separation of concerns:

```
Controller Layer  →  Service Layer  →  Repository Layer  →  Database
     ↓                    ↓
   DTOs              Business Logic
```

---

## 📁 Project Structure

### Root Directory
```
portfolio-manager/
├── src/main/java/com/portfolio/portfolio_manager/
│   ├── config/              # Application configuration
│   ├── controller/          # REST API endpoints
│   ├── service/             # Business logic
│   ├── repo/                # Database repositories
│   ├── entity/              # Database entities
│   ├── dto/                 # Data Transfer Objects
│   ├── exception/           # Custom exceptions
│   └── PortfolioManagerApplication.java  # Main application entry
├── src/main/resources/
│   └── application.properties  # App configuration
└── pom.xml                  # Maven dependencies
```

---

## 📦 Package Details

### 1. **config/** - Configuration Classes
**Purpose**: Contains Spring configuration beans and application setup

| File | Purpose |
|------|---------|
| `AppConfig.java` | Defines Spring beans for RestTemplate and ObjectMapper used for external API calls |

---

### 2. **controller/** - REST API Layer
**Purpose**: Handles HTTP requests and defines API endpoints

| File | Purpose |
|------|---------|
| `PortfolioController.java` | Exposes REST endpoints for portfolio operations:<br>- `GET /portfolio/` - View all portfolio entries<br>- `POST /portfolio/` - Add new asset<br>- `DELETE /portfolio/{id}` - Remove asset<br>- `GET /portfolio/dashboard` - Dashboard data<br>- `GET /portfolio/holdings` - Live holdings with P/L<br>- `GET /portfolio/stock/{ticker}` - Stock details lookup<br>- `GET /portfolio/performance` - Performance metrics<br>- `GET /portfolio/search?query=` - Search stocks |

---

### 3. **service/** - Business Logic Layer
**Purpose**: Contains core business logic and external API integration

| File | Purpose |
|------|---------|
| `PortfolioService.java` | **Core business logic**:<br>- Calculates live portfolio value<br>- Generates dashboard statistics<br>- Computes profit/loss for holdings<br>- Aggregates stock performance data<br>- Manages portfolio CRUD operations |
| `PriceService.java` | **Alpha Vantage API Integration**:<br>- Fetches real-time stock prices (GLOBAL_QUOTE endpoint)<br>- Retrieves detailed company data (OVERVIEW endpoint)<br>- Handles rate limiting (12s delays between calls)<br>- Parses JSON responses and extracts price data<br>- Returns graceful fallbacks on errors |

**Key Method**: `getCurrentPrice(String ticker)`
- Calls Alpha Vantage: `https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol={ticker}&apikey={key}`
- Extracts `"Global Quote" → "05. price"`
- Returns `double` price or `0.0` on failure

---

### 4. **repo/** - Data Access Layer
**Purpose**: Database interactions using Spring Data JPA

| File | Purpose |
|------|---------|
| `PortfolioRepository.java` | JPA repository extending `JpaRepository<Portfolio, Long>`<br>- Provides built-in CRUD operations<br>- Auto-generates SQL queries<br>- Methods: `findAll()`, `save()`, `deleteById()` |

---

### 5. **entity/** - Database Models
**Purpose**: JPA entities representing database tables

| File | Purpose |
|------|---------|
| `Portfolio.java` | **Database table**: `portfolio`<br>**Fields**:<br>- `id` (Long) - Primary key<br>- `assetType` (String) - STOCK/BOND/CASH<br>- `ticker` (String) - Stock symbol (e.g., AAPL)<br>- `quantity` (double) - Number of shares<br>- `buyPrice` (double) - Purchase price per share |

---

### 6. **dto/** - Data Transfer Objects
**Purpose**: Objects for data exchange between layers and API responses

| File | Purpose |
|------|---------|
| `DashboardResponse.java` | Dashboard summary: total value, asset breakdown (stocks/bonds/cash), percentages |
| `PortfolioHoldingResponse.java` | Individual holding details: symbol, shares, cost basis, current price, market value, profit/loss |
| `StockDetailsResponse.java` | Detailed stock info: ticker, name, price, market cap, P/E ratio, EPS, 52-week high/low, sector, industry, description |
| `PerformanceResponse.java` | Portfolio performance: total P/L, best performer, sentiment analysis |
| `SentimentAnalysis.java` | Stock sentiment: symbol, 24h change %, bullish/bearish/neutral indicator |
| `PriceResponse.java` | Simple price data: ticker and current price |
| `PriceApiResponse.java` | Raw API response wrapper |
| `PriceData.java` | Price data structure |

---

### 7. **exception/** - Custom Exceptions
**Purpose**: Custom exception handling

| File | Purpose |
|------|---------|
| `ExternalRateLimitException.java` | Thrown when Alpha Vantage returns HTTP 429 (rate limit exceeded)<br>Returns HTTP 429 to client with error message |

---

### 8. **Main Application**
| File | Purpose |
|------|---------|
| `PortfolioManagerApplication.java` | Spring Boot entry point with `@SpringBootApplication` annotation<br>Starts embedded Tomcat server on port 8080 |

---

## 🔄 How It Works - Complete Data Flow

### Example: Getting Portfolio Dashboard

#### **1. Client Request**
```http
GET http://localhost:8080/portfolio/dashboard
```

#### **2. Controller Layer** (`PortfolioController.java`)
```java
@GetMapping("/dashboard")
public DashboardResponse getDashboard() {
    return service.getDashboardData();  // Delegates to service layer
}
```

#### **3. Service Layer** (`PortfolioService.java`)
```java
public DashboardResponse getDashboardData() {
    // Step 1: Fetch all portfolio entries from database
    List<Portfolio> portfolios = repository.findAll();
    
    // Step 2: Extract unique stock tickers
    String[] tickers = portfolios.stream()
        .map(Portfolio::getTicker)
        .distinct()
        .toArray(String[]::new);
    
    // Step 3: Fetch live prices from Alpha Vantage
    Map<String, Double> priceCache = new HashMap<>();
    for (String ticker : tickers) {
        double price = priceService.getCurrentPrice(ticker);  // External API call
        priceCache.put(ticker, price);
    }
    
    // Step 4: Calculate portfolio values
    for (Portfolio p : portfolios) {
        Double currentPrice = priceCache.get(p.getTicker());
        double value = p.getQuantity() * currentPrice;
        // Aggregate totals by asset type...
    }
    
    // Step 5: Return dashboard DTO
    return new DashboardResponse(totalValue, stockValue, bondValue, ...);
}
```

#### **4. Price Service Layer** (`PriceService.java`)
```java
public double getCurrentPrice(String ticker) {
    // Build Alpha Vantage API URL
    String url = "https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=TSLA&apikey=YOUR_KEY";
    
    // Make HTTP GET request
    String response = restTemplate.getForObject(url, String.class);
    
    // Parse JSON response
    JsonNode rootNode = objectMapper.readTree(response);
    JsonNode globalQuote = rootNode.path("Global Quote");
    JsonNode priceNode = globalQuote.path("05. price");
    
    // Return price as double
    return priceNode.asDouble(0.0);
}
```

#### **5. Repository Layer** (`PortfolioRepository.java`)
```java
// Spring Data JPA auto-generates this query:
// SELECT * FROM portfolio;
List<Portfolio> portfolios = repository.findAll();
```

#### **6. Database** (MySQL)
```sql
-- Executes query on portfolio table
SELECT id, asset_type, ticker, quantity, buy_price FROM portfolio;
```

#### **7. Response to Client**
```json
{
  "totalValue": 8450.50,
  "stockValue": 7200.00,
  "bondValue": 1000.00,
  "cashValue": 250.50,
  "stockPercentage": 85.2,
  "bondPercentage": 11.8,
  "cashPercentage": 3.0
}
```

---

## 🌐 API Endpoints

### Portfolio Management
| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| GET | `/portfolio/` | Get all portfolio entries | `List<Portfolio>` |
| POST | `/portfolio/` | Add new asset | `Portfolio` |
| DELETE | `/portfolio/{id}` | Delete asset by ID | `String` message |

### Live Data & Analytics
| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| GET | `/portfolio/dashboard` | Portfolio summary | `DashboardResponse` |
| GET | `/portfolio/live-value` | Total portfolio value | `double` |
| GET | `/portfolio/holdings` | Holdings with live P/L | `List<PortfolioHoldingResponse>` |
| GET | `/portfolio/stock/{ticker}` | Stock details lookup | `StockDetailsResponse` |
| GET | `/portfolio/performance` | Performance metrics | `PerformanceResponse` |
| GET | `/portfolio/search?query={term}` | Search stocks | `List<String>` |

### API Documentation
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

---

## 📊 Data Flow Diagram

```
┌─────────────┐
│   Client    │ (Browser/Postman/Frontend App)
│  (HTTP)     │
└──────┬──────┘
       │ GET /portfolio/holdings
       ↓
┌─────────────────────┐
│  Controller Layer   │ ← PortfolioController.java
│  (REST Endpoints)   │   - Receives HTTP request
└──────┬──────────────┘   - Returns JSON response
       │
       ↓
┌─────────────────────┐
│   Service Layer     │ ← PortfolioService.java
│  (Business Logic)   │   - Fetches data from DB
└──────┬──────────────┘   - Calls PriceService
       │                  - Calculates P/L
       ↓                  - Builds response DTO
┌─────────────────────┐
│   Price Service     │ ← PriceService.java
│  (External API)     │   - Makes HTTP call to Alpha Vantage
└──────┬──────────────┘   - Parses JSON response
       │                  - Returns stock price
       ↓
┌─────────────────────┐
│  Alpha Vantage API  │ https://www.alphavantage.co
│  (External)         │ - Returns real-time stock data
└─────────────────────┘

       ↓ (Parallel)
       
┌─────────────────────┐
│  Repository Layer   │ ← PortfolioRepository.java
│   (Data Access)     │   - JPA queries
└──────┬──────────────┘   - CRUD operations
       │
       ↓
┌─────────────────────┐
│   MySQL Database    │ Table: portfolio
│   (Persistence)     │ Stores: id, ticker, quantity, buyPrice
└─────────────────────┘
```

---

## ⚙️ Configuration

### `application.properties`
```properties
# Application Name
spring.application.name=portfolio-manager

# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/portfolio_db
spring.datasource.username=root
spring.datasource.password=password

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# Alpha Vantage API Configuration
alphavantage.api.key=YOUR_API_KEY_HERE
alphavantage.api.url=https://www.alphavantage.co/query

# Swagger UI
springdoc.swagger-ui.path=/swagger-ui.html
```

### API Rate Limits
- **Alpha Vantage Free Tier**: 5 API calls per minute, 500 calls per day
- **Application**: Implements 12-second delays between calls to stay within limits

---

## 🚀 Setup & Installation

### Prerequisites
- Java 17 or higher
- MySQL 8.0
- Maven 3.6+
- Alpha Vantage API Key (free at https://www.alphavantage.co/support/#api-key)

### Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd portfolio-manager
   ```

2. **Create MySQL database**
   ```sql
   CREATE DATABASE portfolio_db;
   ```

3. **Configure application.properties**
   - Update database credentials
   - Add your Alpha Vantage API key

4. **Build the project**
   ```bash
   mvn clean install
   ```

5. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

6. **Access the application**
   - API Base URL: `http://localhost:8080/portfolio`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`

### Testing APIs
```bash
# Add a stock
curl -X POST http://localhost:8080/portfolio/ \
  -H "Content-Type: application/json" \
  -d '{"assetType":"STOCK","ticker":"AAPL","quantity":10,"buyPrice":150}'

# View dashboard
curl http://localhost:8080/portfolio/dashboard

# Get stock details
curl http://localhost:8080/portfolio/stock/TSLA
```

---

## 🔧 Key Features

### 1. Real-Time Price Tracking
- Fetches live stock prices from Alpha Vantage
- Updates portfolio valuations dynamically
- Graceful fallback to buy price if API fails

### 2. Portfolio Analytics
- Total portfolio value calculation
- Asset allocation breakdown (stocks/bonds/cash)
- Profit/Loss tracking per holding
- Performance metrics and best performer identification

### 3. Stock Research
- Detailed company information
- Market cap, P/E ratio, EPS
- 52-week high/low ranges
- Sector and industry classification

### 4. Error Handling
- Rate limit detection and custom exceptions
- Graceful degradation on API failures
- Validation and proper HTTP status codes

---

## 📝 Notes

- **Thread Safety**: Price fetching is sequential with delays to avoid rate limiting
- **Caching**: Prices are cached per request to minimize API calls
- **Database**: Hibernate auto-creates/updates tables based on entities
- **API Documentation**: Auto-generated via SpringDoc OpenAPI

---

## 🤝 Contributing

Feel free to submit issues and enhancement requests!

---

## 📄 License

This project is for educational purposes.