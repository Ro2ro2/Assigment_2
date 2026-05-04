package com.masroofy.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.masroofy.model.DailyLimit;

public class DailyLimitDAO {

    private final Connection conn;

    public DailyLimitDAO() {
        this.conn = DatabaseHelper.getInstance().getConnection();
    }

    public void insertDailyLimit(DailyLimit limit) {
        String sql = "INSERT INTO daily_limit (cycle_id, value) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit.getCycleId());
            ps.setDouble(2, limit.getValue());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public DailyLimit getDailyLimit(int cycleId) {
        String sql = "SELECT * FROM daily_limit WHERE cycle_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cycleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new DailyLimit(
                    rs.getInt("id"),
                    rs.getInt("cycle_id"),
                    rs.getDouble("value")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateDailyLimit(int cycleId, double newValue) {
        String sql = "UPDATE daily_limit SET value = ? WHERE cycle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newValue);
            ps.setInt(2, cycleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}