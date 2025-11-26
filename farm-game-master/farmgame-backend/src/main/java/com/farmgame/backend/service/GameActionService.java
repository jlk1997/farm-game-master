package com.farmgame.backend.service;

import com.farmgame.backend.dto.ApiResponse;
import com.farmgame.backend.dto.CancelProductionRequest;
import com.farmgame.backend.dto.ForestGatherRequest;
import com.farmgame.backend.dto.HarvestRequest;
import com.farmgame.backend.dto.ItemCountRequest;
import com.farmgame.backend.dto.PlantRequest;
import com.farmgame.backend.dto.ProduceRequest;
import com.farmgame.backend.dto.PurchaseRequest;
import com.farmgame.backend.dto.SellRequest;
import com.farmgame.backend.entity.User;
import com.farmgame.backend.model.BuildingDefinition;
import com.farmgame.backend.model.BuildingState;
import com.farmgame.backend.model.BuildingTask;
import com.farmgame.backend.model.CropDefinition;
import com.farmgame.backend.model.CropState;
import com.farmgame.backend.model.GameSave;
import com.farmgame.backend.model.InventoryEntry;
import com.farmgame.backend.model.ItemDefinition;
import com.farmgame.backend.model.ProductionRecipe;
import com.farmgame.backend.model.RecipeMaterial;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;

@Service
public class GameActionService {

    private static final int WOOD_ID = 20401;
    private static final int STONE_ID = 20402;

    private final GameStateService stateService;
    private final GameDataService dataService;
    private final ObjectMapper objectMapper;

    public GameActionService(GameStateService stateService, GameDataService dataService, ObjectMapper objectMapper) {
        this.stateService = stateService;
        this.dataService = dataService;
        this.objectMapper = objectMapper;
    }

