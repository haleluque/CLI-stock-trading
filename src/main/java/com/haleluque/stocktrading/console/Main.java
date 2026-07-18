package com.haleluque.stocktrading.console;

import com.haleluque.stocktrading.config.ConfigLoader;
import com.haleluque.stocktrading.entity.MarketConfig;
import com.haleluque.stocktrading.service.StockManagementService;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        ConfigLoader configLoader = new ConfigLoader();
        MarketConfig marketConfig = configLoader.load();
        StockManagementService stockManagementService =
                new StockManagementService(marketConfig, configLoader);
        new ConsoleApp(stockManagementService).run();
    }
}
