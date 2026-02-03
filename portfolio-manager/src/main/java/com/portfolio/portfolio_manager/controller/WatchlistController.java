package com.portfolio.portfolio_manager.controller;

import com.portfolio.portfolio_manager.entity.Watchlist;
import com.portfolio.portfolio_manager.service.WatchlistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    // Add stock to watchlist
    @PostMapping("/")
    public ResponseEntity<?> addToWatchlist(@RequestParam String stock) {
        try {
            Watchlist watchlist = watchlistService.addToWatchlist(stock);
            return ResponseEntity.ok(watchlist);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Remove stock from watchlist
    @DeleteMapping("/{stock}")
    public ResponseEntity<String> removeFromWatchlist(@PathVariable String stock) {
        try {
            String result = watchlistService.removeFromWatchlist(stock);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // View all watchlist stocks
    @GetMapping("/")
    public List<Watchlist> getAllWatchlist() {
        return watchlistService.getAllWatchlist();
    }
}
