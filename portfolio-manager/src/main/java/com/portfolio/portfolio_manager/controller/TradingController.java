package com.portfolio.portfolio_manager.controller;

import com.portfolio.portfolio_manager.dto.BuyStockRequest;
import com.portfolio.portfolio_manager.dto.SellStockRequest;
import com.portfolio.portfolio_manager.entity.Holding;
import com.portfolio.portfolio_manager.entity.TransactionHistory;
import com.portfolio.portfolio_manager.entity.UserBalance;
import com.portfolio.portfolio_manager.service.TradingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trading")
public class TradingController {

    private final TradingService tradingService;

    public TradingController(TradingService tradingService) {
        this.tradingService = tradingService;
    }

    // Get current balance
    @GetMapping("/balance")
    public UserBalance getBalance() {
        return tradingService.getUserBalance();
    }

    // Add balance (for testing or deposits)
    @PostMapping("/balance/add")
    public UserBalance addBalance(@RequestParam double amount) {
        return tradingService.addBalance(amount);
    }

    // Buy stock - POST for new position, PATCH for adding to existing
    @PostMapping("/stock/buy")
    public ResponseEntity<String> buyStockNew(@RequestBody BuyStockRequest request) {
        try {
            String result = tradingService.buyStock(
                request.getStockName(), 
                request.getQuantity(), 
                request.getPricePerShare()
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/stock/buy")
    public ResponseEntity<String> buyStockAdd(@RequestBody BuyStockRequest request) {
        try {
            String result = tradingService.buyStock(
                request.getStockName(), 
                request.getQuantity(), 
                request.getPricePerShare()
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Sell stock - PATCH for partial sell
    @PatchMapping("/stock/sell")
    public ResponseEntity<String> sellStockPartial(@RequestBody SellStockRequest request) {
        try {
            String result = tradingService.sellStock(
                request.getStockName(), 
                request.getQuantity(), 
                request.getPricePerShare()
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Sell stock - DELETE for selling all shares
    @DeleteMapping("/stock/sell/{stockName}")
    public ResponseEntity<String> sellStockAll(
            @PathVariable String stockName,
            @RequestParam double pricePerShare) {
        try {
            // Get current holding to sell all
            Holding holding = tradingService.getAllHoldings().stream()
                .filter(h -> h.getStockName().equalsIgnoreCase(stockName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("You don't own any shares of " + stockName));

            String result = tradingService.sellStock(
                stockName, 
                holding.getTotalQuantity(), 
                pricePerShare
            );
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // View all holdings
    @GetMapping("/holdings")
    public List<Holding> getAllHoldings() {
        return tradingService.getAllHoldings();
    }

    // View transaction history
    @GetMapping("/transactions")
    public List<TransactionHistory> getTransactionHistory() {
        return tradingService.getTransactionHistory();
    }

    // View transaction history for specific stock
    @GetMapping("/transactions/{stockName}")
    public List<TransactionHistory> getTransactionHistoryForStock(@PathVariable String stockName) {
        return tradingService.getTransactionHistoryForStock(stockName);
    }
}
