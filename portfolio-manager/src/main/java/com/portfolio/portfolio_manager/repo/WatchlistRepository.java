package com.portfolio.portfolio_manager.repo;

import com.portfolio.portfolio_manager.entity.Watchlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WatchlistRepository extends JpaRepository<Watchlist, Long> {
    Optional<Watchlist> findByStock(String stock);
    boolean existsByStock(String stock);
}
