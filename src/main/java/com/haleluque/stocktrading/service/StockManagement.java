package com.haleluque.stocktrading.service;

import com.haleluque.stocktrading.entity.PriceUpdateResult;
import com.haleluque.stocktrading.entity.Stock;

import java.math.BigDecimal;

public interface StockManagement {

    Stock getStock(String symbol);

    String getFormattedDayPrice(String symbol);

    String formatAmount(BigDecimal amount);

    PriceUpdateResult updateDayPrice(String symbol, BigDecimal newPrice);

    String getFormattedPriceUpdate(PriceUpdateResult result);
}
