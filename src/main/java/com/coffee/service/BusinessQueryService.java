package com.coffee.service;

import com.coffee.db.ConnectionManager;

import java.sql.*;

import static com.coffee.service.CrudDemoService.truncate;

public class BusinessQueryService {

    // 1. Поставки по странам происхождения
    public void deliveriesByCountry() throws SQLException {
        System.out.println("=== Поставки по странам ===");
        String sql = """
                SELECT p.country, COUNT(d.id) AS deliveries
                FROM delivery d
                JOIN coffee_type ct ON d.id_type = ct.id
                JOIN plantation p   ON ct.id_plantation = p.id
                GROUP BY p.country
                ORDER BY deliveries DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-20s %-10s%n", "Страна", "Посылок");
            while (rs.next()) {
                System.out.printf("%-20s %-10d%n", rs.getString("country"), rs.getInt("deliveries"));
            }
        }
        System.out.println();
    }

    // 2. Топ клиентов по количеству посылок
    public void topClients() throws SQLException {
        System.out.println("=== Топ клиентов по посылкам ===");
        String sql = """
                SELECT c.id, c.taste_preferences, COUNT(d.id) AS total
                FROM client c
                JOIN delivery d ON d.id_client = c.id
                GROUP BY c.id, c.taste_preferences
                ORDER BY total DESC
                LIMIT 5
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-30s %-10s%n", "ID", "Предпочтения", "Посылок");
            while (rs.next()) {
                System.out.printf("%-5d %-30s %-10d%n",
                        rs.getInt("id"),
                        truncate(rs.getString("taste_preferences"), 29),
                        rs.getInt("total"));
            }
        }
        System.out.println();
    }

    // 3. Популярность вкусовых дескрипторов
    public void tastePopularity() throws SQLException {
        System.out.println("=== Популярность вкусов (кофе) ===");
        String sql = """
                SELECT ct.taste_descriptor, COUNT(d.id) AS deliveries
                FROM delivery d
                JOIN coffee_type ct ON d.id_type = ct.id
                GROUP BY ct.taste_descriptor
                ORDER BY deliveries DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-45s %-10s%n", "Вкус", "Посылок");
            while (rs.next()) {
                System.out.printf("%-45s %-10d%n",
                        truncate(rs.getString("taste_descriptor"), 44),
                        rs.getInt("deliveries"));
            }
        }
        System.out.println();
    }

    // 4. Статистика тарифов: сколько клиентов на каждом тарифе
    public void rateStatistics() throws SQLException {
        System.out.println("=== Статистика тарифов ===");
        String sql = """
                SELECT r.sending_frequency, r.volume_of_supplies, COUNT(c.id) AS clients
                FROM rate r
                LEFT JOIN client c ON c.id_rate = r.id
                GROUP BY r.id, r.sending_frequency, r.volume_of_supplies
                ORDER BY r.sending_frequency, r.volume_of_supplies
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-18s %-12s %-10s%n", "Частота (дн.)", "Объём (г)", "Клиентов");
            while (rs.next()) {
                System.out.printf("%-18d %-12d %-10d%n",
                        rs.getInt("sending_frequency"),
                        rs.getInt("volume_of_supplies"),
                        rs.getInt("clients"));
            }
        }
        System.out.println();
    }

    // 5. Средний и максимальный объём поставок по частоте отправки
    public void avgVolumeByFrequency() throws SQLException {
        System.out.println("=== Задание 1.4: Средний объём по частоте подписки ===");
        String sql = """
                SELECT
                    r.sending_frequency,
                    COUNT(c.id)                          AS clients,
                    ROUND(AVG(r.volume_of_supplies), 0)  AS avg_volume,
                    MIN(r.volume_of_supplies)             AS min_volume,
                    MAX(r.volume_of_supplies)             AS max_volume
                FROM rate r
                LEFT JOIN client c ON c.id_rate = r.id
                GROUP BY r.sending_frequency
                ORDER BY r.sending_frequency
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-16s %-10s %-12s %-10s %-10s%n",
                    "Частота (дн.)", "Клиентов", "Сред.объём", "Мин (г)", "Макс (г)");
            while (rs.next()) {
                System.out.printf("%-16d %-10d %-12.0f %-10d %-10d%n",
                        rs.getInt("sending_frequency"),
                        rs.getInt("clients"),
                        rs.getDouble("avg_volume"),
                        rs.getInt("min_volume"),
                        rs.getInt("max_volume"));
            }
        }
        System.out.println();
    }

    // 6. Детальный отчёт посылок: клиент → кофе → страна → дата → отзыв
    public void deliveriesWithDetails() throws SQLException {
        System.out.println("=== Детальный отчёт посылок ===");
        String sql = """
                SELECT
                    d.id,
                    c.id                        AS client_id,
                    c.taste_preferences,
                    ct.taste_descriptor,
                    p.country,
                    TO_CHAR(d.date, 'DD.MM.YYYY HH24:MI') AS date_str,
                    COALESCE(d.review, '—')     AS review
                FROM delivery d
                JOIN client c        ON d.id_client = c.id
                JOIN coffee_type ct  ON d.id_type = ct.id
                JOIN plantation p    ON ct.id_plantation = p.id
                ORDER BY d.date
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-8s %-22s %-14s %-18s %-30s%n",
                    "ID", "Клиент", "Дата", "Страна", "Вкус", "Отзыв");
            while (rs.next()) {
                System.out.printf("%-5d %-8d %-22s %-14s %-18s %-30s%n",
                        rs.getInt("id"),
                        rs.getInt("client_id"),
                        rs.getString("date_str"),
                        rs.getString("country"),
                        truncate(rs.getString("taste_descriptor"), 17),
                        truncate(rs.getString("review"), 29));
            }
        }
        System.out.println();
    }

    // 7. История доставок конкретного клиента
    public void clientHistory(int clientId) throws SQLException {
        System.out.println("=== История клиента #" + clientId + " ===");
        String sql = """
                SELECT
                    d.id,
                    ct.roast_profile,
                    ct.taste_descriptor,
                    p.country,
                    TO_CHAR(d.date, 'DD.MM.YYYY HH24:MI') AS date_str,
                    COALESCE(d.review, '—') AS review
                FROM delivery d
                JOIN coffee_type ct ON d.id_type = ct.id
                JOIN plantation p   ON ct.id_plantation = p.id
                WHERE d.id_client = ?
                ORDER BY d.date
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (first) {
                        System.out.printf("%-5s %-14s %-14s %-20s %-20s%n",
                                "ID", "Обжарка", "Страна", "Дата", "Отзыв");
                        first = false;
                    }
                    System.out.printf("%-5d %-14s %-14s %-20s %-20s%n",
                            rs.getInt("id"),
                            rs.getString("roast_profile"),
                            rs.getString("country"),
                            rs.getString("date_str"),
                            truncate(rs.getString("review"), 19));
                }
                if (first) System.out.println("Посылок нет");
            }
        }
        System.out.println();
    }

    // 8. Клиенты, которые ещё не получали посылок
    public void clientsWithoutDeliveries() throws SQLException {
        System.out.println("=== Клиенты без посылок ===");
        String sql = """
                SELECT c.id, c.taste_preferences, r.sending_frequency, r.volume_of_supplies
                FROM client c
                JOIN rate r ON c.id_rate = r.id
                WHERE c.id NOT IN (SELECT DISTINCT id_client FROM delivery)
                ORDER BY c.id
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s %-30s %-14s%n", "ID", "Предпочтения", "Тариф");
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d %-30s каждые %d дн, %d г%n",
                        rs.getInt("id"),
                        truncate(rs.getString("taste_preferences"), 29),
                        rs.getInt("sending_frequency"),
                        rs.getInt("volume_of_supplies"));
            }
            if (!found) System.out.println("Все клиенты уже получили хотя бы одну посылку.");
        }
        System.out.println();
    }

    // 9. Плантации и количество видов кофе с них
    public void plantationStats() throws SQLException {
        System.out.println("=== Плантации: виды кофе и посылки ===");
        String sql = """
                SELECT
                    p.country,
                    COUNT(DISTINCT ct.id) AS coffee_varieties,
                    COUNT(d.id)           AS total_deliveries
                FROM plantation p
                LEFT JOIN coffee_type ct ON ct.id_plantation = p.id
                LEFT JOIN delivery d     ON d.id_type = ct.id
                GROUP BY p.id, p.country
                ORDER BY total_deliveries DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-20s %-16s %-14s%n", "Страна", "Видов кофе", "Посылок");
            while (rs.next()) {
                System.out.printf("%-20s %-16d %-14d%n",
                        rs.getString("country"),
                        rs.getInt("coffee_varieties"),
                        rs.getInt("total_deliveries"));
            }
        }
        System.out.println();
    }

    // 10. Подбор кофе клиенту
    public void recommendCoffee(int clientId) throws SQLException {
        System.out.println("=== Рекомендации кофе для клиента #" + clientId + " ===");
        String prefSql = "SELECT taste_preferences FROM client WHERE id = ?";
        String prefs;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(prefSql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Клиент не найден.");
                    System.out.println();
                    return;
                }
                prefs = rs.getString("taste_preferences");
            }
        }
        System.out.printf("Предпочтения клиента: %s%n%n", prefs);

        String[] keywords = prefs.split("[,\\s]+");
        StringBuilder condBuilder = new StringBuilder();
        for (int i = 0; i < keywords.length; i++) {
            if (!keywords[i].isBlank()) {
                if (condBuilder.length() > 0) condBuilder.append(" OR ");
                condBuilder.append("ct.taste_descriptor ILIKE ?");
            }
        }
        if (condBuilder.length() == 0) {
            System.out.println("Предпочтения не указаны — рекомендации недоступны.");
            System.out.println();
            return;
        }

        String sql = """
                SELECT ct.id, ct.roast_profile, ct.taste_descriptor, p.country
                FROM coffee_type ct
                JOIN plantation p ON ct.id_plantation = p.id
                WHERE
                """ + condBuilder + """
                ORDER BY ct.id
                """;

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            for (String kw : keywords) {
                if (!kw.isBlank()) ps.setString(idx++, "%" + kw.trim() + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                System.out.printf("%-5s %-16s %-12s %-40s%n", "ID", "Обжарка", "Страна", "Вкус");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%-5d %-16s %-12s %-40s%n",
                            rs.getInt("id"),
                            rs.getString("roast_profile"),
                            rs.getString("country"),
                            truncate(rs.getString("taste_descriptor"), 39));
                }
                if (!found) System.out.println("Подходящих видов кофе не найдено.");
            }
        }
        System.out.println();
    }
}
