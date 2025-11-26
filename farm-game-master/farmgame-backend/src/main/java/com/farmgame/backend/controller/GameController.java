package com.farmgame.backend.controller;

import com.farmgame.backend.dto.ApiResponse;
import com.farmgame.backend.dto.SaveRequest;
import com.farmgame.backend.service.UserService;
import com.farmgame.backend.security.JwtService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GameController {

    private final UserService userService;
    private final JwtService jwtService;

    public GameController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/save")
    public ApiResponse save(@RequestHeader("Authorization") String authorization,
                            @Valid @RequestBody SaveRequest request) {
        String username = jwtService.parseUsername(authorization);
        return userService.save(username, request.getSave());
    }

    @GetMapping("/load")
    public ApiResponse load(@RequestHeader("Authorization") String authorization) {
        String username = jwtService.parseUsername(authorization);
        return userService.load(username);
    }
}

