package com.coffee.dao;

import com.coffee.db.ConnectionManager;
import com.coffee.model.CoffeeType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CoffeeTypeDao {

    public int insert(CoffeeType ct) throws SQLException {
        String sql = "INSERT INTO coffee_type (id_plantation, roast_profile, taste_descriptor) "
                   + "VALUES (?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ct.getPlantationId());
            ps.setString(2, ct.getRoastProfile());
            ps.setString(3, ct.getTasteDescriptor());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                ct.setId(id);
                return id;
            }
        }
    }

    public Optional<CoffeeType> findById(int id) throws SQLException {
        String sql = "SELECT id, id_plantation, roast_profile, taste_descriptor FROM coffee_type WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<CoffeeType> findAll() throws SQLException {
        String sql = "SELECT id, id_plantation, roast_profile, taste_descriptor FROM coffee_type ORDER BY id";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<CoffeeType> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public List<CoffeeType> findByCountry(String country) throws SQLException {
        String sql = """
                SELECT ct.id, ct.id_plantation, ct.roast_profile, ct.taste_descriptor
                FROM coffee_type ct
                JOIN plantation p ON ct.id_plantation = p.id
                WHERE p.country ILIKE ?
                ORDER BY ct.id
                """;
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, country);
            try (ResultSet rs = ps.executeQuery()) {
                List<CoffeeType> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    public boolean update(CoffeeType ct) throws SQLException {
        String sql = "UPDATE coffee_type SET id_plantation=?, roast_profile=?, taste_descriptor=? WHERE id=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ct.getPlantationId());
            ps.setString(2, ct.getRoastProfile());
            ps.setString(3, ct.getTasteDescriptor());
            ps.setInt(4, ct.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM coffee_type WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static CoffeeType map(ResultSet rs) throws SQLException {
        return new CoffeeType(
                rs.getInt("id"),
                rs.getInt("id_plantation"),
                rs.getString("roast_profile"),
                rs.getString("taste_descriptor"));
    }
}
