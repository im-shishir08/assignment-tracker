
package com.lifesync.model;

public class Transaction {

    private int id;
    private String transactionType;
    private double amount;
    private String category;
    private String transactionDate;
    private String description;

    public Transaction(int id, String transactionType, double amount,
                       String category, String transactionDate,
                       String description) {
        this.id = id;
        this.transactionType = transactionType;
        this.amount = amount;
        this.category = category;
        this.transactionDate = transactionDate;
        this.description = description;
    }

    public Transaction(String transactionType, double amount,
                       String category, String transactionDate,
                       String description) {
        this(0, transactionType, amount, category,
             transactionDate, description);
    }

    public int getId() {
        return id;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public String getDescription() {
        return description;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTransactionDate(String transactionDate) {
        this.transactionDate = transactionDate;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
