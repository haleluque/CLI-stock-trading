package com.haleluque.stocktrading.console;

import com.haleluque.stocktrading.entity.PriceUpdateResult;
import com.haleluque.stocktrading.service.StockManagementService;

import java.math.BigDecimal;
import java.util.Scanner;

public class ConsoleApp {

    private static final String BACK = "back";
    private static final String EXIT = "exit";

    private final StockManagementService stockManagementService;
    private final Scanner scanner;

    public ConsoleApp(StockManagementService stockManagementService) {
        this(stockManagementService, new Scanner(System.in));
    }

    public ConsoleApp(StockManagementService stockManagementService, Scanner scanner) {
        this.stockManagementService = stockManagementService;
        this.scanner = scanner;
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1" -> handleBuySell();
                case "2" -> handleConsultPrice();
                case "3" -> handleUpdatePrice();
                case "4" -> handleHistory();
                case "5" -> handleGainsReport();
                case "0" -> {
                    System.out.println("Hasta luego.");
                    running = false;
                }
                default -> System.out.println("Error: opción inválida. Seleccione un número del menú.");
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println(" CLI - Operaciones de acciones");
        System.out.println("========================================");
        System.out.println("1. Comprar / vender acciones");
        System.out.println("2. Consultar precio de una accion");
        System.out.println("3. Actualizar precio de acciones");
        System.out.println("4. Ver historial de operaciones");
        System.out.println("5. Ver reporte de ganancias");
        System.out.println("0. Salir");
        System.out.println("========================================");
        System.out.print("Seleccione una opción: ");
    }

    private void handleBuySell() {
        System.out.println("Comprar / vender aún no está implementado.");
    }

    /**
     * Option 2: user enters symbols (one per line) until back/exit.
     */
    private void handleConsultPrice() {
        System.out.println("Consultar precio. Ingrese un acrónimo por línea. Escriba 'back' o 'exit' para volver.");
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (isReturnCommand(line)) {
                return;
            }

            try {
                System.out.println(stockManagementService.getFormattedDayPrice(line));
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    /**
     * Option 3: price {symbol} {new_price} until back/exit.
     */
    private void handleUpdatePrice() {
        System.out.println("Actualizar precio. Uso: price {acronimo} {nuevo_precio}. Escriba 'back' o 'exit' para volver.");
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (isReturnCommand(line)) {
                return;
            }

            String[] tokens = line.split("\\s+");
            if (tokens.length != 3 || !"price".equalsIgnoreCase(tokens[0])) {
                System.out.println("Error: formato inválido. Uso: price {acronimo} {nuevo_precio}");
                continue;
            }

            try {
                BigDecimal newPrice = new BigDecimal(tokens[2]);
                PriceUpdateResult result = stockManagementService.updateDayPrice(tokens[1], newPrice);
                System.out.println(stockManagementService.getFormattedPriceUpdate(result));
            } catch (NumberFormatException ex) {
                System.out.println("Error: nuevo_precio debe ser un número decimal mayor a 0.");
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void handleHistory() {
        System.out.println("Historial de operaciones aún no está implementado.");
    }

    private void handleGainsReport() {
        System.out.println("Reporte de ganancias aún no está implementado.");
    }

    private boolean isReturnCommand(String line) {
        return BACK.equalsIgnoreCase(line) || EXIT.equalsIgnoreCase(line);
    }
}
