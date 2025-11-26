package com.farmgame.backend.controller;

import com.farmgame.backend.service.GameDataService;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 游戏配置管理接口
 * 用于刷新配置数据（从数据库重新加载）
 */
@RestController
@RequestMapping("/api/admin/config")
public class GameConfigController {

    private final GameDataService dataService;

    public GameConfigController(GameDataService dataService) {
        this.dataService = dataService;
    }

    /**
     * 刷新配置数据（从数据库重新加载）
     * 注意：此接口需要管理员权限，当前为简化实现，生产环境应添加权限验证
     */
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshConfig() {
        Map<String, Object> response = new HashMap<>();
        try {
            dataService.reload();
            response.put("success", true);
            response.put("message", "配置已刷新");
            response.put("stats", getStatsInternal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "刷新失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }

    private Map<String, Integer> getStatsInternal() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("items", dataService.getAllItems().size());
        stats.put("buildings", dataService.getAllBuildings().size());
        stats.put("recipes", dataService.getAllRecipes().size());
        stats.put("shops", dataService.getShops().size());
        stats.put("crops", dataService.getCrops().size());
        return stats;
    }

    /**
     * 获取配置统计信息
     */
    @PostMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> response = new HashMap<>();
        try {
            response.put("success", true);
            response.put("stats", getStatsInternal());
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取统计失败: " + e.getMessage());
        }
        return ResponseEntity.ok(response);
    }
}