    public ApiResponse purchase(User user, PurchaseRequest request) {
        GameSave save = stateService.load(user);
        Map<Integer, Integer> aggregated = aggregate(request.getItems());

        long totalCost = 0;
        for (Map.Entry<Integer, Integer> entry : aggregated.entrySet()) {
            ItemDefinition item = dataService.findItem(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("未知物品 ID: " + entry.getKey()));
            if (item.getTradeLimit() == 1 || item.getTradeLimit() == 3) {
                throw new IllegalArgumentException(item.getName() + " 无法购买");
            }
            totalCost += item.getBuyPrice() * entry.getValue();
        }

        if (totalCost > save.getCoins()) {
            throw new IllegalArgumentException("金币不足，无法购买");
        }

        save.setCoins((int)(save.getCoins() - totalCost));
        aggregated.forEach((id, count) -> addInventory(save, id, count));
        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, "购买成功，花费 " + totalCost + " 金币");
    }

    public ApiResponse sell(User user, SellRequest request) {
        GameSave save = stateService.load(user);
        Map<Integer, Integer> aggregated = aggregate(request.getItems());

        long income = 0;
        for (Map.Entry<Integer, Integer> entry : aggregated.entrySet()) {
            ItemDefinition item = dataService.findItem(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("未知物品 ID: " + entry.getKey()));
            if (item.getTradeLimit() == 2 || item.getTradeLimit() == 3) {
                throw new IllegalArgumentException(item.getName() + " 无法出售");
            }
            removeInventory(save, entry.getKey(), entry.getValue());
            income += item.getSellPrice() * entry.getValue();
        }

        save.setCoins((int)(save.getCoins() + income));
        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, "出售成功，获得 " + income + " 金币");
    }

    public ApiResponse startProduction(User user, ProduceRequest request) {
        GameSave save = stateService.load(user);
        BuildingState building = findBuilding(save, request.getBuildingId());
        BuildingDefinition definition = dataService.findBuilding(building.getId())
                .orElseThrow(() -> new IllegalArgumentException("未知建筑 ID: " + building.getId()));

        if (building.getProductionQueue().size() >= definition.getLimitQueue()) {
            throw new IllegalArgumentException("生产队列已满");
        }

        ProductionRecipe recipe = dataService.findRecipe(request.getRecipeId())
                .orElseThrow(() -> new IllegalArgumentException("未知配方 ID: " + request.getRecipeId()));
        if (recipe.getBuildingId() != building.getId()) {
            throw new IllegalArgumentException("该配方不适用于当前建筑");
        }

        for (RecipeMaterial material : recipe.getMaterials()) {
            removeInventory(save, material.getId(), material.getCount());
        }

        BuildingTask task = new BuildingTask();
        task.setRecipeId(recipe.getId());
        task.setName(recipe.getName());
        task.setRemainingTime(recipe.getProductionTime());
        task.setBaseTime(recipe.getProductionTime());
        task.setCount(recipe.getProduct().getCount());
        task.setProductId(recipe.getProduct().getId());
        dataService.findItem(recipe.getProduct().getId()).ifPresent(item -> task.setProductIcon(item.getIcon()));
        building.getProductionQueue().add(task);

        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, recipe.getName() + " 已加入生产");
    }

    public ApiResponse cancelProduction(User user, CancelProductionRequest request) {
        GameSave save = stateService.load(user);
        BuildingState building = findBuilding(save, request.getBuildingId());
        List<BuildingTask> queue = building.getProductionQueue();
        if (request.getQueueIndex() < 0 || request.getQueueIndex() >= queue.size()) {
            throw new IllegalArgumentException("生产任务不存在");
        }
        BuildingTask task = queue.remove(request.getQueueIndex());
        ProductionRecipe recipe = dataService.findRecipe(task.getRecipeId())
                .orElseThrow(() -> new IllegalArgumentException("未知配方 ID: " + task.getRecipeId()));
        for (RecipeMaterial material : recipe.getMaterials()) {
            addInventory(save, material.getId(), material.getCount());
        }
        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, "已取消生产任务，并返还材料");
    }

    public ApiResponse gather(User user, ForestGatherRequest request) {
        GameSave save = stateService.load(user);
        String type = request.getResourceType().toLowerCase();
        int amount = Math.max(1, request.getAmount());
        int rewardId;
        switch (type) {
            case "wood":
                rewardId = WOOD_ID;
                save.getForest().setWood(save.getForest().getWood() + amount);
                break;
            case "stone":
                rewardId = STONE_ID;
                save.getForest().setStone(save.getForest().getStone() + amount);
                break;
            default:
                throw new IllegalArgumentException("不支持的资源类型: " + request.getResourceType());
        }

        int actualGain = ThreadLocalRandom.current().nextInt(1, amount + 1);
        addInventory(save, rewardId, actualGain);
        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, "获得资源 +" + actualGain);
    }

    public ApiResponse plant(User user, PlantRequest request) {
        GameSave save = stateService.load(user);
        CropDefinition cropDef = dataService.findCrop(request.getCropId())
                .orElseThrow(() -> new IllegalArgumentException("未知作物 ID: " + request.getCropId()));

        if (save.getCoins() < cropDef.getPrice()) {
            throw new IllegalArgumentException("金币不足，无法种植");
        }

        List<Object> farm = save.getFarm();
        if (farm == null) {
            farm = new java.util.ArrayList<>(java.util.Collections.nCopies(25, null));
            save.setFarm(farm);
        }

        if (request.getTileIndex() < 0 || request.getTileIndex() >= farm.size()) {
            throw new IllegalArgumentException("无效的地块索引: " + request.getTileIndex());
        }

        if (farm.get(request.getTileIndex()) != null) {
            throw new IllegalArgumentException("该地块已有作物");
        }

        CropState crop = new CropState(cropDef.getId(), request.getTileIndex());
        crop.setFruitCount(ThreadLocalRandom.current().nextInt(cropDef.getMinProduct(), cropDef.getMaxProduct() + 1));

        // 将 CropState 转换为 Map 存储
        Map<String, Object> cropMap = objectMapper.convertValue(crop, Map.class);
        farm.set(request.getTileIndex(), cropMap);

        save.setCoins(save.getCoins() - cropDef.getPrice());
        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, "成功种植 " + cropDef.getName());
    }

    public ApiResponse harvest(User user, HarvestRequest request) {
        GameSave save = stateService.load(user);
        List<Object> farm = save.getFarm();
        if (farm == null || request.getTileIndex() < 0 || request.getTileIndex() >= farm.size()) {
            throw new IllegalArgumentException("无效的地块索引: " + request.getTileIndex());
        }

        Object cropObj = farm.get(request.getTileIndex());
        if (cropObj == null) {
            throw new IllegalArgumentException("该地块没有作物");
        }

        // 将 Map 转换为 CropState
        CropState crop = objectMapper.convertValue(cropObj, CropState.class);
        CropDefinition cropDef = dataService.findCrop(crop.getId())
                .orElseThrow(() -> new IllegalArgumentException("未知作物 ID: " + crop.getId()));

        if (!crop.isMature(cropDef)) {
            throw new IllegalArgumentException("作物尚未成熟");
        }

        // 计算产量
        int count = crop.getFruitCount() != null ? crop.getFruitCount() :
                ThreadLocalRandom.current().nextInt(cropDef.getMinProduct(), cropDef.getMaxProduct() + 1);
        addInventory(save, cropDef.getProductId(), count);

        String message = "收获 " + cropDef.getName() + " ×" + count;

        // 如果是树，额外收获木头
        if ("tree".equalsIgnoreCase(cropDef.getType())) {
            int woodCount = ThreadLocalRandom.current().nextInt(1, 4);
            addInventory(save, WOOD_ID, woodCount);
            message += " + 木头 ×" + woodCount;
        }

        // 清除地块
        farm.set(request.getTileIndex(), null);
        touch(save);
        stateService.persist(user, save);
        return stateService.success(save, message);
    }

    private Map<Integer, Integer> aggregate(List<ItemCountRequest> items) {
        Map<Integer, Integer> aggregated = new HashMap<>();
        for (ItemCountRequest request : items) {
            aggregated.merge(request.getId(), request.getCount(), Integer::sum);
        }
        return aggregated;
    }

    private void addInventory(GameSave save, int itemId, int count) {
        InventoryEntry entry = save.getInventory().stream()
                .filter(e -> e.getId() == itemId)
                .findFirst()
                .orElseGet(() -> {
                    InventoryEntry created = new InventoryEntry(itemId, 0);
                    save.getInventory().add(created);
                    return created;
                });
        entry.setCount(entry.getCount() + count);
    }

    private void removeInventory(GameSave save, int itemId, int count) {
        Optional<InventoryEntry> optional = save.getInventory().stream()
                .filter(e -> e.getId() == itemId)
                .findFirst();
        InventoryEntry entry = optional.orElseThrow(() -> new IllegalArgumentException("物品不足: " + itemId));
        if (entry.getCount() < count) {
            throw new IllegalArgumentException("物品不足: " + itemId);
        }
        entry.setCount(entry.getCount() - count);
        if (entry.getCount() == 0) {
            save.getInventory().remove(entry);
        }
    }

    private BuildingState findBuilding(GameSave save, Integer buildingId) {
        return save.getBuildings().stream()
                .filter(b -> b.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知建筑 ID: " + buildingId));
    }

    private void touch(GameSave save) {
        save.setLastSaveTime(Instant.now().toString());
    }
}

