package com.masroofy.data;

import com.masroofy.model.AllowanceCycle;
import com.masroofy.util.DateUtils;

import java.sql.*;

public class CycleDAO {

    private final Connection conn;

    public CycleDAO() {
        this.conn = DatabaseHelper.getInstance().getConnection();
    }

    public int insertCycle(AllowanceCycle cycle) {
        String sql = "INSERT INTO allowance_cycle " +
                     "(amount, start_date, end_date, remaining_balance, is_active) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDouble(1, cycle.getAmount());
            ps.setString(2, DateUtils.format(cycle.getStartDate()));
            ps.setString(3, DateUtils.format(cycle.getEndDate()));
            ps.setDouble(4, cycle.getRemainingBalance());
            ps.setInt(5, cycle.isActive() ? 1 : 0);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public AllowanceCycle getActiveCycle() {
        String sql = "SELECT * FROM allowance_cycle WHERE is_active = 1 LIMIT 1";
        try (Statement stmt = conn.createStatement();
             ResultSet rs   = stmt.executeQuery(sql)) {

            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deactivateCycle(int cycleId) {
        String sql = "UPDATE allowance_cycle SET is_active = 0 WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cycleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateRemainingBalance(int cycleId, double balance) {
        String sql = "UPDATE allowance_cycle SET remaining_balance = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, balance);
            ps.setInt(2, cycleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private AllowanceCycle mapRow(ResultSet rs) throws SQLException {
        return new AllowanceCycle(
            rs.getInt("id"),
            rs.getDouble("amount"),
            DateUtils.parse(rs.getString("start_date")),
            DateUtils.parse(rs.getString("end_date")),
            rs.getDouble("remaining_balance"),
            rs.getInt("is_active") == 1
        );
    }
}