package com.farmgame.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.farmgame.backend.entity.GameBuilding;
import com.farmgame.backend.entity.GameCrop;
import com.farmgame.backend.entity.GameItem;
import com.farmgame.backend.entity.GameRecipe;
import com.farmgame.backend.entity.GameRecipeMaterial;
import com.farmgame.backend.entity.GameRecipeProduct;
import com.farmgame.backend.entity.GameShop;
import com.farmgame.backend.entity.GameShopItem;
import com.farmgame.backend.model.BuildingDefinition;
import com.farmgame.backend.model.CropDefinition;
import com.farmgame.backend.model.ItemDefinition;
import com.farmgame.backend.model.ProductionRecipe;
import com.farmgame.backend.model.ShopDefinition;
import com.farmgame.backend.repository.GameBuildingRepository;
import com.farmgame.backend.repository.GameCropRepository;
import com.farmgame.backend.repository.GameItemRepository;
import com.farmgame.backend.repository.GameRecipeMaterialRepository;
import com.farmgame.backend.repository.GameRecipeProductRepository;
import com.farmgame.backend.repository.GameRecipeRepository;
import com.farmgame.backend.repository.GameShopItemRepository;
import com.farmgame.backend.repository.GameShopRepository;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 游戏配置数据迁移服务
 * 将JSON文件中的数据导入到数据库
 */
@Service
public class GameDataMigrationService {

    private final ObjectMapper objectMapper;
    
    @Autowired(required = false)
    private GameItemRepository itemRepository;
    
    @Autowired(required = false)
    private GameBuildingRepository buildingRepository;
    
    @Autowired(required = false)
    private GameRecipeRepository recipeRepository;
    
    @Autowired(required = false)
    private GameRecipeMaterialRepository materialRepository;
    
    @Autowired(required = false)
    private GameRecipeProductRepository productRepository;
    
    @Autowired(required = false)
    private GameShopRepository shopRepository;
    
    @Autowired(required = false)
    private GameShopItemRepository shopItemRepository;
    
    @Autowired(required = false)
    private GameCropRepository cropRepository;

    @Autowired(required = false)
    private EntityManager entityManager;

    public GameDataMigrationService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * 迁移所有JSON数据到数据库
     */
    @Transactional
    public void migrateAll() throws IOException {
        if (itemRepository == null || buildingRepository == null) {
            System.out.println("⚠️ Repository未注入，跳过数据迁移");
            return;
        }

        System.out.println("🔄 开始迁移JSON数据到数据库...");

        // 暂时禁用外键检查（MySQL）
        if (entityManager != null) {
            try {
                entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();
            } catch (Exception e) {
                // 忽略，可能不是MySQL或已禁用
            }
        }

        // 按依赖顺序迁移：先迁移被引用的表，再迁移引用它们的表
        // 1. 物品（被配方、作物引用）
        if (itemRepository.count() == 0) {
            migrateItems();
        } else {
            System.out.println("⏭️  物品数据已存在，跳过迁移");
        }

        // 2. 建筑（被配方引用）
        if (buildingRepository.count() == 0) {
            migrateBuildings();
        } else {
            System.out.println("⏭️  建筑数据已存在，跳过迁移");
        }

        // 3. 配方（依赖物品和建筑）
        if (recipeRepository != null && recipeRepository.count() == 0) {
            migrateRecipes();
        } else {
            System.out.println("⏭️  配方数据已存在，跳过迁移");
        }

        // 4. 商店（独立）
        if (shopRepository != null && shopRepository.count() == 0) {
            migrateShops();
        } else {
            System.out.println("⏭️  商店数据已存在，跳过迁移");
        }

        // 5. 作物（依赖物品）
        if (cropRepository != null && cropRepository.count() == 0) {
            migrateCrops();
        } else {
            System.out.println("⏭️  作物数据已存在，跳过迁移");
        }

        // 重新启用外键检查
        if (entityManager != null) {
            try {
                entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
            } catch (Exception e) {
                // 忽略
            }
        }

        System.out.println("✅ 数据迁移完成！");
    }

