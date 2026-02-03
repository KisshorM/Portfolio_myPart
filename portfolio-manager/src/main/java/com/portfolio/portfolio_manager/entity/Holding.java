package com.portfolio.portfolio_manager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "holding")
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String stockName;
    private double totalQuantity;
    private double totalInvestmentPrice; // Total amount invested (avg price * quantity)

    public Holding() {
    }

    public Holding(String stockName, double totalQuantity, double totalInvestmentPrice) {
        this.stockName = stockName;
        this.totalQuantity = totalQuantity;
        this.totalInvestmentPrice = totalInvestmentPrice;
    }

    public Long getId() {
        return id;
    }

    public String getStockName() {
        return stockName;
    }

    public void setStockName(String stockName) {
        this.stockName = stockName;
    }

    public double getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(double totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public double getTotalInvestmentPrice() {
        return totalInvestmentPrice;
    }

    public void setTotalInvestmentPrice(double totalInvestmentPrice) {
        this.totalInvestmentPrice = totalInvestmentPrice;
    }

    public double getAverageBuyPrice() {
        return totalQuantity > 0 ? totalInvestmentPrice / totalQuantity : 0;
    }
}
