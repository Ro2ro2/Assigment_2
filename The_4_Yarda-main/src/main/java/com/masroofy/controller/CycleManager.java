package com.masroofy.controller;

import com.masroofy.data.CycleDAO;
import com.masroofy.data.DailyLimitDAO;
import com.masroofy.data.ExpenseDAO;
import com.masroofy.model.AllowanceCycle;
import com.masroofy.model.DailyLimit;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

//US 1,11

public class CycleManager {
    private final CycleDAO    cycleDAO;
    private final DailyLimitDAO dailyLimitDAO;
    private final ExpenseDAO expenseDAO;

    public CycleManager(CycleDAO cycleDAO, DailyLimitDAO dailyLimitDAO, ExpenseDAO expenseDAO) {
        this.cycleDAO      = cycleDAO;
        this.dailyLimitDAO = dailyLimitDAO;

        this.expenseDAO = expenseDAO;
    }
    public boolean hasActiveCycle() {
        return cycleDAO.getActiveCycle() != null;
    }
    public int createCycle(double amount, LocalDate startDate, LocalDate endDate){
        if(amount<=0)
            return -1;
        if(!endDate.isAfter(startDate))
            return -1;
        AllowanceCycle cycle=new AllowanceCycle(amount, startDate , endDate, amount);
        int cycleid= cycleDAO.insertCycle(cycle);
        if(cycleid==-1)
            return -1;
        long totalDays= ChronoUnit.DAYS.between(startDate,endDate); //calculates the days of the cycle
        if(totalDays==0)
            totalDays=1;
        double intialLimit=amount/totalDays; //calculate the limit
        DailyLimit limit= new DailyLimit(cycleid, intialLimit);
        dailyLimitDAO.insertDailyLimit(limit);
        return cycleid;
    }
    //resets the cycle
    public boolean resetCycle() {
        AllowanceCycle active = cycleDAO.getActiveCycle();
        if (active == null)
            return false;
        expenseDAO.deleteExpensesByCycle(active.getId());
        cycleDAO.deactivateCycle(active.getId());
        return true;
    }
    //calculates the remaining days of the cycle
    public long getRemainingDays(LocalDate endDate, LocalDate today) {
        long days = ChronoUnit.DAYS.between(today, endDate);
        return Math.max(1, days);
    }
    public AllowanceCycle getActiveCycle() {
        return cycleDAO.getActiveCycle();
    }

}