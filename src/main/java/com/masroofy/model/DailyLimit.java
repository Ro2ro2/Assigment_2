package com.masroofy.model;

public class DailyLimit {
    private int id;
    private int cycleId;
    private double value;

    public DailyLimit(int cycleId, double value) {
        this.cycleId = cycleId;
        this.value   = value;
    }

    public DailyLimit(int id, int cycleId, double value) {
        this.id      = id;
        this.cycleId = cycleId;
        this.value   = value;
    }

    public int getId()      { return id; }
    public int getCycleId() { return cycleId; }
    public double getValue(){ return value; }
    public void setValue(double value) { this.value = value; }
}