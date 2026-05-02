package com.game.logistics.system;

import com.game.logistics.model.*;
import java.util.*;

public class RiskSystem {
    private Random random;
    private Map<String, Double> marketDemand;
    private Map<String, Double> productPrices;

    public RiskSystem() {
        this.random = new Random();
        this.marketDemand = new HashMap<>();
        this.productPrices = new HashMap<>();
    }

    public double calculateOverstockRisk(Warehouse warehouse, Product product) {
        double quantity = warehouse.getProductQuantity(product);
        if (quantity == 0) return 0.0;

        double demand = getMarketDemand(product, warehouse.getPort().getCountry());
        double capacityRatio = quantity / warehouse.getAvailableCapacity();
        double shelfLifeRatio = product.getShelfLife() / 90;

        double risk = 0.0;
        if (capacityRatio > 0.8) {
            risk += 0.3;
        }
        if (demand < 50) {
            risk += 0.4;
        }
        if (shelfLifeRatio < 0.5) {
            risk += 0.3;
        }

        return Math.min(1.0, risk);
    }

    public double getMarketDemand(Product product, String country) {
        String key = product.getId() + "-" + country;
        return marketDemand.getOrDefault(key, product.getBaseDemand());
    }

    public void updateMarketDemand() {
        for (String key : marketDemand.keySet()) {
            double current = marketDemand.get(key);
            double change = (random.nextDouble() - 0.5) * 0.2 * current;
            marketDemand.put(key, Math.max(10, current + change));
        }
    }

    public double getProductPrice(Product product, String country) {
        String key = product.getId() + "-" + country;
        double basePrice = productPrices.getOrDefault(key, product.getBasePrice());
        double demand = getMarketDemand(product, country);
        double demandRatio = demand / product.getBaseDemand();
        
        return basePrice * (0.8 + demandRatio * 0.4);
    }

    public void addProductToMarket(Product product, String country) {
        String key = product.getId() + "-" + country;
        if (!marketDemand.containsKey(key)) {
            marketDemand.put(key, product.getBaseDemand());
            productPrices.put(key, product.getBasePrice());
        }
    }

    public void processDailyStorage(Warehouse warehouse) {
        double storageCost = warehouse.getStorageCostPerDay();
        List<Product> productsToRemove = new ArrayList<>();

        for (Map.Entry<Product, Double> entry : warehouse.getInventory().entrySet()) {
            Product product = entry.getKey();
            double quantity = entry.getValue();
            
            double risk = calculateOverstockRisk(warehouse, product);
            if (risk > 0.7) {
                double priceDrop = getProductPrice(product, warehouse.getPort().getCountry()) * (0.1 + risk * 0.3);
                productPrices.put(product.getId() + "-" + warehouse.getPort().getCountry(), 
                    productPrices.getOrDefault(product.getId() + "-" + warehouse.getPort().getCountry(), 
                    product.getBasePrice()) - priceDrop);
            }
        }
    }

    public double calculateSellRevenue(Product product, double quantity, String country) {
        double price = getProductPrice(product, country);
        return price * quantity;
    }

    public void triggerDemandEvent(Product product, String country, double multiplier) {
        String key = product.getId() + "-" + country;
        if (marketDemand.containsKey(key)) {
            marketDemand.put(key, marketDemand.get(key) * multiplier);
        }
    }

    public void triggerPriceCrash(Product product, String country) {
        String key = product.getId() + "-" + country;
        if (productPrices.containsKey(key)) {
            productPrices.put(key, productPrices.get(key) * 0.4);
        }
    }

    public Map<String, Double> getMarketDemand() { return marketDemand; }
    public Map<String, Double> getProductPrices() { return productPrices; }
}
