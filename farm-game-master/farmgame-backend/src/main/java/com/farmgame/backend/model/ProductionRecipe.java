package com.farmgame.backend.model;

import java.util.List;

public class ProductionRecipe {

    private int id;
    private String name;
    private int buildingId;
    private List<RecipeMaterial> materials;
    private RecipeProduct product;
    private int productionTime;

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

    public int getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(int buildingId) {
        this.buildingId = buildingId;
    }

    public List<RecipeMaterial> getMaterials() {
        return materials;
    }

    public void setMaterials(List<RecipeMaterial> materials) {
        this.materials = materials;
    }

    public RecipeProduct getProduct() {
        return product;
    }

    public void setProduct(RecipeProduct product) {
        this.product = product;
    }

    public int getProductionTime() {
        return productionTime;
    }

    public void setProductionTime(int productionTime) {
        this.productionTime = productionTime;
    }
}

