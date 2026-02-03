package com.portfolio.portfolio_manager.controller;

import com.portfolio.portfolio_manager.dto.PerformanceResponse;
import com.portfolio.portfolio_manager.dto.PortfolioHoldingResponse;
import com.portfolio.portfolio_manager.dto.StockDetailsResponse;
import com.portfolio.portfolio_manager.entity.Portfolio;
import com.portfolio.portfolio_manager.service.PortfolioService;
import org.springframework.web.bind.annotation.*;
import com.portfolio.portfolio_manager.dto.DashboardResponse;


import java.util.List;

@RestController
@RequestMapping("/portfolio")
public class PortfolioController {

    private final PortfolioService service;

    public PortfolioController(PortfolioService service) {
        this.service = service;
    }

    // View portfolio
    @GetMapping("/")
    public List<Portfolio> getPortfolio() {
        return service.getAllPortfolios();
    }

    // Add asset
    @PostMapping("/")
    public Portfolio addPortfolio(@RequestBody Portfolio portfolio) {
        return service.addPortfolio(portfolio);
    }

    // Remove asset
    @DeleteMapping("/{id}")
    public String deletePortfolio(@PathVariable Long id) {
        service.deletePortfolio(id);
        return "Portfolio entry deleted successfully";
    }

    @GetMapping("/dashboard")
    public DashboardResponse getDashboard() {
        return service.getDashboardData();
    }

    @GetMapping("/live-value")
    public double getLivePortfolioValue() {
        return service.getLivePortfolioValue();
    }

    // Get holdings with current prices and P/L
    @GetMapping("/holdings")
    public List<PortfolioHoldingResponse> getHoldingsWithCurrentPrices() {
        return service.getHoldingsWithLivePrices();
    }

    // Market lookup endpoint
    @GetMapping("/stock/{ticker}")
    public StockDetailsResponse getStockDetails(@PathVariable String ticker) {
        return service.getStockDetailsForLookup(ticker);
    }

    // Performance metrics
    @GetMapping("/performance")
    public PerformanceResponse getPerformanceMetrics() {
        return service.getPerformanceMetrics();
    }

    // Search stocks (for Market Lookup autocomplete)
    @GetMapping("/search")
    public List<String> searchStocks(@RequestParam String query) {
        // You might want to implement a search service
        // For now, this can return matching tickers from your portfolio
        return service.searchStocksByQuery(query);
    }


}
