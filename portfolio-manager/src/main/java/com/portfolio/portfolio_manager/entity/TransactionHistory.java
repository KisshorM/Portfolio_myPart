package com.portfolio.portfolio_manager.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaction_history")
public class TransactionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateOfTransaction;
    private String typeOfTransaction; // BUY or SELL
    private String stockName;
    private double quantity;
    private double pricePerShare;
    private double value; // Total transaction value
    private double totalPurse; // Balance after transaction

    public TransactionHistory() {
    }

    public TransactionHistory(LocalDateTime dateOfTransaction, String typeOfTransaction, 
                            String stockName, double quantity, double pricePerShare, 
                            double value, double totalPurse) {
        this.dateOfTransaction = dateOfTransaction;
        this.typeOfTransaction = typeOfTransaction;
        this.stockName = stockName;
        this.quantity = quantity;
        this.pricePerShare = pricePerShare;
        this.value = value;
        this.totalPurse = totalPurse;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDateOfTransaction() {
        return dateOfTransaction;
    }

    public void setDateOfTransaction(LocalDateTime dateOfTransaction) {
        this.dateOfTransaction = dateOfTransaction;
    }

    public String getTypeOfTransaction() {
        return typeOfTransaction;
    }

    public void setTypeOfTransaction(String typeOfTransaction) {
        this.typeOfTransaction = typeOfTransaction;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public double getPricePerShare() {
        return pricePerShare;
    }

    public void setPricePerShare(double pricePerShare) {
        this.pricePerShare = pricePerShare;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public double getTotalPurse() {
        return totalPurse;
    }

    public void setTotalPurse(double totalPurse) {
        this.totalPurse = totalPurse;
    }
}
