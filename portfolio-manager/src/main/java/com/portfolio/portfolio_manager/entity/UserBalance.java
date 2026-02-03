package com.portfolio.portfolio_manager.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "user_balance")
public class UserBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double totalPurse; // Current available balance

    public UserBalance() {
    }

    public UserBalance(double totalPurse) {
        this.totalPurse = totalPurse;
    }

    public Long getId() {
        return id;
    }

    public double getTotalPurse() {
        return totalPurse;
    }

    public void setTotalPurse(double totalPurse) {
        this.totalPurse = totalPurse;
    }
}
