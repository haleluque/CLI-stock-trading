package com.haleluque.stocktrading.entity;

import java.math.BigDecimal;

public class Stock {

    private String symbol;
    private String name;
    private BigDecimal dayPrice;

    public Stock() {
    }

    public Stock(String symbol, String name, BigDecimal dayPrice) {
        this.symbol = symbol;
        this.name = name;
        this.dayPrice = dayPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getDayPrice() {
        return dayPrice;
    }

    public void setDayPrice(BigDecimal dayPrice) {
        this.dayPrice = dayPrice;
    }
}
