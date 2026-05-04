package com.masroofy.model;

import java.time.LocalDate;

public class AllowanceCycle {
    private int id;
    private double amount;
    private LocalDate startDate;
    private LocalDate endDate;
    private double remainingBalance;
    private boolean isActive;

    // Constructor for creating a new cycle
    public AllowanceCycle(double amount, LocalDate startDate,
                          LocalDate endDate, double remainingBalance) {
        this.amount           = amount;
        this.startDate        = startDate;
        this.endDate          = endDate;
        this.remainingBalance = remainingBalance;
        this.isActive         = true;
    }

    // Constructor for reading back from DB
    public AllowanceCycle(int id, double amount, LocalDate startDate,
                          LocalDate endDate, double remainingBalance, boolean isActive) {
        this.id               = id;
        this.amount           = amount;
        this.startDate        = startDate;
        this.endDate          = endDate;
        this.remainingBalance = remainingBalance;
        this.isActive         = isActive;
    }

    public int getId()                   { return id; }
    public double getAmount()            { return amount; }
    public LocalDate getStartDate()      { return startDate; }
    public LocalDate getEndDate()        { return endDate; }
    public double getRemainingBalance()  { return remainingBalance; }
    public boolean isActive()            { return isActive; }

    public void setRemainingBalance(double v) { this.remainingBalance = v; }
    public void setActive(boolean active)     { this.isActive = active; }
}