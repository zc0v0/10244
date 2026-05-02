package com.game.logistics.event;

import com.game.logistics.model.*;
import com.game.logistics.system.*;
import java.util.*;

public class EventSystem {
    private List<GameEvent> activeEvents;
    private List<GameEvent> pendingEvents;
    private Random random;
    private GameEventContext context;
    private double baseEventProbability;
    private List<GameEvent> eventHistory;

    public EventSystem() {
        this.activeEvents = new ArrayList<>();
        this.pendingEvents = new ArrayList<>();
        this.random = new Random();
        this.baseEventProbability = 0.15;
        this.eventHistory = new ArrayList<>();
    }

    public void initialize(LogisticsSystem logisticsSystem, DynamicPricingSystem pricingSystem,
                           RiskSystem riskSystem, Player player) {
        this.context = new GameEventContext(logisticsSystem, pricingSystem, riskSystem, player);
    }

    public void processDay(int day) {
        for (Iterator<GameEvent> it = activeEvents.iterator(); it.hasNext();) {
            GameEvent event = it.next();
            event.passDay();
            if (!event.isActive()) {
                event.removeEffect(context);
                it.remove();
            }
        }

        double probability = baseEventProbability + (day / 100.0) * 0.1;
        if (random.nextDouble() < probability) {
            triggerRandomEvent(day);
        }

        for (Iterator<GameEvent> it = pendingEvents.iterator(); it.hasNext();) {
            GameEvent event = it.next();
            event.start();
            event.applyEffect(context);
            activeEvents.add(event);
            eventHistory.add(event);
            it.remove();
        }
    }

    private void triggerRandomEvent(int day) {
        GameEvent.EventType eventType = getRandomEventType();
        GameEvent event = createEvent(eventType, day);
        if (event != null) {
            pendingEvents.add(event);
        }
    }

    private GameEvent.EventType getRandomEventType() {
        double r = random.nextDouble();
        if (r < 0.35) return GameEvent.EventType.EXTREME_WEATHER;
        if (r < 0.60) return GameEvent.EventType.PORT_STRIKE;
        if (r < 0.80) return GameEvent.EventType.EXCHANGE_RATE_CRASH;
        if (r < 0.92) return GameEvent.EventType.FUEL_CRISIS;
        return GameEvent.EventType.PIRATE_ATTACK;
    }

    private GameEvent createEvent(GameEvent.EventType type, int day) {
        LogisticsSystem logistics = context.getLogisticsSystem();
        List<Port> allPorts = logistics.getAllPorts();
        List<Route> allRoutes = logistics.getAllRoutes();

        if (allPorts.isEmpty() || allRoutes.isEmpty()) {
            return null;
        }

        double severity = 0.3 + random.nextDouble() * 0.6;
        int duration = 3 + random.nextInt(7);
        String eventId = "EVENT-" + day + "-" + UUID.randomUUID().toString().substring(0, 6);

        switch (type) {
            case EXTREME_WEATHER:
                List<Route> affectedRoutes = new ArrayList<>();
                List<Port> affectedPorts = new ArrayList<>();
                
                int routeCount = 1 + random.nextInt(3);
                for (int i = 0; i < routeCount && !allRoutes.isEmpty(); i++) {
                    Route route = allRoutes.get(random.nextInt(allRoutes.size()));
                    affectedRoutes.add(route);
                    if (!affectedPorts.contains(route.getOrigin())) {
                        affectedPorts.add(route.getOrigin());
                    }
                    if (!affectedPorts.contains(route.getDestination())) {
                        affectedPorts.add(route.getDestination());
                    }
                }
                
                return new ExtremeWeatherEvent(
                    eventId,
                    "极端天气警报",
                    "多个航线遭遇强台风/暴风雨影响，运输时间和成本增加",
                    duration,
                    severity,
                    affectedRoutes,
                    affectedPorts
                );

            case PORT_STRIKE:
                Port randomPort = allPorts.get(random.nextInt(allPorts.size()));
                return new PortStrikeEvent(
                    eventId,
                    "港口工人罢工",
                    randomPort.getName() + " 港口工人宣布罢工，作业效率大幅下降",
                    duration,
                    severity,
                    randomPort
                );

            case EXCHANGE_RATE_CRASH:
                return new ExchangeRateCrashEvent(
                    eventId,
                    "汇率暴跌",
                    "全球金融市场波动，本币汇率大幅下跌",
                    duration + 3,
                    severity + 0.2,
                    "USD"
                );

            default:
                return createGenericEvent(eventId, type, severity, duration);
        }
    }

    private GameEvent createGenericEvent(String eventId, GameEvent.EventType type, 
                                          double severity, int duration) {
        return new GameEvent(eventId, "未知事件", "未定义的游戏事件", 
                              duration, severity, type) {
            @Override
            public void applyEffect(GameEventContext context) {
                DynamicPricingSystem pricing = context.getPricingSystem();
                if (getEventType() == EventType.FUEL_CRISIS) {
                    pricing.triggerMarketEvent("FUEL_CRISIS");
                } else if (getEventType() == EventType.PIRATE_ATTACK) {
                    Player player = context.getPlayer();
                    double loss = player.getCash() * 0.05 * severity;
                    player.deductCash(loss);
                }
            }

            @Override
            public void removeEffect(GameEventContext context) {
            }
        };
    }

    public void addEvent(GameEvent event) {
        pendingEvents.add(event);
    }

    public List<GameEvent> getActiveEvents() { return new ArrayList<>(activeEvents); }
    public List<GameEvent> getEventHistory() { return new ArrayList<>(eventHistory); }
    public double getBaseEventProbability() { return baseEventProbability; }
    public void setBaseEventProbability(double probability) { this.baseEventProbability = probability; }

    public boolean hasActiveEventOfType(GameEvent.EventType type) {
        return activeEvents.stream().anyMatch(e -> e.getEventType() == type);
    }
}
