package com.farmgame.backend.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

public class ItemCountRequest {

    @NotNull
    private Integer id;

    @Min(1)
    private int count;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
}

