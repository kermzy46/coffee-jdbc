package com.coffee.service;

import com.coffee.dao.*;
import com.coffee.model.*;

import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

public class CrudDemoService {

    private final PlantationDao plantationDao = new PlantationDao();
    private final CoffeeTypeDao coffeeTypeDao = new CoffeeTypeDao();
    private final RateDao        rateDao       = new RateDao();
    private final ClientDao      clientDao     = new ClientDao();
    private final DeliveryDao    deliveryDao   = new DeliveryDao();

    public void demoRateCrud() throws SQLException {
        System.out.println("=== Задание 1.1: CRUD — Тарифы (Rate) ===");

        Rate newRate = new Rate(21, 350);
        int rateId = rateDao.insert(newRate);
        System.out.printf("Создан тариф: id=%d, частота=%d дн, объём=%d г%n",
                rateId, newRate.getSendingFrequency(), newRate.getVolumeOfSupplies());

        System.out.println("\nВсе тарифы:");
        for (Rate r : rateDao.findAll()) {
            System.out.printf("  id=%-3d  %s%n", r.getId(), r.describe());
        }

        newRate.setVolumeOfSupplies(400);
        boolean updated = rateDao.update(newRate);
        System.out.printf("%nОбновлён тариф id=%d: объём 350г → 400г (успех=%b)%n", rateId, updated);

        boolean deleted = rateDao.delete(rateId);
        System.out.printf("Удалён тариф id=%d (успех=%b)%n", rateId, deleted);
        System.out.println();
    }

    public void demoFindCoffeeByCountry() throws SQLException {
        System.out.println("=== Задание 1.2: Поиск видов кофе по стране плантации ===");

        String country = "Ethiopia";
        List<CoffeeType> types = coffeeTypeDao.findByCountry(country);
        if (types.isEmpty()) {
            System.out.println("Виды кофе из " + country + " не найдены.");
        } else {
            System.out.printf("Кофе из %s:%n", country);
            System.out.printf("%-5s %-16s %-40s%n", "ID", "Обжарка", "Вкус");
            for (CoffeeType ct : types) {
                System.out.printf("%-5d %-16s %-40s%n",
                        ct.getId(), ct.getRoastProfile(), ct.getTasteDescriptor());
            }
        }
        System.out.println();
    }

    public void demoBatchDeliveries() throws SQLException {
        System.out.println("=== Задание 1.3: Batch-вставка — 10 посылок (разные виды кофе) ===");

        // Создаём временного клиента
        Rate tmpRate = new Rate(7, 200);
        rateDao.insert(tmpRate);
        Client tmpClient = new Client(tmpRate.getId(), "Test", "0 orders");
        clientDao.insert(tmpClient);
        System.out.printf("Создан временный клиент id=%d%n", tmpClient.getId());

        List<Delivery> batch = new ArrayList<>();
        OffsetDateTime base = OffsetDateTime.of(2026, 6, 1, 10, 0, 0, 0, ZoneOffset.ofHours(3));
        for (int i = 0; i < 10; i++) {
            int coffeeTypeId = (i % 8) + 1;  // чередуем 8 видов кофе
            batch.add(new Delivery(tmpClient.getId(), coffeeTypeId, base.plusWeeks(i), null));
        }

        long start = System.nanoTime();
        int count = deliveryDao.batchInsert(batch);
        long elapsed = (System.nanoTime() - start) / 1_000_000;

        System.out.printf("Вставлено %d посылок за %d мс (batch)%n", count, elapsed);

        // Очистка
        for (Delivery d : deliveryDao.findByClient(tmpClient.getId())) {
            deliveryDao.delete(d.getId());
        }
        clientDao.delete(tmpClient.getId());
        rateDao.delete(tmpRate.getId());
        System.out.printf("Временные данные удалены (CASCADE)%n");
        System.out.println();
    }

    public void demoSubscribeTransaction() throws SQLException {
        System.out.println("=== Задание 1.5: Транзакция — оформление подписки ===");

        int clientId     = 2;
        int coffeeTypeId = 3;

        System.out.printf("Оформляем посылку: клиент=%d, кофе=%d...%n", clientId, coffeeTypeId);
        try {
            int deliveryId = deliveryDao.subscribeDelivery(clientId, coffeeTypeId);
            System.out.printf("Посылка оформлена! id=%d%n", deliveryId);

            // Добавляем отзыв
            deliveryDao.addReview(deliveryId, "Отличный выбор, рекомендую!");
            System.out.printf("Отзыв добавлен к посылке id=%d%n", deliveryId);

            // Попытка оформить с несуществующим клиентом
            System.out.println("\nПопытка оформить посылку для несуществующего клиента id=99999:");
            try {
                deliveryDao.subscribeDelivery(99999, coffeeTypeId);
            } catch (SQLException e) {
                System.out.printf("Ожидаемый откат транзакции: %s%n", e.getMessage());
            }

            // Удаляем тестовую посылку
            deliveryDao.delete(deliveryId);
            System.out.printf("Тестовая посылка id=%d удалена%n", deliveryId);
        } catch (SQLException e) {
            System.out.printf("Ошибка: %s%n", e.getMessage());
        }
        System.out.println();
    }

