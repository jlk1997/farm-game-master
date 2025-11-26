package com.farmgame.backend.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

public class ForestGatherRequest {

    @NotBlank(message = "资源类型不能为空")
    private String resourceType;

    @Min(1)
    private int amount = 1;

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}

