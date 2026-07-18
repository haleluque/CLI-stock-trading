package com.haleluque.stocktrading.service;

import com.haleluque.stocktrading.config.MarketConfigRepository;
import com.haleluque.stocktrading.entity.MarketConfig;
import com.haleluque.stocktrading.entity.PriceUpdateResult;
import com.haleluque.stocktrading.entity.Stock;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class StockManagementService implements StockManagement {

    private final MarketConfig marketConfig;
    private final MarketConfigRepository marketConfigRepository;

    public StockManagementService(MarketConfig marketConfig, MarketConfigRepository marketConfigRepository) {
        this.marketConfig = marketConfig;
        this.marketConfigRepository = marketConfigRepository;
    }

    /**
     * Looks up a stock in the catalog by symbol.
     * Corresponds to menu option: consult day price.
     */
    @Override
    public Stock getStock(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required.");
        }
        return findStock(symbol.trim().toUpperCase());
    }

    /**
     * Returns the day price quote for a symbol in the display format:
     * precio_dia -> AAPL | nombre: Apple Inc. | precio: 10.00
     */
    @Override
    public String getFormattedDayPrice(String symbol) {
        Stock stock = getStock(symbol);
        String price = formatAmount(stock.getDayPrice());
        return "precio_dia -> " + stock.getSymbol()
                + " | nombre: " + stock.getName()
                + " | precio: " + price;
    }

    /**
     * Formats a monetary amount to 2 decimal places using HALF_UP rounding.
     */
    @Override
    public String formatAmount(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    /**
     * Updates the day price for a stock in the catalog and persists the change to JSON.
     * Corresponds to: price {symbol} {new_price}
     */
    @Override
    public PriceUpdateResult updateDayPrice(String symbol, BigDecimal newPrice) {
        if (symbol == null || symbol.isBlank()) {
            throw new IllegalArgumentException("Symbol is required.");
        }
        if (newPrice == null) {
            throw new IllegalArgumentException("New price is required.");
        }
        if (newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("New price cannot be negative.");
        }
        if (newPrice.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("New price must be a decimal number greater than 0.");
        }

        String normalizedSymbol = symbol.trim().toUpperCase();
        Stock stock = findStock(normalizedSymbol);

        BigDecimal previousPrice = stock.getDayPrice();
        stock.setDayPrice(newPrice);
        marketConfigRepository.save(marketConfig);

        return new PriceUpdateResult(normalizedSymbol, previousPrice, newPrice);
    }

    /**
     * Returns the price update confirmation in the display format:
     * precio_actualizado -> AAPL | anterior: 10.00 | nuevo: 25.00
     */
    @Override
    public String getFormattedPriceUpdate(PriceUpdateResult result) {
        return "precio_actualizado -> " + result.symbol()
                + " | anterior: " + formatAmount(result.previousPrice())
                + " | nuevo: " + formatAmount(result.newPrice());
    }

    private Stock findStock(String symbol) {
        return marketConfig.getStocks().stream()
                .filter(stock -> stock.getSymbol() != null
                        && stock.getSymbol().equalsIgnoreCase(symbol))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Symbol " + symbol + " is not in the available stock catalog."));
    }
}
