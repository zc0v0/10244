package com.game.logistics.model;

public class Product {
    private String id;
    private String name;
    private String category;
    private double basePrice;
    private double baseDemand;
    private double shelfLife;
    private double valuePerUnit;
    private double volumePerUnit;
    private double riskFactor;

    public Product(String id, String name, String category, double basePrice) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.basePrice = basePrice;
        this.baseDemand = 100 + Math.random() * 900;
        this.shelfLife = 30 + Math.random() * 90;
        this.valuePerUnit = basePrice;
        this.volumePerUnit = 1 + Math.random() * 5;
        this.riskFactor = 0.1 + Math.random() * 0.3;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getBasePrice() { return basePrice; }
    public void setBasePrice(double basePrice) { this.basePrice = basePrice; }
    public double getBaseDemand() { return baseDemand; }
    public void setBaseDemand(double baseDemand) { this.baseDemand = baseDemand; }
    public double getShelfLife() { return shelfLife; }
    public void setShelfLife(double shelfLife) { this.shelfLife = shelfLife; }
    public double getValuePerUnit() { return valuePerUnit; }
    public void setValuePerUnit(double valuePerUnit) { this.valuePerUnit = valuePerUnit; }
    public double getVolumePerUnit() { return volumePerUnit; }
    public void setVolumePerUnit(double volumePerUnit) { this.volumePerUnit = volumePerUnit; }
    public double getRiskFactor() { return riskFactor; }
    public void setRiskFactor(double riskFactor) { this.riskFactor = riskFactor; }

    @Override
    public String toString() {
        return name;
    }
}
