
package com.lifesync.model;

public class MonthlyBudget {

    private int id;
    private String yearMonth;
    private double amount;

    public MonthlyBudget(int id, String yearMonth, double amount) {
        this.id = id;
        this.yearMonth = yearMonth;
        this.amount = amount;
    }

    public MonthlyBudget(String yearMonth, double amount) {
        this(0, yearMonth, amount);
    }

    public int getId() {
        return id;
    }

    public String getYearMonth() {
        return yearMonth;
    }

    public double getAmount() {
        return amount;
    }
}
