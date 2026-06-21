package com.coffee.dao;

import com.coffee.db.ConnectionManager;
import com.coffee.model.Delivery;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DeliveryDao {

    public int insert(Delivery d) throws SQLException {
        String sql = "INSERT INTO delivery (id_client, id_type, date, review) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getClientId());
            ps.setInt(2, d.getCoffeeTypeId());
            ps.setObject(3, d.getDate());
            ps.setString(4, d.getReview());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                d.setId(id);
                return id;
            }
        }
    }

    public Optional<Delivery> findById(int id) throws SQLException {
        String sql = "SELECT id, id_client, id_type, date, review FROM delivery WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Delivery> findAll() throws SQLException {
        String sql = "SELECT id, id_client, id_type, date, review FROM delivery ORDER BY date";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Delivery> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public List<Delivery> findByClient(int clientId) throws SQLException {
        String sql = "SELECT id, id_client, id_type, date, review FROM delivery WHERE id_client=? ORDER BY date";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Delivery> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }


    public int batchInsert(List<Delivery> deliveries) throws SQLException {
        String sql = "INSERT INTO delivery (id_client, id_type, date, review) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                for (Delivery d : deliveries) {
                    ps.setInt(1, d.getClientId());
                    ps.setInt(2, d.getCoffeeTypeId());
                    ps.setObject(3, d.getDate() != null ? d.getDate() : OffsetDateTime.now());
                    ps.setString(4, d.getReview());
                    ps.addBatch();
                }
                int[] counts = ps.executeBatch();
                conn.commit();
                int total = 0;
                for (int c : counts) total += c;
                return total;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public int subscribeDelivery(int clientId, int coffeeTypeId) throws SQLException {
        try (Connection conn = ConnectionManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Убедиться, что клиент существует
                String checkClient = "SELECT id FROM client WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkClient)) {
                    ps.setInt(1, clientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Клиент id=" + clientId + " не найден");
                    }
                }

                // 2. Убедиться, что вид кофе существует
                String checkType = "SELECT id FROM coffee_type WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(checkType)) {
                    ps.setInt(1, coffeeTypeId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Вид кофе id=" + coffeeTypeId + " не найден");
                    }
                }

                // 3. Создать посылку
                String insertDelivery = "INSERT INTO delivery (id_client, id_type, date) VALUES (?, ?, NOW()) RETURNING id";
                int deliveryId;
                try (PreparedStatement ps = conn.prepareStatement(insertDelivery)) {
                    ps.setInt(1, clientId);
                    ps.setInt(2, coffeeTypeId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        deliveryId = rs.getInt(1);
                    }
                }

                // 4. Обновить историю заказов клиента (простая инкрементальная запись)
                String updateHistory = """
                        UPDATE client
                        SET order_history = order_history || ', доставка#' || ?
                        WHERE id = ?
                        """;
                try (PreparedStatement ps = conn.prepareStatement(updateHistory)) {
                    ps.setInt(1, deliveryId);
                    ps.setInt(2, clientId);
                    ps.executeUpdate();
                }

                conn.commit();
                return deliveryId;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean addReview(int deliveryId, String review) throws SQLException {
        String sql = "UPDATE delivery SET review = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, review);
            ps.setInt(2, deliveryId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM delivery WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Delivery map(ResultSet rs) throws SQLException {
        return new Delivery(
                rs.getInt("id"),
                rs.getInt("id_client"),
                rs.getInt("id_type"),
                rs.getObject("date", OffsetDateTime.class),
                rs.getString("review"));
    }
}
