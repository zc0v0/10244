package com.game.logistics.event;

import com.game.logistics.model.*;
import java.util.*;

public abstract class GameEvent {
    protected String id;
    protected String name;
    protected String description;
    protected int durationDays;
    protected int daysRemaining;
    protected double severity;
    protected boolean active;
    protected Date startTime;
    protected EventType eventType;

    public enum EventType {
        EXTREME_WEATHER,
        PORT_STRIKE,
        EXCHANGE_RATE_CRASH,
        FUEL_CRISIS,
        MARKET_BOOM,
        PIRATE_ATTACK
    }

    public GameEvent(String id, String name, String description, int durationDays, double severity, EventType eventType) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.durationDays = durationDays;
        this.daysRemaining = durationDays;
        this.severity = severity;
        this.active = false;
        this.eventType = eventType;
    }

    public void start() {
        this.active = true;
        this.startTime = new Date();
    }

    public void end() {
        this.active = false;
    }

    public void passDay() {
        if (active && daysRemaining > 0) {
            daysRemaining--;
            if (daysRemaining <= 0) {
                end();
            }
        }
    }

    public abstract void applyEffect(GameEventContext context);
    public abstract void removeEffect(GameEventContext context);

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getDurationDays() { return durationDays; }
    public int getDaysRemaining() { return daysRemaining; }
    public double getSeverity() { return severity; }
    public boolean isActive() { return active; }
    public Date getStartTime() { return startTime; }
    public EventType getEventType() { return eventType; }
}
