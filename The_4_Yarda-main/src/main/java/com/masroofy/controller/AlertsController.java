package com.masroofy.controller;


import com.masroofy.alert.Alert100;
import com.masroofy.alert.Alert80;
import com.masroofy.data.CycleDAO;
import com.masroofy.data.ExpenseDAO;
import com.masroofy.model.AllowanceCycle;

import java.util.ArrayList;
import java.util.List;

public class AlertsController {
    private final ExpenseDAO expenseDAO;
    private final CycleDAO   cycleDAO;

    private final Alert80  alert80  = new Alert80();
    private final Alert100 alert100 = new Alert100();

    public AlertsController(ExpenseDAO expenseDAO, CycleDAO cycleDAO) {
        this.expenseDAO = expenseDAO;
        this.cycleDAO   = cycleDAO;
    }
    double getTotalSpent(int cycleId) {
        return expenseDAO.getTotalSpent(cycleId);
    }

    double getTotalAllowance(int cycleId) {
        AllowanceCycle cycle = cycleDAO.getActiveCycle();
        return (cycle != null) ? cycle.getAmount() : 0;
    }

    double calculatePercentage(double spent, double total) {
        if (total <= 0) return 0;
        return (spent / total) * 100.0;
    }
    public void checkThreshold(int cycleId) {
        double spent      = getTotalSpent(cycleId);
        double allowance  = getTotalAllowance(cycleId);
        double percentage = calculatePercentage(spent, allowance);

        alert80.check(percentage);
        alert100.check(percentage);
    }
}
