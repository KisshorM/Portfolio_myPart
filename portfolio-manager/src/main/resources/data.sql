-- Initialize User Balance
INSERT INTO user_balance (total_purse) VALUES (100000.00);

-- Populate Holdings
INSERT INTO holding (stock_name, total_quantity, total_investment_price) VALUES
('AAPL', 50, 8500.00),
('GOOGL', 30, 4200.00),
('MSFT', 40, 14000.00),
('TSLA', 25, 5000.00),
('AMZN', 20, 3400.00),
('NVDA', 35, 19250.00),
('META', 15, 5250.00);

-- Populate Transaction History (in chronological order)
INSERT INTO transaction_history (date_of_transaction, type_of_transaction, stock_name, quantity, price_per_share, value, total_purse) VALUES
-- Initial purchases
('2025-01-15 09:30:00', 'BUY', 'AAPL', 30, 175.00, 5250.00, 94750.00),
('2025-01-16 10:15:00', 'BUY', 'GOOGL', 20, 140.00, 2800.00, 91950.00),
('2025-01-20 14:20:00', 'BUY', 'MSFT', 25, 380.00, 9500.00, 82450.00),
('2025-01-25 11:45:00', 'BUY', 'TSLA', 25, 200.00, 5000.00, 77450.00),
('2025-02-01 09:00:00', 'BUY', 'AMZN', 20, 170.00, 3400.00, 74050.00),
('2025-02-05 13:30:00', 'BUY', 'NVDA', 35, 550.00, 19250.00, 54800.00),
('2025-02-10 10:30:00', 'BUY', 'META', 15, 350.00, 5250.00, 49550.00),
-- Additional purchases
('2025-02-15 11:00:00', 'BUY', 'AAPL', 20, 165.00, 3250.00, 46300.00),
('2025-02-20 14:45:00', 'BUY', 'GOOGL', 10, 140.00, 1400.00, 44900.00),
('2025-02-25 09:15:00', 'BUY', 'MSFT', 15, 390.00, 5850.00, 39050.00),
-- Some sales
('2025-03-01 10:00:00', 'SELL', 'TSLA', 5, 220.00, 1100.00, 40150.00),
('2025-03-05 13:00:00', 'SELL', 'AAPL', 10, 180.00, 1800.00, 41950.00),
('2025-03-10 11:30:00', 'SELL', 'META', 5, 360.00, 1800.00, 43750.00);

-- Update final balance after all transactions
UPDATE user_balance SET total_purse = 43750.00 WHERE id = 1;

-- Populate Watchlist
INSERT INTO watchlist (stock) VALUES
('NFLX'),
('AMD'),
('INTC'),
('JPM'),
('BAC'),
('DIS'),
('COIN'),
('PYPL'),
('SQ'),
('UBER');

-- Populate original Portfolio table (if still in use)
INSERT INTO portfolio (asset_type, ticker, quantity, buy_price) VALUES
('STOCK', 'AAPL', 50, 170.00),
('STOCK', 'GOOGL', 30, 140.00),
('STOCK', 'MSFT', 40, 350.00),
('STOCK', 'TSLA', 20, 200.00),
('STOCK', 'AMZN', 20, 170.00),
('BOND', 'US10Y', 100, 95.50),
('BOND', 'CORP-AAA', 50, 98.00),
('CASH', 'USD', 5000, 1.00);
