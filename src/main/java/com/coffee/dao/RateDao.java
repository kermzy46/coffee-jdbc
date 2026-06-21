package com.coffee.dao;

import com.coffee.db.ConnectionManager;
import com.coffee.model.Rate;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RateDao {

    public int insert(Rate rate) throws SQLException {
        String sql = "INSERT INTO rate (sending_frequency, volume_of_supplies) VALUES (?, ?) RETURNING id";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rate.getSendingFrequency());
            ps.setInt(2, rate.getVolumeOfSupplies());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                int id = rs.getInt(1);
                rate.setId(id);
                return id;
            }
        }
    }

    public Optional<Rate> findById(int id) throws SQLException {
        String sql = "SELECT id, sending_frequency, volume_of_supplies FROM rate WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Rate> findAll() throws SQLException {
        String sql = "SELECT id, sending_frequency, volume_of_supplies FROM rate ORDER BY sending_frequency, volume_of_supplies";
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            List<Rate> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public boolean update(Rate rate) throws SQLException {
        String sql = "UPDATE rate SET sending_frequency=?, volume_of_supplies=? WHERE id=?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rate.getSendingFrequency());
            ps.setInt(2, rate.getVolumeOfSupplies());
            ps.setInt(3, rate.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM rate WHERE id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Rate map(ResultSet rs) throws SQLException {
        return new Rate(rs.getInt("id"), rs.getInt("sending_frequency"), rs.getInt("volume_of_supplies"));
    }
}
