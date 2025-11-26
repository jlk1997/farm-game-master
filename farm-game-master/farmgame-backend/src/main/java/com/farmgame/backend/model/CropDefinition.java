package com.farmgame.backend.model;

public class CropDefinition {

    private int id;
    private String name;
    private String type;
    private int growthTime;
    private int productId;
    private int minProduct;
    private int maxProduct;
    private int level;
    private int upgradeCost;
    private int price;
    private String iconYoung;
    private String iconMature;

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getGrowthTime() {
        return growthTime;
    }

    public void setGrowthTime(int growthTime) {
        this.growthTime = growthTime;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getMinProduct() {
        return minProduct;
    }

    public void setMinProduct(int minProduct) {
        this.minProduct = minProduct;
    }

    public int getMaxProduct() {
        return maxProduct;
    }

    public void setMaxProduct(int maxProduct) {
        this.maxProduct = maxProduct;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getUpgradeCost() {
        return upgradeCost;
    }

    public void setUpgradeCost(int upgradeCost) {
        this.upgradeCost = upgradeCost;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getIconYoung() {
        return iconYoung;
    }

    public void setIconYoung(String iconYoung) {
        this.iconYoung = iconYoung;
    }

    public String getIconMature() {
        return iconMature;
    }

    public void setIconMature(String iconMature) {
        this.iconMature = iconMature;
    }
}

