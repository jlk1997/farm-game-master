package com.farmgame.backend.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class ProduceRequest {

    @NotNull
    private Integer buildingId;

    @NotNull
    private Integer recipeId;

    public Integer getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(Integer buildingId) {
        this.buildingId = buildingId;
    }

    public Integer getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(Integer recipeId) {
        this.recipeId = recipeId;
    }
}

