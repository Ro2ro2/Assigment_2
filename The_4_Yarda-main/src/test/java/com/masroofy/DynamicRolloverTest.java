package com.masroofy;

import com.masroofy.controller.DynamicRollover;
import com.masroofy.data.CycleDAO;
import com.masroofy.data.DailyLimitDAO;
import com.masroofy.data.ExpenseDAO;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.Category;
import com.masroofy.model.DailyLimit;
import com.masroofy.model.Expense;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DynamicRolloverTest {

    // ---- Stubs -------------------------------------------------------- //

    private static CycleDAO cycleDAO(double amount, int daysFromNow) {
        return new CycleDAO() {
            @Override public AllowanceCycle getActiveCycle() {
                LocalDate end = LocalDate.now().plusDays(daysFromNow);
                return new AllowanceCycle(1, amount, LocalDate.now(), end, amount, true);
            }
            @Override public int insertCycle(AllowanceCycle c) { return 1; }
            @Override public void deactivateCycle(int id) {}
            @Override public void updateRemainingBalance(int id, double b) {}
        };
    }

    /** Returns a fixed remaining balance. */
    private static ExpenseDAO expenseDAO(double remaining) {
        return new ExpenseDAO() {
            @Override public void insertExpense(Expense e) {}
            @Override public void updateExpense(Expense e) {}
            @Override public void deleteExpense(int id) {}
            @Override public double getTotalSpent(int c)       { return 0; }
            @Override public double getRemainingBalance(int c) { return remaining; }
            @Override public List<Expense> getExpensesByCycle(int c) { return new ArrayList<>(); }
        };
    }

    private static DailyLimitDAO trackingLimitDAO(double[] captured) {
        return new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) {
                return new DailyLimit(1, c, captured[0]);
            }
            @Override public void updateDailyLimit(int cycleId, double v) {
                captured[0] = v;    // capture the value written to DB
            }
        };
    }

    // ---- isNewDay tests ---------------------------------------------- //

    @Test
    public void isNewDay_differentDays_returnsTrue() {
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 30), new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) { return null; }
            @Override public void updateDailyLimit(int c, double v) {}
        }, expenseDAO(700));

        LocalDate yesterday = LocalDate.now().minusDays(1);
        assertTrue(dr.isNewDay(yesterday, LocalDate.now()));
    }

    @Test
    public void isNewDay_sameDay_returnsFalse() {
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 30), new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) { return null; }
            @Override public void updateDailyLimit(int c, double v) {}
        }, expenseDAO(700));

        LocalDate today = LocalDate.now();
        assertFalse(dr.isNewDay(today, today));
    }

    @Test
    public void isNewDay_nullLastLogin_returnsFalse() {
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 30), new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) { return null; }
            @Override public void updateDailyLimit(int c, double v) {}
        }, expenseDAO(700));

        assertFalse(dr.isNewDay(null, LocalDate.now()));
    }

    // ---- getRemainingDays tests --------------------------------------- //

    @Test
    public void getRemainingDays_tenDaysLeft_returnsTen() {
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 10), new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) { return null; }
            @Override public void updateDailyLimit(int c, double v) {}
        }, expenseDAO(500));

        LocalDate today = LocalDate.now();
        LocalDate end   = today.plusDays(10);
        assertEquals(10, dr.getRemainingDays(end, today));
    }

    @Test
    public void getRemainingDays_lastDay_returnsOne() {
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 0), new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) { return null; }
            @Override public void updateDailyLimit(int c, double v) {}
        }, expenseDAO(0));

        LocalDate today = LocalDate.now();
        // end == today → raw diff = 0 → safety guard returns 1
        assertEquals(1, dr.getRemainingDays(today, today));
    }

    // ---- recalculate tests ------------------------------------------- //

    @Test
    public void recalculate_500remaining_10days_sets50() {
        double[] captured = {0.0};
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 10),
                trackingLimitDAO(captured),
                expenseDAO(500)          // remaining = 500
        );

        dr.recalculate(1);

        // Expected: 500 / 10 = 50.0
        assertEquals(50.0, captured[0], 0.001);
    }

    @Test
    public void recalculate_negativeBalance_setsNegativeLimit() {
        // User overspent: remaining = -100, 5 days left → limit = -20
        double[] captured = {0.0};
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 5),
                trackingLimitDAO(captured),
                expenseDAO(-100)
        );

        dr.recalculate(1);

        assertEquals(-20.0, captured[0], 0.001);
    }

    // ---- getRemainingBalance test ------------------------------------- //

    @Test
    public void getRemainingBalance_delegatesToDAO() {
        DynamicRollover dr = new DynamicRollover(
                cycleDAO(1000, 10), new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int c) { return null; }
            @Override public void updateDailyLimit(int c, double v) {}
        }, expenseDAO(750));

        assertEquals(750.0, dr.getRemainingBalance(1), 0.001);
    }
}