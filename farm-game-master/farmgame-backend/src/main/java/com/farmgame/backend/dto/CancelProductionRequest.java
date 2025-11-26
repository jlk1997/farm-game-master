package com.farmgame.backend.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class CancelProductionRequest {

    @NotNull
    private Integer buildingId;

    @Min(0)
    private int queueIndex;

    public Integer getBuildingId() {
        return buildingId;
    }

    public void setBuildingId(Integer buildingId) {
        this.buildingId = buildingId;
    }

    public int getQueueIndex() {
        return queueIndex;
    }

    public void setQueueIndex(int queueIndex) {
        this.queueIndex = queueIndex;
    }
}

