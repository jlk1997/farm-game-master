package com.farmgame.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.farmgame.backend.dto.ApiResponse;
import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserBuilding;
import com.farmgame.backend.entity.UserFarm;
import com.farmgame.backend.entity.UserForest;
import com.farmgame.backend.entity.UserGameStats;
import com.farmgame.backend.entity.UserInventory;
import com.farmgame.backend.entity.UserProductionQueue;
import com.farmgame.backend.model.BuildingDefinition;
import com.farmgame.backend.model.BuildingState;
import com.farmgame.backend.model.BuildingTask;
import com.farmgame.backend.model.CropState;
import com.farmgame.backend.model.ForestState;
import com.farmgame.backend.model.GameSave;
import com.farmgame.backend.model.InventoryEntry;
import com.farmgame.backend.repository.UserBuildingRepository;
import com.farmgame.backend.repository.UserFarmRepository;
import com.farmgame.backend.repository.UserForestRepository;
import com.farmgame.backend.repository.UserGameStatsRepository;
import com.farmgame.backend.repository.UserInventoryRepository;
import com.farmgame.backend.repository.UserProductionQueueRepository;
import com.farmgame.backend.repository.UserRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameStateService {

    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final GameDataService dataService;
    private final UserGameStatsRepository statsRepository;
    private final UserInventoryRepository inventoryRepository;
    private final UserFarmRepository farmRepository;
    private final UserBuildingRepository buildingRepository;
    private final UserProductionQueueRepository queueRepository;
    private final UserForestRepository forestRepository;

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<Map<String, Object>>() {};

    public GameStateService(ObjectMapper objectMapper,
                            UserRepository userRepository,
                            GameDataService dataService,
                            UserGameStatsRepository statsRepository,
                            UserInventoryRepository inventoryRepository,
                            UserFarmRepository farmRepository,
                            UserBuildingRepository buildingRepository,
                            UserProductionQueueRepository queueRepository,
                            UserForestRepository forestRepository) {
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
        this.dataService = dataService;
        this.statsRepository = statsRepository;
        this.inventoryRepository = inventoryRepository;
        this.farmRepository = farmRepository;
        this.buildingRepository = buildingRepository;
        this.queueRepository = queueRepository;
        this.forestRepository = forestRepository;
    }

    @Transactional(readOnly = true)
    public GameSave load(User user) {
        // 检查是否有旧的JSON数据需要迁移
        if (user.getSaveData() != null && !user.getSaveData().isEmpty()) {
            migrateFromJson(user);
        }

        // 从数据库表加载数据
        UserGameStats stats = statsRepository.findByUser(user)
                .orElseGet(() -> createDefaultStats(user));

        GameSave save = new GameSave();
        save.setCoins(stats.getCoins().intValue());
        save.setLastSaveTime(stats.getLastActiveTime() != null 
                ? stats.getLastActiveTime().atZone(ZoneId.systemDefault()).toInstant().toString()
                : Instant.now().toString());

        // 加载背包
        List<UserInventory> inventoryList = inventoryRepository.findByUser(user);
        save.setInventory(inventoryList.stream()
                .map(inv -> new InventoryEntry(inv.getItemId(), inv.getCount()))
                .collect(Collectors.toList()));

        // 加载农田（25个地块）
        List<UserFarm> farmList = farmRepository.findByUser(user);
        List<Object> farm = new ArrayList<>(Collections.nCopies(25, null));
        for (UserFarm farmEntry : farmList) {
            if (farmEntry.getCropId() != null && farmEntry.getTileIndex() >= 0 && farmEntry.getTileIndex() < 25) {
                CropState crop = new CropState();
                crop.setId(farmEntry.getCropId());
                crop.setTileIndex(farmEntry.getTileIndex());
                crop.setUuid(farmEntry.getCropUuid());
                crop.setElapsedTime(farmEntry.getElapsedTime());
                crop.setFruitCount(farmEntry.getFruitCount());
                farm.set(farmEntry.getTileIndex(), crop);
            }
        }
        save.setFarm(farm);

        // 加载建筑
        List<UserBuilding> buildingList = buildingRepository.findByUser(user);
        Map<Integer, BuildingState> buildingMap = new HashMap<>();
        for (UserBuilding building : buildingList) {
            BuildingState state = new BuildingState();
            state.setId(building.getBuildingId());
            state.setLevel(building.getLevel());
            state.setExperience(building.getExperience());
            state.setExpToNextLevel(building.getExpToNextLevel());
            state.setProductionQueue(new ArrayList<>());
            buildingMap.put(building.getBuildingId(), state);
        }

        // 确保所有定义的建筑都存在
        for (BuildingDefinition definition : dataService.getAllBuildings()) {
            BuildingState state = buildingMap.get(definition.getId());
            if (state == null) {
                state = new BuildingState();
                state.setId(definition.getId());
                state.setLevel(definition.getLevel());
                state.setExperience(0);
                state.setExpToNextLevel(100);
                state.setProductionQueue(new ArrayList<>());
                buildingMap.put(definition.getId(), state);
            }
            state.setLimitQueue(definition.getLimitQueue());
        }

        // 加载生产队列
        List<UserProductionQueue> queueList = queueRepository.findByUser(user);
        for (UserProductionQueue queue : queueList) {
            BuildingState building = buildingMap.get(queue.getBuildingId());
            if (building != null) {
                BuildingTask task = new BuildingTask();
                task.setRecipeId(queue.getRecipeId());
                task.setName(queue.getRecipeName());
                task.setProductId(queue.getProductId());
                task.setCount(queue.getProductCount());
                task.setProductIcon(queue.getProductIcon());
                task.setRemainingTime(queue.getRemainingTime());
                task.setBaseTime(queue.getBaseTime());
                building.getProductionQueue().add(task);
            }
        }

        save.setBuildings(new ArrayList<>(buildingMap.values()));

        // 加载森林
        UserForest forest = forestRepository.findByUser(user)
                .orElseGet(() -> createDefaultForest(user));
        ForestState forestState = new ForestState();
        forestState.setWood(forest.getWood());
        forestState.setStone(forest.getStone());
        save.setForest(forestState);

        // 应用离线时间
        applyOfflineTime(save, stats.getLastActiveTime());

        return save;
    }

    @Transactional
    public void persist(User user, GameSave save) {
        // 更新或创建游戏统计
        UserGameStats stats = statsRepository.findByUser(user)
                .orElseGet(() -> createDefaultStats(user));
        stats.setCoins((long) save.getCoins());
        stats.setLastActiveTime(LocalDateTime.now());
        statsRepository.save(stats);

        // 更新背包
        List<UserInventory> existingInventory = inventoryRepository.findByUser(user);
        Map<Integer, UserInventory> inventoryMap = existingInventory.stream()
                .collect(Collectors.toMap(UserInventory::getItemId, inv -> inv));

        for (InventoryEntry entry : save.getInventory()) {
            UserInventory inv = inventoryMap.get(entry.getId());
            if (inv == null) {
                inv = new UserInventory();
                inv.setUser(user);
                inv.setItemId(entry.getId());
            }
            inv.setCount(entry.getCount());
            inventoryRepository.save(inv);
        }

        // 删除数量为0的物品
        List<Integer> currentItemIds = save.getInventory().stream()
                .map(InventoryEntry::getId)
                .collect(Collectors.toList());
        existingInventory.stream()
                .filter(inv -> !currentItemIds.contains(inv.getItemId()))
                .forEach(inventoryRepository::delete);

        // 更新农田
        List<UserFarm> existingFarm = farmRepository.findByUser(user);
        Map<Integer, UserFarm> farmMap = existingFarm.stream()
                .collect(Collectors.toMap(UserFarm::getTileIndex, farm -> farm));

        for (int i = 0; i < 25; i++) {
            Object cropObj = save.getFarm().get(i);
            UserFarm farm = farmMap.get(i);
            
            if (cropObj == null) {
                // 删除空地块
                if (farm != null) {
                    farmRepository.delete(farm);
                }
            } else {
                // 更新或创建作物
                CropState crop = (CropState) cropObj;
                if (farm == null) {
                    farm = new UserFarm();
                    farm.setUser(user);
                    farm.setTileIndex(i);
                }
                farm.setCropId(crop.getId());
                farm.setCropUuid(crop.getUuid());
                farm.setElapsedTime(crop.getElapsedTime());
                farm.setFruitCount(crop.getFruitCount());
                if (crop.getElapsedTime() == 0 && farm.getPlantedAt() == null) {
                    farm.setPlantedAt(LocalDateTime.now());
                }
                farmRepository.save(farm);
            }
        }

        // 更新建筑
        List<UserBuilding> existingBuildings = buildingRepository.findByUser(user);
        Map<Integer, UserBuilding> buildingMap = existingBuildings.stream()
                .collect(Collectors.toMap(UserBuilding::getBuildingId, b -> b));

        for (BuildingState buildingState : save.getBuildings()) {
            UserBuilding building = buildingMap.get(buildingState.getId());
            if (building == null) {
                building = new UserBuilding();
                building.setUser(user);
                building.setBuildingId(buildingState.getId());
            }
            building.setLevel(buildingState.getLevel());
            building.setExperience(buildingState.getExperience());
            building.setExpToNextLevel(buildingState.getExpToNextLevel());
            buildingRepository.save(building);
        }

        // 更新生产队列
        queueRepository.deleteByUser(user);
        for (BuildingState buildingState : save.getBuildings()) {
            List<BuildingTask> queue = buildingState.getProductionQueue();
            for (int i = 0; i < queue.size(); i++) {
                BuildingTask task = queue.get(i);
                UserProductionQueue queueEntry = new UserProductionQueue();
                queueEntry.setUser(user);
                queueEntry.setBuildingId(buildingState.getId());
                queueEntry.setRecipeId(task.getRecipeId());
                queueEntry.setRecipeName(task.getName());
                queueEntry.setProductId(task.getProductId());
                queueEntry.setProductCount(task.getCount());
                queueEntry.setProductIcon(task.getProductIcon());
                queueEntry.setRemainingTime(task.getRemainingTime());
                queueEntry.setBaseTime(task.getBaseTime());
                queueEntry.setQueueIndex(i);
                queueRepository.save(queueEntry);
            }
        }

        // 更新森林
        UserForest forest = forestRepository.findByUser(user)
                .orElseGet(() -> createDefaultForest(user));
        forest.setWood(save.getForest().getWood());
        forest.setStone(save.getForest().getStone());
        forestRepository.save(forest);
    }

    @Transactional
    private void migrateFromJson(User user) {
        try {
            GameSave save = objectMapper.readValue(user.getSaveData(), GameSave.class);
            persist(user, save);
            // 迁移成功后清空JSON数据
            user.setSaveData(null);
            userRepository.save(user);
        } catch (JsonProcessingException e) {
            // 如果JSON解析失败，忽略迁移
            System.err.println("无法迁移JSON数据: " + e.getMessage());
        }
    }

    private UserGameStats createDefaultStats(User user) {
        UserGameStats stats = new UserGameStats();
        stats.setUser(user);
        stats.setCoins(888L);
        stats.setTotalEarned(0L);
        stats.setTotalSpent(0L);
        stats.setLevel(1);
        stats.setExperience(0L);
        stats.setPlayTimeSeconds(0L);
        stats.setLastActiveTime(LocalDateTime.now());
        return statsRepository.save(stats);
    }

    private UserForest createDefaultForest(User user) {
        UserForest forest = new UserForest();
        forest.setUser(user);
        forest.setWood(0);
        forest.setStone(0);
        return forestRepository.save(forest);
    }

    private void applyOfflineTime(GameSave save, LocalDateTime lastActiveTime) {
        if (lastActiveTime == null) return;

        long offlineSeconds = java.time.Duration.between(
                lastActiveTime.atZone(ZoneId.systemDefault()).toInstant(),
                Instant.now()
        ).getSeconds();

        if (offlineSeconds <= 0) return;

        // 应用到作物
        for (Object cropObj : save.getFarm()) {
            if (cropObj instanceof CropState) {
                CropState crop = (CropState) cropObj;
                dataService.findCrop(crop.getId()).ifPresent(cropDef -> {
                    crop.setElapsedTime(crop.getElapsedTime() + (int) offlineSeconds);
                    if (crop.getElapsedTime() > cropDef.getGrowthTime()) {
                        crop.setElapsedTime(cropDef.getGrowthTime());
                    }
                });
            }
        }

        // 应用到建筑生产队列
        for (BuildingState building : save.getBuildings()) {
            long remainingTime = offlineSeconds;
            List<BuildingTask> queue = building.getProductionQueue();
            java.util.Iterator<BuildingTask> iterator = queue.iterator();
            while (iterator.hasNext() && remainingTime > 0) {
                BuildingTask task = iterator.next();
                int timeLeft = task.getRemainingTime();
                if (remainingTime >= timeLeft) {
                    remainingTime -= timeLeft;
                    // 添加到背包
                    addInventory(save, task.getProductId(), task.getCount());
                    iterator.remove();
                } else {
                    task.setRemainingTime(timeLeft - (int) remainingTime);
                    remainingTime = 0;
                }
            }
        }
    }

    private void addInventory(GameSave save, Integer itemId, Integer count) {
        InventoryEntry existing = save.getInventory().stream()
                .filter(e -> e.getId() == itemId)
                .findFirst()
                .orElse(null);
        if (existing != null) {
            existing.setCount(existing.getCount() + count);
        } else {
            save.getInventory().add(new InventoryEntry(itemId, count));
        }
    }

    public Map<String, Object> toClientPayload(GameSave save) {
        return objectMapper.convertValue(save, MAP_TYPE);
    }

    public ApiResponse success(GameSave save, String message) {
        return new ApiResponse(true, message, toClientPayload(save));
    }
}
