package com.farmgame.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.ArrayList;
import java.util.List;

public class BuildingState {

    private int id;
    private int level;
    private int experience;
    private int expToNextLevel;
    private List<BuildingTask> productionQueue = new ArrayList<>();

    @JsonIgnore
    private int limitQueue;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public int getExpToNextLevel() {
        return expToNextLevel;
    }

    public void setExpToNextLevel(int expToNextLevel) {
        this.expToNextLevel = expToNextLevel;
    }

    public List<BuildingTask> getProductionQueue() {
        return productionQueue;
    }

    public void setProductionQueue(List<BuildingTask> productionQueue) {
        this.productionQueue = productionQueue;
    }

    public int getLimitQueue() {
        return limitQueue;
    }

    public void setLimitQueue(int limitQueue) {
        this.limitQueue = limitQueue;
    }
}

