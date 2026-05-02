package com.game.logistics.model;

import java.util.ArrayList;
import java.util.List;

public class Port {
    private String id;
    private String name;
    private String country;
    private double x;
    private double y;
    private double handlingCost;
    private double efficiency;
    private boolean onStrike;
    private List<Warehouse> connectedWarehouses;

    public Port(String id, String name, String country, double x, double y) {
        this.id = id;
        this.name = name;
        this.country = country;
        this.x = x;
        this.y = y;
        this.handlingCost = 500 + Math.random() * 500;
        this.efficiency = 0.8 + Math.random() * 0.2;
        this.onStrike = false;
        this.connectedWarehouses = new ArrayList<>();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getHandlingCost() { return handlingCost; }
    public void setHandlingCost(double handlingCost) { this.handlingCost = handlingCost; }
    public double getEfficiency() { return onStrike ? efficiency * 0.3 : efficiency; }
    public void setEfficiency(double efficiency) { this.efficiency = efficiency; }
    public boolean isOnStrike() { return onStrike; }
    public void setOnStrike(boolean onStrike) { this.onStrike = onStrike; }
    public List<Warehouse> getConnectedWarehouses() { return connectedWarehouses; }
    public void addWarehouse(Warehouse warehouse) { connectedWarehouses.add(warehouse); }

    public double getDistance(Port other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2) + Math.pow(this.y - other.y, 2));
    }

    @Override
    public String toString() {
        return name + " (" + country + ")";
    }
}
