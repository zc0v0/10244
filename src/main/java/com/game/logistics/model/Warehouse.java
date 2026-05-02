package com.game.logistics.model;

import java.util.HashMap;
import java.util.Map;

public class Warehouse {
    private String id;
    private String name;
    private Port port;
    private double capacity;
    private double currentUsage;
    private double storageCostPerDay;
    private Map<Product, Double> inventory;
    private double x;
    private double y;

    public Warehouse(String id, String name, Port port, double capacity) {
        this.id = id;
        this.name = name;
        this.port = port;
        this.capacity = capacity;
        this.currentUsage = 0;
        this.storageCostPerDay = 50 + Math.random() * 100;
        this.inventory = new HashMap<>();
        this.x = port.getX() + (Math.random() - 0.5) * 2;
        this.y = port.getY() + (Math.random() - 0.5) * 2;
    }

    public boolean addProduct(Product product, double quantity) {
        if (currentUsage + quantity > capacity) {
            return false;
        }
        inventory.put(product, inventory.getOrDefault(product, 0.0) + quantity);
        currentUsage += quantity;
        return true;
    }

    public boolean removeProduct(Product product, double quantity) {
        double current = inventory.getOrDefault(product, 0.0);
        if (current < quantity) {
            return false;
        }
        if (current == quantity) {
            inventory.remove(product);
        } else {
            inventory.put(product, current - quantity);
        }
        currentUsage -= quantity;
        return true;
    }

    public double getProductQuantity(Product product) {
        return inventory.getOrDefault(product, 0.0);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Port getPort() { return port; }
    public void setPort(Port port) { this.port = port; }
    public double getCapacity() { return capacity; }
    public void setCapacity(double capacity) { this.capacity = capacity; }
    public double getCurrentUsage() { return currentUsage; }
    public double getStorageCostPerDay() { return storageCostPerDay; }
    public void setStorageCostPerDay(double storageCostPerDay) { this.storageCostPerDay = storageCostPerDay; }
    public Map<Product, Double> getInventory() { return inventory; }
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }
    public double getY() { return y; }
    public void setY(double y) { this.y = y; }
    public double getAvailableCapacity() { return capacity - currentUsage; }

    @Override
    public String toString() {
        return name + " (" + port.getName() + ")";
    }
}
