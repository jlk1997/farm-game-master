package com.farmgame.backend.dto;

import java.util.Map;
import javax.validation.constraints.NotNull;

public class SaveRequest {

    @NotNull(message = "存档内容不能为空")
    private Map<String, Object> save;

    public SaveRequest() {
    }

    public SaveRequest(Map<String, Object> save) {
        this.save = save;
    }

    public Map<String, Object> getSave() {
        return save;
    }

    public void setSave(Map<String, Object> save) {
        this.save = save;
    }
}
