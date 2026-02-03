package com.portfolio.portfolio_manager.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.portfolio_manager.dto.PriceResponse;
import com.portfolio.portfolio_manager.exception.ExternalRateLimitException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class PriceService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String apiUrl;

    public PriceService(
            RestTemplate restTemplate,
            ObjectMapper objectMapper,
            @Value("${alphavantage.api.key}") String apiKey,
            @Value("${alphavantage.api.url}") String apiUrl
    ) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
    }

    // Get current price for a single ticker using Alpha Vantage
    public double getCurrentPrice(String ticker) {
        try {
            String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", 
                    apiUrl, ticker, apiKey);
            
            String response = restTemplate.getForObject(url, String.class);
            
            if (response == null || response.isEmpty()) {
                System.err.println("Empty response for ticker: " + ticker);
                return 0.0;
            }
            
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode globalQuote = rootNode.path("Global Quote");
            
            if (globalQuote.isMissingNode() || globalQuote.isEmpty()) {
                System.err.println("No Global Quote data for ticker: " + ticker);
                return 0.0;
            }
            
            JsonNode priceNode = globalQuote.path("05. price");
            
            if (priceNode.isMissingNode() || priceNode.asText().isEmpty()) {
                System.err.println("No price data for ticker: " + ticker);
                return 0.0;
            }
            
            return priceNode.asDouble(0.0);
            
        } catch (Exception e) {
            System.err.println("Error fetching price for " + ticker + ": " + e.getMessage());
            return 0.0;
        }
    }

    // Get prices for multiple tickers (calls Alpha Vantage sequentially)
    public Map<String, Double> getPricesMap(String[] tickers) {
        Map<String, Double> prices = new HashMap<>();
        
        for (String ticker : tickers) {
            double price = getCurrentPrice(ticker);
            prices.put(ticker, price);
            
            // Sleep to avoid rate limiting (Alpha Vantage free tier: 5 calls/min)
            try {
                Thread.sleep(12000); // 12 seconds between calls
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Thread interrupted while waiting between API calls");
            }
        }
        
        return prices;
    }

    // Get detailed stock information using Alpha Vantage OVERVIEW endpoint
    public Map<String, Object> getStockDetails(String ticker) {
        try {
            String url = String.format("%s?function=OVERVIEW&symbol=%s&apikey=%s",
                    apiUrl, ticker, apiKey);
            
            String response = restTemplate.getForObject(url, String.class);
            
            if (response == null || response.isEmpty()) {
                System.err.println("Empty response for ticker details: " + ticker);
                return null;
            }
            
            JsonNode rootNode = objectMapper.readTree(response);
            
            // Check if we got rate limited or error
            if (rootNode.has("Note") || rootNode.has("Error Message")) {
                throw new ExternalRateLimitException("Rate limited or error from Alpha Vantage. Try again later.");
            }
            
            // Convert to Map for easier use
            Map<String, Object> details = new HashMap<>();
            details.put("Symbol", rootNode.path("Symbol").asText(""));
            details.put("Name", rootNode.path("Name").asText(""));
            details.put("MarketCapitalization", rootNode.path("MarketCapitalization").asDouble(0));
            details.put("PERatio", rootNode.path("PERatio").asDouble(0));
            details.put("EPS", rootNode.path("EPS").asDouble(0));
            details.put("52WeekHigh", rootNode.path("52WeekHigh").asDouble(0));
            details.put("52WeekLow", rootNode.path("52WeekLow").asDouble(0));
            details.put("Sector", rootNode.path("Sector").asText(""));
            details.put("Industry", rootNode.path("Industry").asText(""));
            details.put("Description", rootNode.path("Description").asText(""));
            
            return details;
            
        } catch (ExternalRateLimitException e) {
            throw e;
        } catch (Exception e) {
            System.err.println("Error fetching stock details for " + ticker + ": " + e.getMessage());
            return null;
        }
    }

    // Get stock stats using Alpha Vantage
    public PriceResponse getStockStats(String ticker) {
        try {
            double price = getCurrentPrice(ticker);
            PriceResponse response = new PriceResponse();
            response.setTicker(ticker);
            response.setPrice(price);
            return response;
        } catch (Exception e) {
            System.err.println("Error fetching stats for " + ticker + ": " + e.getMessage());
            return null;
        }
    }
}