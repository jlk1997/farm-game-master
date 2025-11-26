package com.farmgame.backend.model;

public class BuildingDefinition {

    private int id;
    private String name;
    private int level;
    private double speedBonus;
    private double productionBonus;
    private String description;
    private int price;
    private int limitQueue;
    private String icon;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public double getSpeedBonus() {
        return speedBonus;
    }

    public void setSpeedBonus(double speedBonus) {
        this.speedBonus = speedBonus;
    }

    public double getProductionBonus() {
        return productionBonus;
    }

    public void setProductionBonus(double productionBonus) {
        this.productionBonus = productionBonus;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getLimitQueue() {
        return limitQueue;
    }

    public void setLimitQueue(int limitQueue) {
        this.limitQueue = limitQueue;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }
}

