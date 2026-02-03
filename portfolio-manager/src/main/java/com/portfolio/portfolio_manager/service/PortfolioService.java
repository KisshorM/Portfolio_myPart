package com.portfolio.portfolio_manager.service;

import com.portfolio.portfolio_manager.dto.PerformanceResponse;
import com.portfolio.portfolio_manager.dto.PortfolioHoldingResponse;
import com.portfolio.portfolio_manager.dto.SentimentAnalysis;
import com.portfolio.portfolio_manager.dto.StockDetailsResponse;
import com.portfolio.portfolio_manager.entity.Portfolio;
import com.portfolio.portfolio_manager.repo.PortfolioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.portfolio.portfolio_manager.dto.DashboardResponse;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PortfolioService {


    private final PortfolioRepository repository;
    private final PriceService priceService;

    public PortfolioService(PortfolioRepository repository,
                            PriceService priceService) {
        this.repository = repository;
        this.priceService = priceService;
    }

    public List<Portfolio> getAllPortfolios() {
        return repository.findAll();
    }

    public Portfolio addPortfolio(Portfolio portfolio) {
        return repository.save(portfolio);
    }

    public void deletePortfolio(Long id) {
        repository.deleteById(id);
    }
    public double getLivePortfolioValue() {
        List<Portfolio> portfolios = repository.findAll();

        // Collect unique tickers
        String[] tickers = portfolios.stream()
                .map(Portfolio::getTicker)
                .filter(ticker -> ticker != null && !ticker.isEmpty())
                .distinct()
                .toArray(String[]::new);

        // Fetch prices using Alpha Vantage
        Map<String, Double> priceCache = new HashMap<>();
        for (String ticker : tickers) {
            double price = priceService.getCurrentPrice(ticker);
            priceCache.put(ticker, price);
        }

        double totalValue = 0;
        for (Portfolio p : portfolios) {
            Double currentPrice = priceCache.get(p.getTicker());
            if (currentPrice != null && currentPrice > 0) {
                totalValue += currentPrice * p.getQuantity();
            }
        }

        return totalValue;
    }

    // Update getDashboardData to use live prices
    public DashboardResponse getDashboardData() {
        List<Portfolio> portfolios = repository.findAll();

        // Fetch prices using Alpha Vantage
        String[] tickers = portfolios.stream()
                .map(Portfolio::getTicker)
                .filter(ticker -> ticker != null && !ticker.isEmpty())
                .distinct()
                .toArray(String[]::new);

        Map<String, Double> priceCache = new HashMap<>();
        for (String ticker : tickers) {
            double price = priceService.getCurrentPrice(ticker);
            priceCache.put(ticker, price);
        }

        double totalValue = 0;
        double stockValue = 0;
        double bondValue = 0;
        double cashValue = 0;

        for (Portfolio p : portfolios) {
            double currentPrice = 0;

            // Use live price for stocks, buy price for bonds/cash
            if ("STOCK".equalsIgnoreCase(p.getAssetType())) {
                Double fetchedPrice = priceCache.get(p.getTicker());
                if (fetchedPrice != null && fetchedPrice > 0) {
                    currentPrice = fetchedPrice;
                } else {
                    currentPrice = p.getBuyPrice(); // Fallback
                }
            } else {
                currentPrice = p.getBuyPrice();
            }

            double value = p.getQuantity() * currentPrice;
            totalValue += value;

            if ("STOCK".equalsIgnoreCase(p.getAssetType())) {
                stockValue += value;
            } else if ("BOND".equalsIgnoreCase(p.getAssetType())) {
                bondValue += value;
            } else if ("CASH".equalsIgnoreCase(p.getAssetType())) {
                cashValue += value;
            }
        }

        double stockPercentage = totalValue > 0 ? (stockValue / totalValue) * 100 : 0;
        double bondPercentage = totalValue > 0 ? (bondValue / totalValue) * 100 : 0;
        double cashPercentage = totalValue > 0 ? (cashValue / totalValue) * 100 : 0;

        return new DashboardResponse(
                totalValue,
                stockValue,
                bondValue,
                cashValue,
                stockPercentage,
                bondPercentage,
                cashPercentage
        );
    }

    public List<PortfolioHoldingResponse> getHoldingsWithLivePrices() {
        List<Portfolio> portfolios = repository.findAll();
        String[] tickers = portfolios.stream()
                .map(Portfolio::getTicker)
                .distinct()
                .toArray(String[]::new);

        // Fetch prices using Alpha Vantage
        Map<String, Double> priceCache = new HashMap<>();
        for (String ticker : tickers) {
            double price = priceService.getCurrentPrice(ticker);
            priceCache.put(ticker, price);
        }

        List<PortfolioHoldingResponse> holdings = new ArrayList<>();
        for (Portfolio p : portfolios) {
            PortfolioHoldingResponse holding = new PortfolioHoldingResponse();

            holding.setId(p.getId());
            holding.setSymbol(p.getTicker());
            holding.setShares(p.getQuantity());
            holding.setCostBasis(p.getBuyPrice());

            Double currentPrice = priceCache.get(p.getTicker());
            if (currentPrice != null && currentPrice > 0) {
                holding.setCurrentPrice(currentPrice);
                holding.setCompanyName(p.getTicker()); // Alpha Vantage doesn't provide company name in GLOBAL_QUOTE
            } else {
                holding.setCurrentPrice(p.getBuyPrice());
                holding.setCompanyName(p.getTicker());
            }

            double marketValue = holding.getCurrentPrice() * p.getQuantity();
            double costValue = p.getBuyPrice() * p.getQuantity();
            holding.setMarketValue(marketValue);
            holding.setProfitLoss(marketValue - costValue);

            holdings.add(holding);
        }

        return holdings;
    }

    public StockDetailsResponse getStockDetailsForLookup(String ticker) {
        Map<String, Object> stockDetails = priceService.getStockDetails(ticker);
        if (stockDetails == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Stock data unavailable for " + ticker + ". Try again later.");
        }

        StockDetailsResponse response = new StockDetailsResponse();
        response.setTicker((String) stockDetails.get("Symbol"));
        response.setName((String) stockDetails.get("Name"));

        // Get current price separately
        double currentPrice = priceService.getCurrentPrice(ticker);
        response.setCurrentPrice(currentPrice);

        // Set other fields from OVERVIEW data
        response.setMarketCap((Double) stockDetails.getOrDefault("MarketCapitalization", 0.0));
        response.setPeRatio((Double) stockDetails.getOrDefault("PERatio", 0.0));
        response.setEps((Double) stockDetails.getOrDefault("EPS", 0.0));
        response.setWeekHigh52((Double) stockDetails.getOrDefault("52WeekHigh", 0.0));
        response.setWeekLow52((Double) stockDetails.getOrDefault("52WeekLow", 0.0));
        response.setSector((String) stockDetails.getOrDefault("Sector", ""));
        response.setIndustry((String) stockDetails.getOrDefault("Industry", ""));
        response.setDescription((String) stockDetails.getOrDefault("Description", ""));

        return response;
    }

    public PerformanceResponse getPerformanceMetrics() {
        List<PortfolioHoldingResponse> holdings = getHoldingsWithLivePrices();

        PerformanceResponse response = new PerformanceResponse();

        // Calculate total P/L
        double totalPL = holdings.stream()
                .mapToDouble(PortfolioHoldingResponse::getProfitLoss)
                .sum();
        response.setTotalProfitLoss(totalPL);

        // Find best performer
        holdings.stream()
                .max((h1, h2) -> Double.compare(h1.getProfitLoss(), h2.getProfitLoss()))
                .ifPresent(best -> response.setBestPerformer(best.getSymbol()));

        // Calculate sentiment for each holding
        List<SentimentAnalysis> sentiments = new ArrayList<>();
        for (PortfolioHoldingResponse holding : holdings) {
            SentimentAnalysis sentiment = new SentimentAnalysis();
            sentiment.setSymbol(holding.getSymbol());
            sentiment.setName(holding.getCompanyName());

            // Calculate 24h change (you'll need historical data)
            double change = ((holding.getCurrentPrice() - holding.getCostBasis()) / holding.getCostBasis()) * 100;
            sentiment.setChange24h(change);

            // Determine sentiment
            if (change > 2) sentiment.setSentiment("Bullish");
            else if (change < -2) sentiment.setSentiment("Bearish");
            else sentiment.setSentiment("Neutral");

            sentiments.add(sentiment);
        }
        response.setSentimentAnalysis(sentiments);

        return response;
    }

    public List<String> searchStocksByQuery(String query) {
        // Return distinct tickers from portfolio that match the query
        return repository.findAll().stream()
                .map(Portfolio::getTicker)
                .filter(ticker -> ticker != null && ticker.toUpperCase().contains(query.toUpperCase()))
                .distinct()
                .toList();
    }

}
