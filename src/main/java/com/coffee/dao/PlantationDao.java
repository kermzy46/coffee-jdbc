package com.coffee.dao;

import com.coffee.db.ConnectionManager;
import com.coffee.model.Plantation;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PlantationDao {

    public int insert(Plantation p) throws SQLException {
        String sql = "INSERT INTO plantation (country) VALUES (?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCountry());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                p.setId(id);
                return id;
            }
        }
    }

    public Optional<Plantation> findById(int id) throws SQLException {
        String sql = "SELECT id, country FROM plantation WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Plantation> findAll() throws SQLException {
        String sql = "SELECT id, country FROM plantation ORDER BY country";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Plantation> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean update(Plantation p) throws SQLException {
        String sql = "UPDATE plantation SET country = ? WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCountry());
            ps.setInt(2, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM plantation WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Plantation map(ResultSet rs) throws SQLException {
        return new Plantation(rs.getInt("id"), rs.getString("country"));
    }
}
