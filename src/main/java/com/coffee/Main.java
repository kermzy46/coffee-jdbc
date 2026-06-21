package com.coffee;

import com.coffee.db.ConnectionManager;
import com.coffee.db.SchemaInitializer;
import com.coffee.service.BusinessQueryService;
import com.coffee.service.CrudDemoService;

import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final CrudDemoService    crudDemo = new CrudDemoService();
    private static final BusinessQueryService bizQuery = new BusinessQueryService();

    public static void main(String[] args) {
        System.out.println("=== JDBC Coffee Subscription Demo (Java 21 · PostgreSQL · HikariCP) ===\n");

        try {
            SchemaInitializer.initialize();
            System.out.println("БД готова.\n");
        } catch (SQLException e) {
            System.err.println("Ошибка инициализации: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.print("""
                    [1] CRUD  [2] Запросы  [3] Лаб. задания  [4] Всё  [0] Выход
                    > """);

            try {
                switch (scanner.nextLine().trim()) {
                    case "1" -> runCrudMenu(scanner);
                    case "2" -> runBusinessMenu(scanner);
                    case "3" -> runLabMenu(scanner);
                    case "4" -> runAllDemo();
                    case "0" -> running = false;
                    default  -> System.out.println("Неверный выбор.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка SQL: " + e.getMessage());
            }
        }

        System.out.println("До свидания!");
        ConnectionManager.close();
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    private static void runCrudMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Create  [2] Read  [3] Update  [4] Delete
                    [5] Batch   [6] Транзакция  [7] Всё  [0] Назад
                    > """);
            switch (scanner.nextLine().trim()) {
                case "1" -> crudDemo.demoCreate();
                case "2" -> crudDemo.demoRead();
                case "3" -> crudDemo.demoUpdate();
                case "4" -> crudDemo.demoDelete();
                case "5" -> crudDemo.demoBatchInsert();
                case "6" -> crudDemo.demoTransaction();
                case "7" -> runAllCrud();
                case "0" -> { return; }
                default  -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllCrud() throws SQLException {
        crudDemo.demoCreate();
        crudDemo.demoRead();
        crudDemo.demoUpdate();
        crudDemo.demoDelete();
        crudDemo.demoBatchInsert();
        crudDemo.demoTransaction();
    }

    // ── Бизнес-запросы ────────────────────────────────────────────────────────

    private static void runBusinessMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] По странам     [2] Топ клиентов  [3] Популярность вкусов
                    [4] Тарифы         [5] Ср.объём      [6] Детальный отчёт
                    [7] История клиента [8] Без посылок  [9] Плантации
                    [10] Рекомендации  [11] Всё          [0] Назад
                    > """);
            switch (scanner.nextLine().trim()) {
                case "1"  -> bizQuery.deliveriesByCountry();
                case "2"  -> bizQuery.topClients();
                case "3"  -> bizQuery.tastePopularity();
                case "4"  -> bizQuery.rateStatistics();
                case "5"  -> bizQuery.avgVolumeByFrequency();
                case "6"  -> bizQuery.deliveriesWithDetails();
                case "7"  -> {
                    System.out.print("ID клиента [1]: ");
                    String v = scanner.nextLine().trim();
                    bizQuery.clientHistory(v.isEmpty() ? 1 : Integer.parseInt(v));
                }
                case "8"  -> bizQuery.clientsWithoutDeliveries();
                case "9"  -> bizQuery.plantationStats();
                case "10" -> {
                    System.out.print("ID клиента [1]: ");
                    String v = scanner.nextLine().trim();
                    bizQuery.recommendCoffee(v.isEmpty() ? 1 : Integer.parseInt(v));
                }
                case "11" -> runAllBusinessQueries();
                case "0"  -> { return; }
                default   -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllBusinessQueries() throws SQLException {
        bizQuery.deliveriesByCountry();
        bizQuery.topClients();
        bizQuery.tastePopularity();
        bizQuery.rateStatistics();
        bizQuery.avgVolumeByFrequency();
        bizQuery.deliveriesWithDetails();
        bizQuery.clientHistory(1);
        bizQuery.clientsWithoutDeliveries();
        bizQuery.plantationStats();
        bizQuery.recommendCoffee(1);
    }

    // ── Лабораторные задания ───────────────────────────────────────────────────

    private static void runLabMenu(Scanner scanner) throws SQLException {
        while (true) {
            System.out.print("""
                    [1] Задание 1.1 — CRUD тарифы
                    [2] Задание 1.2 — Поиск кофе по стране плантации
                    [3] Задание 1.3 — Batch-вставка 10 посылок
                    [4] Задание 1.4 — Средний объём по частоте
                    [5] Задание 1.5 — Транзакция: оформление подписки
                    [6] Все задания  [0] Назад
                    > """);
            switch (scanner.nextLine().trim()) {
                case "1" -> crudDemo.demoRateCrud();
                case "2" -> crudDemo.demoFindCoffeeByCountry();
                case "3" -> crudDemo.demoBatchDeliveries();
                case "4" -> bizQuery.avgVolumeByFrequency();
                case "5" -> crudDemo.demoSubscribeTransaction();
                case "6" -> runAllLab();
                case "0" -> { return; }
                default  -> System.out.println("Неверный выбор.");
            }
        }
    }

    private static void runAllLab() throws SQLException {
        crudDemo.demoRateCrud();
        crudDemo.demoFindCoffeeByCountry();
        crudDemo.demoBatchDeliveries();
        bizQuery.avgVolumeByFrequency();
        crudDemo.demoSubscribeTransaction();
    }

    // ── Запустить всё ──────────────────────────────────────────────────────────

    private static void runAllDemo() throws SQLException {
        System.out.println("\n--- CRUD ---");
        runAllCrud();
        System.out.println("\n--- Бизнес-запросы ---");
        runAllBusinessQueries();
        System.out.println("\n--- Лабораторные задания ---");
        runAllLab();
        System.out.println("\nГотово.");
    }
}
