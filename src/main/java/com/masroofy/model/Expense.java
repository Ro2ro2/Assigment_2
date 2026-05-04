package com.masroofy.model;

import java.time.LocalDateTime;

public class Expense {
    private int id;
    private int cycleId;
    private double amount;
    private Category category;
    private LocalDateTime timestamp;

    // Constructor for creating a new expense (id assigned by DB)
    public Expense(int cycleId, double amount, Category category, LocalDateTime timestamp) {
        this.cycleId   = cycleId;
        this.amount    = amount;
        this.category  = category;
        this.timestamp = timestamp;
    }

    // Constructor for reading back from DB (id known)
    public Expense(int id, int cycleId, double amount, Category category, LocalDateTime timestamp) {
        this.id        = id;
        this.cycleId   = cycleId;
        this.amount    = amount;
        this.category  = category;
        this.timestamp = timestamp;
    }

    public int getId()                 { return id; }
    public int getCycleId()            { return cycleId; }
    public double getAmount()          { return amount; }
    public Category getCategory()      { return category; }
    public LocalDateTime getTimestamp(){ return timestamp; }

    public void setAmount(double amount)      { this.amount = amount; }
    public void setCategory(Category category){ this.category = category; }
}