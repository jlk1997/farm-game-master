package com.farmgame.backend.controller;

import com.farmgame.backend.service.GameDataService;
import java.util.HashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/meta")
public class GameMetaController {

    private final GameDataService dataService;

    public GameMetaController(GameDataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping
    public Map<String, Object> all() {
        Map<String, Object> response = new HashMap<>();
        response.put("items", dataService.getAllItems());
        response.put("buildings", dataService.getAllBuildings());
        response.put("recipes", dataService.getAllRecipes());
        response.put("shops", dataService.getShops());
        response.put("crops", dataService.getCrops());
        return response;
    }
}

