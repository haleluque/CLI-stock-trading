package com.haleluque.stocktrading.console;

import com.haleluque.stocktrading.config.ConfigLoader;
import com.haleluque.stocktrading.config.MarketConfigRepository;
import com.haleluque.stocktrading.entity.MarketConfig;
import com.haleluque.stocktrading.service.StockManagement;
import com.haleluque.stocktrading.service.StockManagementService;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        MarketConfigRepository marketConfigRepository = new ConfigLoader();
        MarketConfig marketConfig = marketConfigRepository.load();
        StockManagement stockManagement = new StockManagementService(marketConfig, marketConfigRepository);
        new ConsoleApp(stockManagement).run();
    }
}
