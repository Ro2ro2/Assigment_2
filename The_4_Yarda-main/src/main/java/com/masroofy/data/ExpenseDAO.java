package com.masroofy.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.masroofy.model.Category;
import com.masroofy.model.Expense;

public class ExpenseDAO {

    private final Connection conn;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ExpenseDAO() {
        this.conn = DatabaseHelper.getInstance().getConnection();
    }

    public void insertExpense(Expense expense) {
        String sql = "INSERT INTO expense (cycle_id, amount, category, timestamp) " +
                "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expense.getCycleId());
            ps.setDouble(2, expense.getAmount());
            ps.setString(3, expense.getCategory().name());
            ps.setString(4, expense.getTimestamp().format(FMT));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Expense> getExpensesByCycle(int cycleId) {
        String sql = "SELECT * FROM expense WHERE cycle_id = ? " +
                "ORDER BY timestamp DESC";
        List<Expense> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cycleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void updateExpense(Expense expense) {
        String sql = "UPDATE expense SET amount = ?, category = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, expense.getAmount());
            ps.setString(2, expense.getCategory().name());
            ps.setInt(3, expense.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteExpense(int expenseId) {
        String sql = "DELETE FROM expense WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, expenseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Total spent so far in this cycle
    public double getTotalSpent(int cycleId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM expense WHERE cycle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cycleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Remaining = cycle amount minus total spent
    public double getRemainingBalance(int cycleId) {
        String sql = "SELECT c.amount - COALESCE(SUM(e.amount), 0) " +
                "FROM allowance_cycle c " +
                "LEFT JOIN expense e ON e.cycle_id = c.id " +
                "WHERE c.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cycleId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private Expense mapRow(ResultSet rs) throws SQLException {
        return new Expense(
                rs.getInt("id"),
                rs.getInt("cycle_id"),
                rs.getDouble("amount"),
                Category.fromString(rs.getString("category")),
                LocalDateTime.parse(rs.getString("timestamp"), FMT)
        );
    }
    //Adding delete method to reset the cycle
    public void deleteExpensesByCycle(int cycleId) {
        String sql = "DELETE FROM expense WHERE cycle_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cycleId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}