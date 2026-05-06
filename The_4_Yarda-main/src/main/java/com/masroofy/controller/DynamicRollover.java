package com.masroofy.controller;

import com.masroofy.data.CycleDAO;
import com.masroofy.data.DailyLimitDAO;
import com.masroofy.data.ExpenseDAO;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.DailyLimit;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

//US 3, 5

public class DynamicRollover {
    private final CycleDAO      cycleDAO;
    private final DailyLimitDAO dailyLimitDAO;
    private final ExpenseDAO    expenseDAO;
    public DynamicRollover(CycleDAO cycleDAO, DailyLimitDAO dailyLimitDAO, ExpenseDAO expenseDAO) {
        this.cycleDAO      = cycleDAO;
        this.dailyLimitDAO = dailyLimitDAO;
        this.expenseDAO    = expenseDAO;
    }

    public boolean isNewDay(LocalDate lastLogin, LocalDate today) {
        if (lastLogin == null)
            return false;
        return !lastLogin.isEqual(today);
    }

    public DailyLimit loadCurrentLimit(LocalDate lastLoginDate) {
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null)
            return null;
        if (isNewDay(lastLoginDate, LocalDate.now())) {
            recalculate(cycle.getId());
        }
        return dailyLimitDAO.getDailyLimit(cycle.getId());
    }

    //Remaining balance = cycle total amount − total spent so far
    public double getRemainingBalance(int cycleId) {
        return expenseDAO.getRemainingBalance(cycleId);
    }

    public long getRemainingDays(LocalDate endDate, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, endDate);
        return Math.max(1, days);
    }

    public void recalculate(int cycleId) {
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        if (cycle == null)
            return;
        double remaining = getRemainingBalance(cycleId);
        long   days= getRemainingDays(cycle.getEndDate(), LocalDate.now());
        double newValue  = remaining / days;        // days is always >= 1
        dailyLimitDAO.updateDailyLimit(cycleId, newValue);
        cycleDAO.updateRemainingBalance(cycleId, remaining);
    }
}
