package com.farmgame.backend.controller;

import com.farmgame.backend.dto.ApiResponse;
import com.farmgame.backend.dto.CancelProductionRequest;
import com.farmgame.backend.dto.ForestGatherRequest;
import com.farmgame.backend.dto.HarvestRequest;
import com.farmgame.backend.dto.PlantRequest;
import com.farmgame.backend.dto.ProduceRequest;
import com.farmgame.backend.dto.PurchaseRequest;
import com.farmgame.backend.dto.SellRequest;
import com.farmgame.backend.entity.User;
import com.farmgame.backend.repository.UserRepository;
import com.farmgame.backend.security.JwtService;
import com.farmgame.backend.service.GameActionService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GameActionController {

    private final GameActionService actionService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    public GameActionController(GameActionService actionService,
                                JwtService jwtService,
                                UserRepository userRepository) {
        this.actionService = actionService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/market/buy")
    public ApiResponse buy(@RequestHeader("Authorization") String authorization,
                           @Valid @RequestBody PurchaseRequest request) {
        return actionService.purchase(requireUser(authorization), request);
    }

    @PostMapping("/inventory/sell")
    public ApiResponse sell(@RequestHeader("Authorization") String authorization,
                            @Valid @RequestBody SellRequest request) {
        return actionService.sell(requireUser(authorization), request);
    }

    @PostMapping("/buildings/produce")
    public ApiResponse produce(@RequestHeader("Authorization") String authorization,
                               @Valid @RequestBody ProduceRequest request) {
        return actionService.startProduction(requireUser(authorization), request);
    }

    @PostMapping("/buildings/cancel")
    public ApiResponse cancel(@RequestHeader("Authorization") String authorization,
                              @Valid @RequestBody CancelProductionRequest request) {
        return actionService.cancelProduction(requireUser(authorization), request);
    }

    @PostMapping("/forest/gather")
    public ApiResponse gather(@RequestHeader("Authorization") String authorization,
                              @Valid @RequestBody ForestGatherRequest request) {
        return actionService.gather(requireUser(authorization), request);
    }

    @PostMapping("/farm/plant")
    public ApiResponse plant(@RequestHeader("Authorization") String authorization,
                             @Valid @RequestBody PlantRequest request) {
        return actionService.plant(requireUser(authorization), request);
    }

    @PostMapping("/farm/harvest")
    public ApiResponse harvest(@RequestHeader("Authorization") String authorization,
                               @Valid @RequestBody HarvestRequest request) {
        return actionService.harvest(requireUser(authorization), request);
    }

    private User requireUser(String authorizationHeader) {
        String username = jwtService.parseUsername(authorizationHeader);
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
    }
}

