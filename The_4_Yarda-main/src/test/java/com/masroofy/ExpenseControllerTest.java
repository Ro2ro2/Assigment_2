package com.masroofy;

import com.masroofy.controller.ExpenseController;
import com.masroofy.data.CycleDAO;
import com.masroofy.data.DailyLimitDAO;
import com.masroofy.data.ExpenseDAO;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.Category;
import com.masroofy.model.DailyLimit;
import com.masroofy.model.Expense;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ExpenseControllerTest {

    // ---- Stubs -------------------------------------------------------- //

    private static CycleDAO activeCycleDAO() {
        return new CycleDAO() {
            @Override public AllowanceCycle getActiveCycle() {
                return new AllowanceCycle(
                        1, 1000, LocalDate.now(), LocalDate.now().plusDays(30), 700, true
                );
            }
            @Override public int insertCycle(AllowanceCycle c) { return 1; }
            @Override public void deactivateCycle(int id) {}
            @Override public void updateRemainingBalance(int id, double b) {}
        };
    }

    private static CycleDAO noCycleDAO() {
        return new CycleDAO() {
            @Override public AllowanceCycle getActiveCycle() { return null; }
            @Override public int insertCycle(AllowanceCycle c) { return -1; }
            @Override public void deactivateCycle(int id) {}
            @Override public void updateRemainingBalance(int id, double b) {}
        };
    }

    /** Tracks insertExpense calls so tests can verify it was called. */
    private static class TrackingExpenseDAO extends ExpenseDAO {
        int insertCount  = 0;
        int updateCount  = 0;
        int deleteCount  = 0;

        @Override public void insertExpense(Expense e) { insertCount++; }
        @Override public void updateExpense(Expense e) { updateCount++; }
        @Override public void deleteExpense(int id)    { deleteCount++; }
        @Override public double getTotalSpent(int cycleId)       { return 300; }
        @Override public double getRemainingBalance(int cycleId) { return 700; }
        @Override public List<Expense> getExpensesByCycle(int cycleId) {
            List<Expense> list = new ArrayList<>();
            list.add(new Expense(1, cycleId, 200, Category.FOOD, LocalDateTime.now()));
            list.add(new Expense(2, cycleId, 100, Category.TRANSPORT, LocalDateTime.now()));
            return list;
        }
    }

    private static DailyLimitDAO stubDailyLimitDAO() {
        return new DailyLimitDAO() {
            @Override public void insertDailyLimit(DailyLimit l) {}
            @Override public DailyLimit getDailyLimit(int cycleId) {
                return new DailyLimit(1, cycleId, 50.0);
            }
            @Override public void updateDailyLimit(int cycleId, double v) {}
        };
    }

    // ---- addExpense tests -------------------------------------------- //

    @Test
    public void addExpense_validInput_returnsTrue() {
        TrackingExpenseDAO expenseDAO = new TrackingExpenseDAO();
        ExpenseController ctrl = new ExpenseController(
                expenseDAO, activeCycleDAO(), stubDailyLimitDAO()
        );
        assertTrue(ctrl.addExpense(50.0, Category.FOOD));
        assertEquals(1, expenseDAO.insertCount);
    }

    @Test
    public void addExpense_zeroAmount_returnsFalse() {
        TrackingExpenseDAO expenseDAO = new TrackingExpenseDAO();
        ExpenseController ctrl = new ExpenseController(
                expenseDAO, activeCycleDAO(), stubDailyLimitDAO()
        );
        assertFalse(ctrl.addExpense(0, Category.FOOD));
        assertEquals(0, expenseDAO.insertCount);   // nothing written to DB
    }

    @Test
    public void addExpense_negativeAmount_returnsFalse() {
        TrackingExpenseDAO expenseDAO = new TrackingExpenseDAO();
        ExpenseController ctrl = new ExpenseController(
                expenseDAO, activeCycleDAO(), stubDailyLimitDAO()
        );
        assertFalse(ctrl.addExpense(-30, Category.TRANSPORT));
    }

    @Test
    public void addExpense_nullCategory_returnsFalse() {
        TrackingExpenseDAO expenseDAO = new TrackingExpenseDAO();
        ExpenseController ctrl = new ExpenseController(
                expenseDAO, activeCycleDAO(), stubDailyLimitDAO()
        );
        assertFalse(ctrl.addExpense(50, null));
    }

    @Test
    public void addExpense_noActiveCycle_returnsFalse() {
        ExpenseController ctrl = new ExpenseController(
                new TrackingExpenseDAO(), noCycleDAO(), stubDailyLimitDAO()
        );
        assertFalse(ctrl.addExpense(50, Category.FOOD));
    }

    // ---- Observer notification test ---------------------------------- //

    @Test
    public void addExpense_notifiesObserver() {
        boolean[] called = {false};
        ExpenseController ctrl = new ExpenseController(
                new TrackingExpenseDAO(), activeCycleDAO(), stubDailyLimitDAO()
        );
        ctrl.addObserver(() -> called[0] = true);
        ctrl.addExpense(40, Category.ENTERTAINMENT);
        assertTrue("Observer should have been notified", called[0]);
    }

    // ---- deleteExpense tests ----------------------------------------- //

    @Test
    public void deleteExpense_withActiveCycle_callsDAO() {
        TrackingExpenseDAO expenseDAO = new TrackingExpenseDAO();
        ExpenseController ctrl = new ExpenseController(
                expenseDAO, activeCycleDAO(), stubDailyLimitDAO()
        );
        assertTrue(ctrl.deleteExpense(1));
        assertEquals(1, expenseDAO.deleteCount);
    }

    @Test
    public void deleteExpense_noActiveCycle_returnsFalse() {
        ExpenseController ctrl = new ExpenseController(
                new TrackingExpenseDAO(), noCycleDAO(), stubDailyLimitDAO()
        );
        assertFalse(ctrl.deleteExpense(1));
    }

    // ---- loadSpendingInsights tests ---------------------------------- //

    @Test
    public void loadSpendingInsights_twoCategories_sumTo100() {
        ExpenseController ctrl = new ExpenseController(
                new TrackingExpenseDAO(), activeCycleDAO(), stubDailyLimitDAO()
        );
        Map<Category, Double> insights = ctrl.loadSpendingInsights();
        assertFalse(insights.isEmpty());

        double sum = insights.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(100.0, sum, 0.001);   // percentages must add up to 100
    }

    @Test
    public void loadSpendingInsights_noActiveCycle_returnsEmptyMap() {
        ExpenseController ctrl = new ExpenseController(
                new TrackingExpenseDAO(), noCycleDAO(), stubDailyLimitDAO()
        );
        assertTrue(ctrl.loadSpendingInsights().isEmpty());
    }
}