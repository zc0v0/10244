package com.game.logistics.model;

public class Cargo {
    private String id;
    private Product product;
    private double quantity;
    private double daysInStorage;
    private Warehouse originWarehouse;
    private Port originPort;
    private Port destinationPort;
    private Warehouse destinationWarehouse;
    private ShipmentPriority priority;

    public enum ShipmentPriority {
        LOW, NORMAL, HIGH, URGENT
    }

    public Cargo(String id, Product product, double quantity) {
        this.id = id;
        this.product = product;
        this.quantity = quantity;
        this.daysInStorage = 0;
        this.priority = ShipmentPriority.NORMAL;
    }

    public boolean isExpired() {
        return daysInStorage > product.getShelfLife();
    }

    public double getDepreciationRate() {
        if (daysInStorage <= product.getShelfLife() * 0.3) {
            return 0.0;
        } else if (daysInStorage <= product.getShelfLife() * 0.7) {
            return 0.1 * (daysInStorage / product.getShelfLife());
        } else {
            return 0.3 * (daysInStorage / product.getShelfLife());
        }
    }

    public double getCurrentValue() {
        return product.getValuePerUnit() * quantity * (1 - getDepreciationRate());
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public double getDaysInStorage() { return daysInStorage; }
    public void setDaysInStorage(double daysInStorage) { this.daysInStorage = daysInStorage; }
    public void incrementStorageDays() { this.daysInStorage++; }
    public Warehouse getOriginWarehouse() { return originWarehouse; }
    public void setOriginWarehouse(Warehouse originWarehouse) { this.originWarehouse = originWarehouse; }
    public Port getOriginPort() { return originPort; }
    public void setOriginPort(Port originPort) { this.originPort = originPort; }
    public Port getDestinationPort() { return destinationPort; }
    public void setDestinationPort(Port destinationPort) { this.destinationPort = destinationPort; }
    public Warehouse getDestinationWarehouse() { return destinationWarehouse; }
    public void setDestinationWarehouse(Warehouse destinationWarehouse) { this.destinationWarehouse = destinationWarehouse; }
    public ShipmentPriority getPriority() { return priority; }
    public void setPriority(ShipmentPriority priority) { this.priority = priority; }
}
