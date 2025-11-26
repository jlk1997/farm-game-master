package com.farmgame.backend.dto;

import java.util.List;
import javax.validation.constraints.NotEmpty;

public class SellRequest {

    @NotEmpty(message = "出售列表不能为空")
    private List<ItemCountRequest> items;

    public List<ItemCountRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemCountRequest> items) {
        this.items = items;
    }
}

