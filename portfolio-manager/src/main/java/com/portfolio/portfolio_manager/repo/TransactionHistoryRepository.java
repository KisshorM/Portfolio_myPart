package com.portfolio.portfolio_manager.repo;

import com.portfolio.portfolio_manager.entity.TransactionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionHistoryRepository extends JpaRepository<TransactionHistory, Long> {
    List<TransactionHistory> findByStockNameOrderByDateOfTransactionDesc(String stockName);
    List<TransactionHistory> findAllByOrderByDateOfTransactionDesc();
}
