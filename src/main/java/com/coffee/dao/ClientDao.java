package com.coffee.dao;

import com.coffee.db.ConnectionManager;
import com.coffee.model.Client;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClientDao {

    public int insert(Client c) throws SQLException {
        String sql = "INSERT INTO client (id_rate, taste_preferences, order_history) VALUES (?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getRateId());
            ps.setString(2, c.getTastePreferences());
            ps.setString(3, c.getOrderHistory());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                c.setId(id);
                return id;
            }
        }
    }

    public Optional<Client> findById(int id) throws SQLException {
        String sql = "SELECT id, id_rate, taste_preferences, order_history FROM client WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Client> findAll() throws SQLException {
        String sql = "SELECT id, id_rate, taste_preferences, order_history FROM client ORDER BY id";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Client> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public List<Client> findByRate(int rateId) throws SQLException {
        String sql = "SELECT id, id_rate, taste_preferences, order_history FROM client WHERE id_rate = ? ORDER BY id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rateId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Client> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public boolean update(Client c) throws SQLException {
        String sql = "UPDATE client SET id_rate=?, taste_preferences=?, order_history=? WHERE id=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getRateId());
            ps.setString(2, c.getTastePreferences());
            ps.setString(3, c.getOrderHistory());
            ps.setInt(4, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM client WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Client map(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id"),
                rs.getInt("id_rate"),
                rs.getString("taste_preferences"),
                rs.getString("order_history"));
    }
}
