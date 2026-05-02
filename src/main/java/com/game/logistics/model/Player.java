package com.game.logistics.model;

import java.util.ArrayList;
import java.util.List;

public class Player {
    private String companyName;
    private double cash;
    private double totalAssets;
    private double totalLiabilities;
    private List<Warehouse> ownedWarehouses;
    private List<Route> operatedRoutes;
    private List<Shipment> activeShipments;
    private List<Shipment> completedShipments;
    private double reputation;
    private int day;
    private double exchangeRate;
    private List<FinancialTransaction> transactions;

    public Player(String companyName, double initialCash) {
        this.companyName = companyName;
        this.cash = initialCash;
        this.totalAssets = initialCash;
        this.totalLiabilities = 0;
        this.ownedWarehouses = new ArrayList<>();
        this.operatedRoutes = new ArrayList<>();
        this.activeShipments = new ArrayList<>();
        this.completedShipments = new ArrayList<>();
        this.reputation = 100.0;
        this.day = 1;
        this.exchangeRate = 1.0;
        this.transactions = new ArrayList<>();
    }

    public boolean canAfford(double amount) {
        return cash >= amount;
    }

    public void addCash(double amount) {
        this.cash += amount;
        recordTransaction("Income", amount);
        updateAssets();
    }

    public void deductCash(double amount) {
        this.cash -= amount;
        recordTransaction("Expense", -amount);
        updateAssets();
    }

    private void recordTransaction(String type, double amount) {
        transactions.add(new FinancialTransaction(day, type, amount, cash));
    }

    private void updateAssets() {
        totalAssets = cash;
        for (Warehouse warehouse : ownedWarehouses) {
            totalAssets += warehouse.getCapacity() * 100;
        }
    }

    public void incrementDay() {
        day++;
        for (Shipment shipment : activeShipments) {
            shipment.incrementDaysInTransit();
        }
    }

    public boolean isBankrupt() {
        return cash < 0;
    }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public double getCash() { return cash; }
    public void setCash(double cash) { this.cash = cash; }
    public double getTotalAssets() { return totalAssets; }
    public double getTotalLiabilities() { return totalLiabilities; }
    public List<Warehouse> getOwnedWarehouses() { return ownedWarehouses; }
    public void addWarehouse(Warehouse warehouse) { ownedWarehouses.add(warehouse); updateAssets(); }
    public List<Route> getOperatedRoutes() { return operatedRoutes; }
    public void addRoute(Route route) { operatedRoutes.add(route); }
    public List<Shipment> getActiveShipments() { return activeShipments; }
    public void addActiveShipment(Shipment shipment) { activeShipments.add(shipment); }
    public void removeActiveShipment(Shipment shipment) { 
        activeShipments.remove(shipment); 
        completedShipments.add(shipment);
    }
    public List<Shipment> getCompletedShipments() { return completedShipments; }
    public double getReputation() { return reputation; }
    public void setReputation(double reputation) { this.reputation = Math.max(0, Math.min(100, reputation)); }
    public int getDay() { return day; }
    public double getExchangeRate() { return exchangeRate; }
    public void setExchangeRate(double exchangeRate) { this.exchangeRate = exchangeRate; }
    public List<FinancialTransaction> getTransactions() { return transactions; }
    public double getNetWorth() { return totalAssets - totalLiabilities; }
}
