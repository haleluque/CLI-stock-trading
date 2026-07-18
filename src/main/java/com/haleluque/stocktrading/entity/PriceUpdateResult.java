package com.haleluque.stocktrading.entity;

import java.math.BigDecimal;

public record PriceUpdateResult(String symbol, BigDecimal previousPrice, BigDecimal newPrice) {
}
