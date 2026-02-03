package com.portfolio.portfolio_manager.service;

import com.portfolio.portfolio_manager.entity.Holding;
import com.portfolio.portfolio_manager.entity.TransactionHistory;
import com.portfolio.portfolio_manager.entity.UserBalance;
import com.portfolio.portfolio_manager.repo.HoldingRepository;
import com.portfolio.portfolio_manager.repo.TransactionHistoryRepository;
import com.portfolio.portfolio_manager.repo.UserBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TradingService {

    private final HoldingRepository holdingRepository;
    private final TransactionHistoryRepository transactionRepository;
    private final UserBalanceRepository balanceRepository;

    public TradingService(HoldingRepository holdingRepository,
                         TransactionHistoryRepository transactionRepository,
                         UserBalanceRepository balanceRepository) {
        this.holdingRepository = holdingRepository;
        this.transactionRepository = transactionRepository;
        this.balanceRepository = balanceRepository;
    }

    // Get or initialize user balance
    public UserBalance getUserBalance() {
        List<UserBalance> balances = balanceRepository.findAll();
        if (balances.isEmpty()) {
            // Initialize with default balance
            UserBalance balance = new UserBalance(100000.0); // Starting balance
            return balanceRepository.save(balance);
        }
        return balances.get(0);
    }

    // Add money to balance
    public UserBalance addBalance(double amount) {
        UserBalance balance = getUserBalance();
        balance.setTotalPurse(balance.getTotalPurse() + amount);
        return balanceRepository.save(balance);
    }

    @Transactional
    public String buyStock(String stockName, double quantity, double pricePerShare) {
        UserBalance balance = getUserBalance();
        double totalCost = quantity * pricePerShare;

        // Check if user has sufficient balance
        if (balance.getTotalPurse() < totalCost) {
            throw new IllegalArgumentException(
                String.format("Insufficient balance. Required: %.2f, Available: %.2f", 
                    totalCost, balance.getTotalPurse())
            );
        }

        // Deduct from balance
        balance.setTotalPurse(balance.getTotalPurse() - totalCost);
        balanceRepository.save(balance);

        // Update or create holding
        Holding holding = holdingRepository.findByStockName(stockName)
            .orElse(new Holding(stockName, 0, 0));

        holding.setTotalQuantity(holding.getTotalQuantity() + quantity);
        holding.setTotalInvestmentPrice(holding.getTotalInvestmentPrice() + totalCost);
        holdingRepository.save(holding);

        // Record transaction
        TransactionHistory transaction = new TransactionHistory(
            LocalDateTime.now(),
            "BUY",
            stockName,
            quantity,
            pricePerShare,
            totalCost,
            balance.getTotalPurse()
        );
        transactionRepository.save(transaction);

        return String.format("Successfully bought %.2f shares of %s at %.2f per share. " +
                           "Total cost: %.2f. Remaining balance: %.2f",
            quantity, stockName, pricePerShare, totalCost, balance.getTotalPurse());
    }

    @Transactional
    public String sellStock(String stockName, double quantity, double pricePerShare) {
        // Check if holding exists
        Holding holding = holdingRepository.findByStockName(stockName)
            .orElseThrow(() -> new IllegalArgumentException("You don't own any shares of " + stockName));

        // Check if user has sufficient quantity
        if (holding.getTotalQuantity() < quantity) {
            throw new IllegalArgumentException(
                String.format("Insufficient shares. You own %.2f shares, trying to sell %.2f",
                    holding.getTotalQuantity(), quantity)
            );
        }

        UserBalance balance = getUserBalance();
        double totalValue = quantity * pricePerShare;

        // Add to balance
        balance.setTotalPurse(balance.getTotalPurse() + totalValue);
        balanceRepository.save(balance);

        // Update holding
        double proportionSold = quantity / holding.getTotalQuantity();
        holding.setTotalQuantity(holding.getTotalQuantity() - quantity);
        holding.setTotalInvestmentPrice(holding.getTotalInvestmentPrice() * (1 - proportionSold));

        if (holding.getTotalQuantity() <= 0) {
            // Remove holding if all shares sold
            holdingRepository.delete(holding);
        } else {
            holdingRepository.save(holding);
        }

        // Record transaction
        TransactionHistory transaction = new TransactionHistory(
            LocalDateTime.now(),
            "SELL",
            stockName,
            quantity,
            pricePerShare,
            totalValue,
            balance.getTotalPurse()
        );
        transactionRepository.save(transaction);

        String message = String.format("Successfully sold %.2f shares of %s at %.2f per share. " +
                                      "Total value: %.2f. New balance: %.2f",
            quantity, stockName, pricePerShare, totalValue, balance.getTotalPurse());

        if (holding.getTotalQuantity() <= 0) {
            message += " (All shares sold - holding removed)";
        }

        return message;
    }

    public List<Holding> getAllHoldings() {
        return holdingRepository.findAll();
    }

    public List<TransactionHistory> getTransactionHistory() {
        return transactionRepository.findAllByOrderByDateOfTransactionDesc();
    }

    public List<TransactionHistory> getTransactionHistoryForStock(String stockName) {
        return transactionRepository.findByStockNameOrderByDateOfTransactionDesc(stockName);
    }
}
