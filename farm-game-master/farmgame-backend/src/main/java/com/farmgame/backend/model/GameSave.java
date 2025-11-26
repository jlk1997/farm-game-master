package com.farmgame.backend.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class GameSave {

    private int coins = 888;
    private List<Object> farm;
    private List<InventoryEntry> inventory;
    private List<BuildingState> buildings;
    private ForestState forest;
    private String lastSaveTime = Instant.now().toString();

    public static GameSave createDefault(List<BuildingDefinition> definitions) {
        GameSave save = new GameSave();
        save.setFarm(new ArrayList<>(Collections.nCopies(25, null)));
        save.setInventory(new ArrayList<>());
        List<BuildingState> buildingStates = new ArrayList<>();
        for (BuildingDefinition definition : definitions) {
            BuildingState state = new BuildingState();
            state.setId(definition.getId());
            state.setLevel(definition.getLevel());
            state.setExperience(0);
            state.setExpToNextLevel(100);
            state.setProductionQueue(new ArrayList<>());
            state.setLimitQueue(definition.getLimitQueue());
            buildingStates.add(state);
        }
        save.setBuildings(buildingStates);
        save.setForest(new ForestState());
        return save;
    }

    public int getCoins() {
        return coins;
    }

    public void setCoins(int coins) {
        this.coins = coins;
    }

    public List<Object> getFarm() {
        return farm;
    }

    public void setFarm(List<Object> farm) {
        this.farm = farm;
    }

    public List<InventoryEntry> getInventory() {
        return inventory;
    }

    public void setInventory(List<InventoryEntry> inventory) {
        this.inventory = inventory;
    }

    public List<BuildingState> getBuildings() {
        return buildings;
    }

    public void setBuildings(List<BuildingState> buildings) {
        this.buildings = buildings;
    }

    public ForestState getForest() {
        return forest;
    }

    public void setForest(ForestState forest) {
        this.forest = forest;
    }

    public String getLastSaveTime() {
        return lastSaveTime;
    }

    public void setLastSaveTime(String lastSaveTime) {
        this.lastSaveTime = lastSaveTime;
    }
}

