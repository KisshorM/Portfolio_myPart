package com.portfolio.portfolio_manager.repo;

import com.portfolio.portfolio_manager.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    Optional<Holding> findByStockName(String stockName);
    boolean existsByStockName(String stockName);
}
