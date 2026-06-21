package com.coffee.db;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.stream.Collectors;


public class SchemaInitializer {

    private static final Logger log = LoggerFactory.getLogger(SchemaInitializer.class);

    public static void initialize() throws SQLException {
        log.info("Инициализация схемы БД...");
        executeSqlFile("schema.sql");
        seedTestData();
        log.info("Схема создана и заполнена тестовыми данными");
    }


    private static void executeSqlFile(String fileName) throws SQLException {
        String sql;
        try (InputStream is = SchemaInitializer.class.getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) throw new RuntimeException("SQL-файл не найден: " + fileName);
            sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Ошибка чтения SQL-файла: " + fileName, e);
        }
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            log.info("Выполнен SQL-файл: {}", fileName);
        }
    }

    private static void seedTestData() throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                seedPlantations(conn);
                seedCoffeeTypes(conn);
                seedRates(conn);
                seedClients(conn);
                seedDeliveries(conn);
                conn.commit();
                log.info("Тестовые данные загружены");
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private static void seedPlantations(Connection conn) throws SQLException {
        String sql = "INSERT INTO plantation (country) VALUES (?)";
        String[] countries = {"Brazil", "Colombia", "Ethiopia", "Kenya", "Guatemala", "Vietnam"};
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String c : countries) {
                ps.setString(1, c);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedCoffeeTypes(Connection conn) throws SQLException {
        String sql = "INSERT INTO coffee_type (id_plantation, roast_profile, taste_descriptor) VALUES (?, ?, ?)";
        Object[][] types = {
                {1, "Medium",      "Chocolate, Nuts, Caramel"},
                {2, "Medium-Dark", "Caramel, Red Apple, Citrus"},
                {3, "Light",       "Berry, Jasmine, Blueberry"},
                {4, "Medium",      "Black Currant, Tomato, Citrus"},
                {5, "Dark",        "Dark Chocolate, Brown Sugar"},
                {6, "Dark",        "Earthy, Tobacco, Low Acidity"},
                {1, "Light",       "Honey, Almond, Milk Chocolate"},
                {3, "Medium",      "Peach, Hibiscus, Sweet Tea"},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] t : types) {
                ps.setInt(1, (int) t[0]);
                ps.setString(2, (String) t[1]);
                ps.setString(3, (String) t[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedRates(Connection conn) throws SQLException {
        String sql = "INSERT INTO rate (sending_frequency, volume_of_supplies) VALUES (?, ?)";
        int[][] rates = {
                {7,  200},   // Раз в неделю, 200 г
                {7,  500},
                {14, 200},
                {14, 500},
                {30, 1000},
                {30, 2000},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int[] r : rates) {
                ps.setInt(1, r[0]);
                ps.setInt(2, r[1]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedClients(Connection conn) throws SQLException {
        String sql = "INSERT INTO client (id_rate, taste_preferences, order_history) VALUES (?, ?, ?)";
        Object[][] clients = {
                {1, "Chocolate, Nuts",      "5 orders"},
                {2, "Berry, Floral",        "3 orders"},
                {3, "Caramel, Citrus",      "8 orders"},
                {4, "Dark, Earthy",         "2 orders"},
                {5, "Chocolate, Honey",     "12 orders"},
                {6, "Any",                  "1 order"},
                {1, "Fruity, Light roast",  "4 orders"},
                {3, "Nutty, Sweet",         "6 orders"},
                {5, "Berry, Hibiscus",      "0 orders"},
                {2, "Caramel, Brown Sugar", "7 orders"},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] c : clients) {
                ps.setInt(1, (int) c[0]);
                ps.setString(2, (String) c[1]);
                ps.setString(3, (String) c[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static void seedDeliveries(Connection conn) throws SQLException {
        String sql = "INSERT INTO delivery (id_client, id_type, date, review) VALUES (?, ?, ?::TIMESTAMPTZ, ?)";
        Object[][] deliveries = {
                {1,  1, "2026-05-01 10:00:00+03", "Отличный шоколадный вкус!"},
                {1,  3, "2026-05-08 10:00:00+03", null},
                {2,  3, "2026-05-02 11:00:00+03", "Прекрасный цветочный аромат"},
                {2,  8, "2026-05-16 11:00:00+03", "Очень мягкий"},
                {3,  2, "2026-05-03 09:00:00+03", "Хорошая кислотность"},
                {3,  4, "2026-05-17 09:00:00+03", "Интересный вкус смородины"},
                {3,  2, "2026-05-31 09:00:00+03", null},
                {4,  5, "2026-05-05 14:00:00+03", "Насыщенный, тёмный"},
                {5,  1, "2026-05-01 08:00:00+03", "Лучший бразильский!"},
                {5,  7, "2026-05-08 08:00:00+03", null},
                {5,  1, "2026-05-15 08:00:00+03", "Снова беру"},
                {5,  7, "2026-05-22 08:00:00+03", "Медовый — супер"},
                {6,  6, "2026-05-10 15:00:00+03", null},
                {7,  3, "2026-05-04 10:00:00+03", "Ягодный — освежает"},
                {7,  8, "2026-05-18 10:00:00+03", null},
                {8,  2, "2026-05-06 09:30:00+03", "Карамель чувствуется"},
                {8,  1, "2026-05-20 09:30:00+03", null},
                {10, 4, "2026-05-07 11:00:00+03", "Классика Кении"},
                {10, 5, "2026-05-21 11:00:00+03", null},
                {10, 4, "2026-06-04 11:00:00+03", "Второй раз беру — всё так же хорошо"},
        };
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Object[] d : deliveries) {
                ps.setInt(1, (int) d[0]);
                ps.setInt(2, (int) d[1]);
                ps.setString(3, (String) d[2]);
                if (d[3] == null) ps.setNull(4, Types.VARCHAR);
                else ps.setString(4, (String) d[3]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