    public void demoCreate() throws SQLException {
        System.out.println("=== CREATE — Создание записей ===");

        Plantation p = new Plantation("Peru");
        plantationDao.insert(p);
        System.out.printf("Создана плантация: id=%d, страна=%s%n", p.getId(), p.getCountry());

        CoffeeType ct = new CoffeeType(p.getId(), "Medium-Light", "Stone Fruit, Citrus");
        coffeeTypeDao.insert(ct);
        System.out.printf("Создан вид кофе: id=%d, обжарка=%s%n", ct.getId(), ct.getRoastProfile());

        Rate rate = new Rate(14, 250);
        rateDao.insert(rate);
        System.out.printf("Создан тариф: id=%d, %s%n", rate.getId(), rate.describe());

        Client client = new Client(rate.getId(), "Citrus, Stone Fruit", "0 orders");
        clientDao.insert(client);
        System.out.printf("Создан клиент: id=%d%n", client.getId());

        Delivery delivery = new Delivery(client.getId(), ct.getId(), OffsetDateTime.now(), null);
        deliveryDao.insert(delivery);
        System.out.printf("Создана посылка: id=%d%n", delivery.getId());

        System.out.println();
    }

    public void demoRead() throws SQLException {
        System.out.println("=== READ — Чтение данных ===");

        System.out.println("\nПлантации:");
        System.out.printf("%-5s %-20s%n", "ID", "Страна");
        for (Plantation p : plantationDao.findAll()) {
            System.out.printf("%-5d %-20s%n", p.getId(), p.getCountry());
        }

        System.out.println("\nВиды кофе:");
        System.out.printf("%-5s %-8s %-16s %-40s%n", "ID", "Плант.", "Обжарка", "Вкус");
        for (CoffeeType ct : coffeeTypeDao.findAll()) {
            System.out.printf("%-5d %-8d %-16s %-40s%n",
                    ct.getId(), ct.getPlantationId(),
                    ct.getRoastProfile(), truncate(ct.getTasteDescriptor(), 39));
        }

        System.out.println("\nТарифы:");
        System.out.printf("%-5s %-20s %-12s%n", "ID", "Частота (дн.)", "Объём (г)");
        for (Rate r : rateDao.findAll()) {
            System.out.printf("%-5d %-20d %-12d%n", r.getId(), r.getSendingFrequency(), r.getVolumeOfSupplies());
        }

        System.out.println("\nКлиенты:");
        System.out.printf("%-5s %-8s %-30s%n", "ID", "Тариф", "Вкусовые предпочтения");
        for (Client c : clientDao.findAll()) {
            System.out.printf("%-5d %-8d %-30s%n", c.getId(), c.getRateId(),
                    truncate(c.getTastePreferences(), 29));
        }

        System.out.println();
    }

    public void demoUpdate() throws SQLException {
        System.out.println("=== UPDATE — Обновление данных ===");

        clientDao.findById(1).ifPresent(c -> {
            String old = c.getTastePreferences();
            c.setTastePreferences("Dark Chocolate, Earthy");
            try {
                boolean ok = clientDao.update(c);
                System.out.printf("Клиент id=1: предпочтения '%s' → 'Dark Chocolate, Earthy' (успех=%b)%n", old, ok);
                c.setTastePreferences(old);
                clientDao.update(c);  // откат изменения
            } catch (SQLException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        System.out.println();
    }

    public void demoDelete() throws SQLException {
        System.out.println("=== DELETE — Удаление данных ===");

        Plantation tmp = new Plantation("TestCountry");
        int tmpId = plantationDao.insert(tmp);
        System.out.printf("Создана временная плантация id=%d%n", tmpId);

        boolean deleted = plantationDao.delete(tmpId);
        System.out.printf("Удалена плантация id=%d (успех=%b)%n", tmpId, deleted);

        boolean notFound = plantationDao.delete(99999);
        System.out.printf("Удаление несуществующего id=99999 (успех=%b)%n", notFound);

        System.out.println();
    }

    public void demoBatchInsert() throws SQLException {
        System.out.println("=== BATCH INSERT — Массовая вставка ===");

        Rate tmpRate = new Rate(7, 100);
        rateDao.insert(tmpRate);
        Client tmpClient = new Client(tmpRate.getId(), "Any", "batch test");
        clientDao.insert(tmpClient);

        List<Delivery> deliveries = new ArrayList<>();
        OffsetDateTime base = OffsetDateTime.now();
        for (int i = 0; i < 5; i++) {
            deliveries.add(new Delivery(tmpClient.getId(), (i % 4) + 1, base.plusDays(i * 7L), null));
        }

        long start = System.nanoTime();
        int count = deliveryDao.batchInsert(deliveries);
        long elapsed = (System.nanoTime() - start) / 1_000_000;
        System.out.printf("Вставлено %d посылок за %d мс%n", count, elapsed);

        // Очистка
        for (Delivery d : deliveryDao.findByClient(tmpClient.getId())) {
            deliveryDao.delete(d.getId());
        }
        clientDao.delete(tmpClient.getId());
        rateDao.delete(tmpRate.getId());
        System.out.println("Тестовые данные удалены.");
        System.out.println();
    }

    public void demoTransaction() throws SQLException {
        System.out.println("=== TRANSACTION — Оформление подписки ===");

        int clientId = 1, coffeeTypeId = 2;
        System.out.printf("Оформляем посылку: клиент=%d, кофе=%d%n", clientId, coffeeTypeId);
        try {
            int deliveryId = deliveryDao.subscribeDelivery(clientId, coffeeTypeId);
            System.out.printf("Посылка id=%d оформлена!%n", deliveryId);
            deliveryDao.delete(deliveryId);
        } catch (SQLException e) {
            System.out.printf("Ошибка: %s%n", e.getMessage());
        }
        System.out.println();
    }

    static String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
