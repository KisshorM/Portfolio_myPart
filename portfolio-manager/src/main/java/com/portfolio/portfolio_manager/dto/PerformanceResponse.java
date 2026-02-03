package com.portfolio.portfolio_manager.dto;

import java.util.List;

public class PerformanceResponse {
    private double totalProfitLoss;
    private String bestPerformer;
    private double portfolioVolatility;
    private double dividendYield;
    private List<SentimentAnalysis> sentimentAnalysis;

    public double getTotalProfitLoss() {
        return totalProfitLoss;
    }

    public void setTotalProfitLoss(double totalProfitLoss) {
        this.totalProfitLoss = totalProfitLoss;
    }

    public String getBestPerformer() {
        return bestPerformer;
    }

    public void setBestPerformer(String bestPerformer) {
        this.bestPerformer = bestPerformer;
    }

    public double getPortfolioVolatility() {
        return portfolioVolatility;
    }

    public void setPortfolioVolatility(double portfolioVolatility) {
        this.portfolioVolatility = portfolioVolatility;
    }

    public double getDividendYield() {
        return dividendYield;
    }

    public void setDividendYield(double dividendYield) {
        this.dividendYield = dividendYield;
    }

    public List<SentimentAnalysis> getSentimentAnalysis() {
        return sentimentAnalysis;
    }

    public void setSentimentAnalysis(List<SentimentAnalysis> sentimentAnalysis) {
        this.sentimentAnalysis = sentimentAnalysis;
    }
}