package com.farmgame.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private final boolean success;
    private final String message;
    private final String token;
    private final Object save;

    public AuthResponse(boolean success, String message, String token, Object save) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.save = save;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getToken() {
        return token;
    }

    public Object getSave() {
        return save;
    }
}

