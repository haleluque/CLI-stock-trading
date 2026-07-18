package com.haleluque.stocktrading.service;

import com.haleluque.stocktrading.config.ConfigLoader;
import com.haleluque.stocktrading.config.MarketConfigRepository;
import com.haleluque.stocktrading.entity.MarketConfig;
import com.haleluque.stocktrading.entity.PriceUpdateResult;
import com.haleluque.stocktrading.entity.Stock;
import com.haleluque.stocktrading.entity.TaxConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StockManagementServiceTest {

    @TempDir
    Path tempDir;

    private MarketConfig marketConfig;
    private MarketConfigRepository marketConfigRepository;
    private StockManagement service;

    @BeforeEach
    void setUp() {
        marketConfigRepository = new ConfigLoader(tempDir.resolve("market.json"));
        marketConfig = sampleConfig();
        service = new StockManagementService(marketConfig, marketConfigRepository);
    }

    // --- Option 2: consult day price ---

    @Test
    void getStock_returnsCatalogEntry() {
        Stock stock = service.getStock("AAPL");

        assertEquals("AAPL", stock.getSymbol());
        assertEquals("Apple Inc.", stock.getName());
        assertEquals(0, new BigDecimal("10.00").compareTo(stock.getDayPrice()));
    }

    @Test
    void getStock_normalizesSymbolToUpperCase() {
        Stock stock = service.getStock("  aapl  ");

        assertEquals("AAPL", stock.getSymbol());
    }

    @Test
    void getStock_unknownSymbol_throws() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.getStock("TSLAX")
        );

        assertTrue(ex.getMessage().contains("TSLAX"));
    }

    @Test
    void getStock_blankSymbol_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.getStock(" "));
        assertThrows(IllegalArgumentException.class, () -> service.getStock(null));
    }

    @Test
    void getFormattedDayPrice_returnsExpectedFormat() {
        String output = service.getFormattedDayPrice("AAPL");

        assertEquals("precio_dia -> AAPL | nombre: Apple Inc. | precio: 10.00", output);
    }

    @Test
    void getFormattedDayPrice_unknownSymbol_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.getFormattedDayPrice("NOPE"));
    }

    // --- Option 3: update day price ---

    @Test
    void updateDayPrice_updatesInMemoryAndReturnsPreviousAndNew() {
        PriceUpdateResult result = service.updateDayPrice("AAPL", new BigDecimal("25.00"));

        assertEquals("AAPL", result.symbol());
        assertEquals(0, new BigDecimal("10.00").compareTo(result.previousPrice()));
        assertEquals(0, new BigDecimal("25.00").compareTo(result.newPrice()));
        assertEquals(0, new BigDecimal("25.00").compareTo(service.getStock("AAPL").getDayPrice()));
    }

    @Test
    void updateDayPrice_persistsChangeToJson() {
        service.updateDayPrice("MSFT", new BigDecimal("15.50"));

        MarketConfig reloaded = marketConfigRepository.load();
        Stock msft = reloaded.getStocks().stream()
                .filter(stock -> "MSFT".equals(stock.getSymbol()))
                .findFirst()
                .orElseThrow();

        assertEquals(0, new BigDecimal("15.50").compareTo(msft.getDayPrice()));
    }

    @Test
    void updateDayPrice_doesNotChangeOtherStocks() {
        service.updateDayPrice("AAPL", new BigDecimal("25.00"));

        assertEquals(0, new BigDecimal("10.00").compareTo(service.getStock("MSFT").getDayPrice()));
    }

    @Test
    void updateDayPrice_unknownSymbol_throwsAndDoesNotPersist() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateDayPrice("TSLAX", new BigDecimal("99.00"))
        );

        assertEquals(0, new BigDecimal("10.00").compareTo(service.getStock("AAPL").getDayPrice()));
    }

    @Test
    void updateDayPrice_negativePrice_throwsAndDoesNotChangeStock() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.updateDayPrice("AAPL", new BigDecimal("-5.00"))
        );

        assertEquals("New price cannot be negative.", ex.getMessage());
        assertEquals(0, new BigDecimal("10.00").compareTo(service.getStock("AAPL").getDayPrice()));
    }

    @Test
    void updateDayPrice_zeroPrice_throws() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> service.updateDayPrice("AAPL", BigDecimal.ZERO)
        );

        assertEquals("New price must be a decimal number greater than 0.", ex.getMessage());
        assertEquals(0, new BigDecimal("10.00").compareTo(service.getStock("AAPL").getDayPrice()));
    }

    @Test
    void updateDayPrice_nullPrice_throws() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateDayPrice("AAPL", null)
        );
        assertEquals(0, new BigDecimal("10.00").compareTo(service.getStock("AAPL").getDayPrice()));
    }

    @Test
    void getFormattedPriceUpdate_returnsExpectedFormat() {
        PriceUpdateResult result = service.updateDayPrice("AAPL", new BigDecimal("25.00"));

        String output = service.getFormattedPriceUpdate(result);

        assertEquals("precio_actualizado -> AAPL | anterior: 10.00 | nuevo: 25.00", output);
    }

    private static MarketConfig sampleConfig() {
        TaxConfig taxes = new TaxConfig(new BigDecimal("0.20"), new BigDecimal("20000"));
        List<Stock> stocks = new ArrayList<>();
        stocks.add(new Stock("AAPL", "Apple Inc.", new BigDecimal("10.00")));
        stocks.add(new Stock("MSFT", "Microsoft Corp.", new BigDecimal("10.00")));
        return new MarketConfig(taxes, stocks);
    }
}
