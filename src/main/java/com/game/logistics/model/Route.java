package com.game.logistics.model;

import java.util.ArrayList;
import java.util.List;

public class Route {
    private String id;
    private String name;
    private Port origin;
    private Port destination;
    private double baseDistance;
    private double baseDuration;
    private double baseCostPerContainer;
    private double currentCostMultiplier;
    private List<Port> intermediatePorts;
    private boolean weatherDisrupted;
    private double weatherMultiplier;

    public Route(String id, String name, Port origin, Port destination) {
        this.id = id;
        this.name = name;
        this.origin = origin;
        this.destination = destination;
        this.baseDistance = origin.getDistance(destination);
        this.baseDuration = calculateBaseDuration();
        this.baseCostPerContainer = calculateBaseCost();
        this.currentCostMultiplier = 1.0;
        this.intermediatePorts = new ArrayList<>();
        this.weatherDisrupted = false;
        this.weatherMultiplier = 1.0;
    }

    public double calculateBaseDuration() {
        double averageSpeed = 15;
        return baseDistance / averageSpeed;
    }

    private double calculateBaseCost() {
        double fuelCost = baseDistance * 2.5;
        double portFee = 300;
        double laborCost = 200;
        return fuelCost + portFee + laborCost;
    }

    public double getTotalCost() {
        return baseCostPerContainer * currentCostMultiplier * weatherMultiplier;
    }

    public double getTotalDuration() {
        double duration = baseDuration;
        for (Port intermediate : intermediatePorts) {
            duration += 1.5;
        }
        if (weatherDisrupted) {
            duration *= 1.5;
        }
        return duration;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Port getOrigin() { return origin; }
    public void setOrigin(Port origin) { this.origin = origin; }
    public Port getDestination() { return destination; }
    public void setDestination(Port destination) { this.destination = destination; }
    public double getBaseDistance() { return baseDistance; }
    public void setBaseDistance(double baseDistance) { this.baseDistance = baseDistance; }
    public double getBaseDuration() { return baseDuration; }
    public void setBaseDuration(double baseDuration) { this.baseDuration = baseDuration; }
    public double getBaseCostPerContainer() { return baseCostPerContainer; }
    public void setBaseCostPerContainer(double baseCostPerContainer) { this.baseCostPerContainer = baseCostPerContainer; }
    public double getCurrentCostMultiplier() { return currentCostMultiplier; }
    public void setCurrentCostMultiplier(double currentCostMultiplier) { this.currentCostMultiplier = currentCostMultiplier; }
    public List<Port> getIntermediatePorts() { return intermediatePorts; }
    public void addIntermediatePort(Port port) { intermediatePorts.add(port); }
    public boolean isWeatherDisrupted() { return weatherDisrupted; }
    public void setWeatherDisrupted(boolean weatherDisrupted) { this.weatherDisrupted = weatherDisrupted; }
    public double getWeatherMultiplier() { return weatherMultiplier; }
    public void setWeatherMultiplier(double weatherMultiplier) { this.weatherMultiplier = weatherMultiplier; }

    @Override
    public String toString() {
        return origin.getName() + " -> " + destination.getName();
    }
}
