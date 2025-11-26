package com.farmgame.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse {

    private final boolean success;
    private final String message;
    private final Object save;

    public ApiResponse(boolean success, String message) {
        this(success, message, null);
    }

    public ApiResponse(boolean success, String message, Object save) {
        this.success = success;
        this.message = message;
        this.save = save;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Object getSave() {
        return save;
    }
}