    @Transactional
    public void migrateItems() throws IOException {
        List<ItemDefinition> items = loadJson("data/item-info.json", new TypeReference<List<ItemDefinition>>() {});
        if (items == null || items.isEmpty()) {
            System.out.println("⚠️ JSON文件中没有物品数据");
            return;
        }
        int successCount = 0;
        for (ItemDefinition item : items) {
            try {
                if (item.getId() <= 0 || item.getName() == null || item.getName().trim().isEmpty()) {
                    System.err.println("⚠️ 跳过无效物品: " + item);
                    continue;
                }
                GameItem entity = new GameItem();
                entity.setId(item.getId());
                entity.setName(item.getName());
                entity.setType(item.getType() != null ? item.getType() : "unknown");
                entity.setLevel(item.getLevel());
                entity.setIcon(item.getIcon() != null ? item.getIcon() : "");
                entity.setDescription(item.getDesc());
                entity.setBuyPrice((long) item.getBuyPrice());
                entity.setSellPrice((long) item.getSellPrice());
                entity.setTradeLimit(item.getTradeLimit());
                entity.setEnabled(true);
                itemRepository.save(entity);
                successCount++;
            } catch (Exception e) {
                System.err.println("⚠️ 迁移物品失败 (ID: " + item.getId() + "): " + e.getMessage());
            }
        }
        System.out.println("✅ 已迁移 " + successCount + "/" + items.size() + " 个物品");
    }

    @Transactional
    public void migrateBuildings() throws IOException {
        List<BuildingDefinition> buildings = loadJson("data/building-info.json", new TypeReference<List<BuildingDefinition>>() {});
        for (BuildingDefinition building : buildings) {
            GameBuilding entity = new GameBuilding();
            entity.setId(building.getId());
            entity.setName(building.getName());
            entity.setLevel(building.getLevel());
            entity.setSpeedBonus((int) building.getSpeedBonus());
            entity.setProductionBonus((int) building.getProductionBonus());
            entity.setDescription(building.getDescription());
            entity.setPrice((long) building.getPrice());
            entity.setLimitQueue(building.getLimitQueue());
            entity.setIcon(building.getIcon());
            entity.setEnabled(true);
            buildingRepository.save(entity);
        }
        System.out.println("✅ 已迁移 " + buildings.size() + " 个建筑");
    }

    @Transactional
    public void migrateRecipes() throws IOException {
        List<ProductionRecipe> recipes = loadJson("data/production-recipes.json", new TypeReference<List<ProductionRecipe>>() {});
        if (recipes == null || recipes.isEmpty()) {
            System.out.println("⚠️ JSON文件中没有配方数据");
            return;
        }
        int successCount = 0;
        for (ProductionRecipe recipe : recipes) {
            try {
                if (recipe.getId() <= 0 || recipe.getBuildingId() <= 0) {
                    System.err.println("⚠️ 跳过无效配方: " + recipe);
                    continue;
                }
                // 验证建筑ID是否存在
                if (buildingRepository != null && !buildingRepository.existsById(recipe.getBuildingId())) {
                    System.err.println("⚠️ 配方 " + recipe.getId() + " 的建筑ID " + recipe.getBuildingId() + " 不存在，跳过");
                    continue;
                }
                GameRecipe entity = new GameRecipe();
                entity.setId(recipe.getId());
                entity.setName(recipe.getName());
                entity.setBuildingId(recipe.getBuildingId());
                entity.setProductionTime(recipe.getProductionTime());
                entity.setEnabled(true);
                recipeRepository.save(entity);

                // 保存材料
                if (recipe.getMaterials() != null && materialRepository != null) {
                    for (com.farmgame.backend.model.RecipeMaterial material : recipe.getMaterials()) {
                        // 验证物品ID是否存在
                        if (itemRepository != null && !itemRepository.existsById(material.getId())) {
                            System.err.println("⚠️ 配方 " + recipe.getId() + " 的材料ID " + material.getId() + " 不存在，跳过");
                            continue;
                        }
                        GameRecipeMaterial mat = new GameRecipeMaterial();
                        mat.setRecipeId(recipe.getId());
                        mat.setItemId(material.getId());
                        mat.setCount(material.getCount());
                        materialRepository.save(mat);
                    }
                }

                // 保存产品
                if (recipe.getProduct() != null && productRepository != null) {
                    // 验证物品ID是否存在
                    if (itemRepository != null && !itemRepository.existsById(recipe.getProduct().getId())) {
                        System.err.println("⚠️ 配方 " + recipe.getId() + " 的产品ID " + recipe.getProduct().getId() + " 不存在，跳过");
                    } else {
                        GameRecipeProduct prod = new GameRecipeProduct();
                        prod.setRecipeId(recipe.getId());
                        prod.setItemId(recipe.getProduct().getId());
                        prod.setCount(recipe.getProduct().getCount());
                        productRepository.save(prod);
                    }
                }
                successCount++;
            } catch (Exception e) {
                System.err.println("⚠️ 迁移配方失败 (ID: " + recipe.getId() + "): " + e.getMessage());
            }
        }
        System.out.println("✅ 已迁移 " + successCount + "/" + recipes.size() + " 个配方");
    }

