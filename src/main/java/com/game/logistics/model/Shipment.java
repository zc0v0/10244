package com.game.logistics.model;

import java.util.ArrayList;
import java.util.List;

public class Shipment {
    private String id;
    private Cargo cargo;
    private Route route;
    private List<Port> currentPath;
    private int currentPathIndex;
    private double daysInTransit;
    private ShipmentStatus status;
    private double totalCost;
    private Port currentLocation;

    public enum ShipmentStatus {
        PENDING, IN_TRANSIT, AT_PORT, DELIVERED, DELAYED, CANCELLED
    }

    public Shipment(String id, Cargo cargo, Route route) {
        this.id = id;
        this.cargo = cargo;
        this.route = route;
        this.currentPath = new ArrayList<>();
        currentPath.add(route.getOrigin());
        currentPath.addAll(route.getIntermediatePorts());
        currentPath.add(route.getDestination());
        this.currentPathIndex = 0;
        this.daysInTransit = 0;
        this.status = ShipmentStatus.PENDING;
        this.totalCost = route.getTotalCost();
        this.currentLocation = route.getOrigin();
    }

    public void moveToNextPort() {
        if (currentPathIndex < currentPath.size() - 1) {
            currentPathIndex++;
            currentLocation = currentPath.get(currentPathIndex);
            if (currentPathIndex == currentPath.size() - 1) {
                status = ShipmentStatus.DELIVERED;
            } else {
                status = ShipmentStatus.AT_PORT;
            }
        }
    }

    public Port getNextPort() {
        if (currentPathIndex < currentPath.size() - 1) {
            return currentPath.get(currentPathIndex + 1);
        }
        return null;
    }

    public double getRemainingDistance() {
        Port current = currentLocation;
        double distance = 0;
        for (int i = currentPathIndex; i < currentPath.size() - 1; i++) {
            distance += current.getDistance(currentPath.get(i + 1));
            current = currentPath.get(i + 1);
        }
        return distance;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Cargo getCargo() { return cargo; }
    public void setCargo(Cargo cargo) { this.cargo = cargo; }
    public Route getRoute() { return route; }
    public void setRoute(Route route) { this.route = route; }
    public List<Port> getCurrentPath() { return currentPath; }
    public void setCurrentPath(List<Port> currentPath) { this.currentPath = currentPath; }
    public int getCurrentPathIndex() { return currentPathIndex; }
    public void setCurrentPathIndex(int currentPathIndex) { this.currentPathIndex = currentPathIndex; }
    public double getDaysInTransit() { return daysInTransit; }
    public void setDaysInTransit(double daysInTransit) { this.daysInTransit = daysInTransit; }
    public void incrementDaysInTransit() { this.daysInTransit++; }
    public ShipmentStatus getStatus() { return status; }
    public void setStatus(ShipmentStatus status) { this.status = status; }
    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
    public Port getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(Port currentLocation) { this.currentLocation = currentLocation; }
}
