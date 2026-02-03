package com.portfolio.portfolio_manager.service;

import com.portfolio.portfolio_manager.entity.Watchlist;
import com.portfolio.portfolio_manager.repo.WatchlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;

    public WatchlistService(WatchlistRepository watchlistRepository) {
        this.watchlistRepository = watchlistRepository;
    }

    public Watchlist addToWatchlist(String stock) {
        if (watchlistRepository.existsByStock(stock)) {
            throw new IllegalArgumentException(stock + " is already in your watchlist");
        }
        Watchlist watchlist = new Watchlist(stock);
        return watchlistRepository.save(watchlist);
    }

    public String removeFromWatchlist(String stock) {
        Watchlist watchlist = watchlistRepository.findByStock(stock)
            .orElseThrow(() -> new IllegalArgumentException(stock + " is not in your watchlist"));
        watchlistRepository.delete(watchlist);
        return stock + " removed from watchlist";
    }

    public List<Watchlist> getAllWatchlist() {
        return watchlistRepository.findAll();
    }
}