    @Transactional
    public void migrateShops() throws IOException {
        List<ShopDefinition> shops = loadJson("data/shop-list.json", new TypeReference<List<ShopDefinition>>() {});
        for (ShopDefinition shop : shops) {
            GameShop entity = new GameShop();
            entity.setId(shop.getId());
            entity.setName(shop.getName());
            entity.setLevel(shop.getLevel());
            entity.setIcon(shop.getIcon());
            entity.setEnabled(true);
            shopRepository.save(entity);

            // 保存商店物品
            if (shop.getItems() != null && shopItemRepository != null) {
                for (com.farmgame.backend.model.ShopItem item : shop.getItems()) {
                    GameShopItem shopItem = new GameShopItem();
                    shopItem.setShopId(shop.getId());
                    shopItem.setItemId(item.getId());
                    shopItem.setName(item.getName());
                    shopItem.setPrice((long) item.getPrice());
                    shopItemRepository.save(shopItem);
                }
            }
        }
        System.out.println("✅ 已迁移 " + shops.size() + " 个商店");
    }

    @Transactional
    public void migrateCrops() throws IOException {
        List<CropDefinition> crops = loadJson("data/crop-info.json", new TypeReference<List<CropDefinition>>() {});
        if (crops == null || crops.isEmpty()) {
            System.out.println("⚠️ JSON文件中没有作物数据");
            return;
        }
        int successCount = 0;
        for (CropDefinition crop : crops) {
            try {
                if (crop.getId() <= 0 || crop.getProductId() <= 0) {
                    System.err.println("⚠️ 跳过无效作物: " + crop);
                    continue;
                }
                // 验证产品ID是否存在
                if (itemRepository != null && !itemRepository.existsById(crop.getProductId())) {
                    System.err.println("⚠️ 作物 " + crop.getId() + " 的产品ID " + crop.getProductId() + " 不存在，跳过");
                    continue;
                }
                GameCrop entity = new GameCrop();
                entity.setId(crop.getId());
                entity.setName(crop.getName());
                entity.setType(crop.getType() != null ? crop.getType() : "grass");
                entity.setGrowthTime(crop.getGrowthTime());
                entity.setProductId(crop.getProductId());
                entity.setMinProduct(crop.getMinProduct());
                entity.setMaxProduct(crop.getMaxProduct());
                entity.setLevel(crop.getLevel());
                entity.setUpgradeCost((long) crop.getUpgradeCost());
                entity.setPrice((long) crop.getPrice());
                entity.setIconYoung(crop.getIconYoung() != null ? crop.getIconYoung() : "");
                entity.setIconMature(crop.getIconMature() != null ? crop.getIconMature() : "");
                entity.setEnabled(true);
                cropRepository.save(entity);
                successCount++;
            } catch (Exception e) {
                System.err.println("⚠️ 迁移作物失败 (ID: " + crop.getId() + "): " + e.getMessage());
            }
        }
        System.out.println("✅ 已迁移 " + successCount + "/" + crops.size() + " 个作物");
    }

    private <T> List<T> loadJson(String path, TypeReference<List<T>> type) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new IOException("找不到文件: " + path);
            }
            return objectMapper.readValue(inputStream, type);
        }
    }
}

