package com.haleluque.stocktrading.config;

import com.haleluque.stocktrading.entity.MarketConfig;

public interface MarketConfigRepository {

    MarketConfig load();

    void save(MarketConfig config);
}
