package com.farmgame.backend.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class HarvestRequest {
    @NotNull(message = "地块索引不能为空")
    @Min(value = 0, message = "地块索引必须大于等于0")
    private Integer tileIndex;

    public HarvestRequest() {}

    public HarvestRequest(Integer tileIndex) {
        this.tileIndex = tileIndex;
    }

    public Integer getTileIndex() {
        return tileIndex;
    }

    public void setTileIndex(Integer tileIndex) {
        this.tileIndex = tileIndex;
    }
}

