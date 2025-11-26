package com.farmgame.backend.model;

import java.util.UUID;

public class CropState {
    private String uuid;
    private Integer id;
    private Integer tileIndex;
    private Integer elapsedTime;
    private Integer fruitCount;

    public CropState() {
        this.uuid = UUID.randomUUID().toString();
        this.elapsedTime = 0;
    }

    public CropState(Integer id, Integer tileIndex) {
        this();
        this.id = id;
        this.tileIndex = tileIndex;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTileIndex() {
        return tileIndex;
    }

    public void setTileIndex(Integer tileIndex) {
        this.tileIndex = tileIndex;
    }

    public Integer getElapsedTime() {
        return elapsedTime;
    }

    public void setElapsedTime(Integer elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    public Integer getFruitCount() {
        return fruitCount;
    }

    public void setFruitCount(Integer fruitCount) {
        this.fruitCount = fruitCount;
    }

    public boolean isMature(CropDefinition definition) {
        return elapsedTime >= definition.getGrowthTime();
    }
}

