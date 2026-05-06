package com.masroofy.controller;
import com.masroofy.data.CycleDAO;
import com.masroofy.data.DailyLimitDAO;
import com.masroofy.data.ExpenseDAO;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.Category;
import com.masroofy.model.Expense;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
//US 2,8,4,7

public class ExpenseController {

    public interface Observer {       //should appear after any expense action
        void onExpensesChanged();
    }
    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o)    {
        observers.add(o);
    }
    public void removeObserver(Observer o) {
        observers.remove(o);
    }
    private void notifyObservers() {
        for (Observer o : observers) o.onExpensesChanged();
    }

    private final ExpenseDAO expenseDAO;
    private final CycleDAO   cycleDAO;
    private final DynamicRollover rollover;
    private final AlertsController alertsController;

    public ExpenseController(ExpenseDAO expenseDAO, CycleDAO cycleDAO, DailyLimitDAO dailyLimitDAO) {
        this.expenseDAO= expenseDAO;
        this.cycleDAO= cycleDAO;
        this.rollover= new DynamicRollover(cycleDAO, dailyLimitDAO, expenseDAO);
        this.alertsController = new AlertsController(expenseDAO, cycleDAO);
    }

    public boolean addExpense(double amount, Category category) {
        if (amount <= 0 || category == null) return false;
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null)
            return false;             // no active cycle
        Expense expense = new Expense(cycle.getId(), amount, category, LocalDateTime.now());
        expenseDAO.insertExpense(expense);
        rollover.recalculate(cycle.getId());    //Recalculate daily limit after any action
        alertsController.checkThreshold(cycle.getId());     // Check alert thresholds
        notifyObservers();
        return true;
    }

    public boolean editExpense(int expenseId, double newAmount, Category newCategory) {
        if (newAmount <= 0 || newCategory == null)
            return false;
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null)
            return false;
        Expense updated = new Expense(expenseId, cycle.getId(), newAmount, newCategory, LocalDateTime.now());
        expenseDAO.updateExpense(updated);
        rollover.recalculate(cycle.getId());
        alertsController.checkThreshold(cycle.getId());
        notifyObservers();
        return true;
    }

    public boolean deleteExpense(int expenseId) {
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null)
            return false;
        expenseDAO.deleteExpense(expenseId);
        rollover.recalculate(cycle.getId());
        alertsController.checkThreshold(cycle.getId());
        notifyObservers();
        return true;
    }
    // loading the data for the pie chart
    public Map<Category, Double> loadSpendingInsights() {
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null) return new EnumMap<>(Category.class);
        List<Expense> expenses = expenseDAO.getExpensesByCycle(cycle.getId());
        if (expenses.isEmpty()) return new EnumMap<>(Category.class);
        Map<Category, Double> totals = new EnumMap<>(Category.class);   //totals per piechart
        double grandTotal = 0;
        for (Expense e : expenses) {
            totals.merge(e.getCategory(), e.getAmount(), Double::sum);
            grandTotal += e.getAmount();
        }
        Map<Category, Double> percentages = new EnumMap<>(Category.class);  //making it percentage
        for (Map.Entry<Category, Double> entry : totals.entrySet()) {
            percentages.put(entry.getKey(), (entry.getValue() / grandTotal) * 100.0);
        }
        return percentages;
    }
    //retrieve history if transactionsss
    public List<Expense> loadHistory() {
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null) return new ArrayList<>();
        return expenseDAO.getExpensesByCycle(cycle.getId());
    }
}

