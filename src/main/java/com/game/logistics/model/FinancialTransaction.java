package com.game.logistics.model;

public class FinancialTransaction {
    private int day;
    private String type;
    private double amount;
    private double balance;

    public FinancialTransaction(int day, String type, double amount, double balance) {
        this.day = day;
        this.type = type;
        this.amount = amount;
        this.balance = balance;
    }

    public int getDay() { return day; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalance() { return balance; }
}
