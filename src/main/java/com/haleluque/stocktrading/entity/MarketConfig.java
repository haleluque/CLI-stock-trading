package com.haleluque.stocktrading.entity;

import java.util.ArrayList;
import java.util.List;

public class MarketConfig {

    private TaxConfig taxes;
    private List<Stock> stocks = new ArrayList<>();

    public MarketConfig() {
    }

    public MarketConfig(TaxConfig taxes, List<Stock> stocks) {
        this.taxes = taxes;
        this.stocks = stocks != null ? stocks : new ArrayList<>();
    }

    public TaxConfig getTaxes() {
        return taxes;
    }

    public void setTaxes(TaxConfig taxes) {
        this.taxes = taxes;
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    public void setStocks(List<Stock> stocks) {
        this.stocks = stocks != null ? stocks : new ArrayList<>();
    }
}
