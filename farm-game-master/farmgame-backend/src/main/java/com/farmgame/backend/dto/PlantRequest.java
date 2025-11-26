package com.farmgame.backend.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class PlantRequest {
    @NotNull(message = "作物ID不能为空")
    private Integer cropId;

    @NotNull(message = "地块索引不能为空")
    @Min(value = 0, message = "地块索引必须大于等于0")
    private Integer tileIndex;

    public PlantRequest() {}

    public PlantRequest(Integer cropId, Integer tileIndex) {
        this.cropId = cropId;
        this.tileIndex = tileIndex;
    }

    public Integer getCropId() {
        return cropId;
    }

    public void setCropId(Integer cropId) {
        this.cropId = cropId;
    }

    public Integer getTileIndex() {
        return tileIndex;
    }

    public void setTileIndex(Integer tileIndex) {
        this.tileIndex = tileIndex;
    }
}

