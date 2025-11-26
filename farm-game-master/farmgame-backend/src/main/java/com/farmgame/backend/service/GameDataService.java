package com.farmgame.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.farmgame.backend.entity.GameBuilding;
import com.farmgame.backend.entity.GameCrop;
import com.farmgame.backend.entity.GameItem;
import com.farmgame.backend.entity.GameRecipe;
import com.farmgame.backend.entity.GameRecipeMaterial;
import com.farmgame.backend.entity.GameShop;
import com.farmgame.backend.entity.GameShopItem;
import com.farmgame.backend.model.BuildingDefinition;
import com.farmgame.backend.model.CropDefinition;
import com.farmgame.backend.model.ItemDefinition;
import com.farmgame.backend.model.ProductionRecipe;
import com.farmgame.backend.model.RecipeMaterial;
import com.farmgame.backend.model.RecipeProduct;
import com.farmgame.backend.model.ShopDefinition;
import com.farmgame.backend.model.ShopItem;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class GameDataService {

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

    private Map<Integer, ItemDefinition> itemMap;
    private Map<Integer, BuildingDefinition> buildingMap;
    private Map<Integer, ProductionRecipe> recipeMap;
    private Map<Integer, CropDefinition> cropMap;
    private List<ShopDefinition> shops;
    private List<CropDefinition> crops;

    public GameDataService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    private boolean initialized = false;

    @PostConstruct
    public void init() throws IOException {
        // 延迟初始化，等待迁移完成
        initializeIfNeeded();
    }

    /**
     * 重新加载配置数据（支持热更新）
     */
    public synchronized void reload() throws IOException {
        initialized = false;
        initializeIfNeeded();
    }

    private synchronized void initializeIfNeeded() throws IOException {
        if (initialized) {
            return;
        }
        // 优先从数据库加载，如果数据库为空则从JSON加载
        loadFromDatabaseOrJson();
        initialized = true;
    }

    private void loadFromDatabaseOrJson() throws IOException {
        // 尝试从数据库加载物品
        if (itemRepository != null && itemRepository.count() > 0) {
            List<GameItem> dbItems = itemRepository.findByEnabledTrue();
            this.itemMap = dbItems.stream()
                    .map(this::convertItem)
                    .collect(Collectors.toMap(ItemDefinition::getId, Function.identity()));
            System.out.println("✅ 从数据库加载了 " + dbItems.size() + " 个物品配置");
        } else {
            // 从JSON加载
            List<ItemDefinition> jsonItems = loadList(objectMapper, "data/item-info.json", 
                    new TypeReference<List<ItemDefinition>>() {});
            this.itemMap = jsonItems.stream()
                    .collect(Collectors.toMap(ItemDefinition::getId, Function.identity()));
            System.out.println("📄 从JSON加载了 " + jsonItems.size() + " 个物品配置");
        }

        // 尝试从数据库加载建筑
        if (buildingRepository != null && buildingRepository.count() > 0) {
            List<GameBuilding> dbBuildings = buildingRepository.findByEnabledTrue();
            this.buildingMap = dbBuildings.stream()
                    .map(this::convertBuilding)
                    .collect(Collectors.toMap(BuildingDefinition::getId, Function.identity()));
            System.out.println("✅ 从数据库加载了 " + dbBuildings.size() + " 个建筑配置");
        } else {
            List<BuildingDefinition> jsonBuildings = loadList(objectMapper, "data/building-info.json",
                    new TypeReference<List<BuildingDefinition>>() {});
            this.buildingMap = jsonBuildings.stream()
                    .collect(Collectors.toMap(BuildingDefinition::getId, Function.identity()));
            System.out.println("📄 从JSON加载了 " + jsonBuildings.size() + " 个建筑配置");
        }

        // 尝试从数据库加载配方
        if (recipeRepository != null && recipeRepository.count() > 0) {
            List<GameRecipe> dbRecipes = recipeRepository.findByEnabledTrue();
            this.recipeMap = dbRecipes.stream()
                    .map(this::convertRecipe)
                    .collect(Collectors.toMap(ProductionRecipe::getId, Function.identity()));
            System.out.println("✅ 从数据库加载了 " + dbRecipes.size() + " 个配方配置");
        } else {
            List<ProductionRecipe> jsonRecipes = loadList(objectMapper, "data/production-recipes.json",
                    new TypeReference<List<ProductionRecipe>>() {});
            this.recipeMap = jsonRecipes.stream()
                    .collect(Collectors.toMap(ProductionRecipe::getId, Function.identity()));
            System.out.println("📄 从JSON加载了 " + jsonRecipes.size() + " 个配方配置");
        }

        // 尝试从数据库加载商店
        if (shopRepository != null && shopRepository.count() > 0) {
            List<GameShop> dbShops = shopRepository.findByEnabledTrue();
            this.shops = dbShops.stream()
                    .map(this::convertShop)
                    .collect(Collectors.toList());
            System.out.println("✅ 从数据库加载了 " + dbShops.size() + " 个商店配置");
        } else {
            this.shops = loadList(objectMapper, "data/shop-list.json",
                    new TypeReference<List<ShopDefinition>>() {});
            System.out.println("📄 从JSON加载了 " + shops.size() + " 个商店配置");
        }

        // 尝试从数据库加载作物
        if (cropRepository != null && cropRepository.count() > 0) {
            List<GameCrop> dbCrops = cropRepository.findByEnabledTrue();
            List<CropDefinition> cropList = dbCrops.stream()
                    .map(this::convertCrop)
                    .collect(Collectors.toList());
            this.cropMap = cropList.stream()
                    .collect(Collectors.toMap(CropDefinition::getId, Function.identity()));
            this.crops = cropList;
            System.out.println("✅ 从数据库加载了 " + dbCrops.size() + " 个作物配置");
        } else {
            List<CropDefinition> cropList = loadList(objectMapper, "data/crop-info.json",
                    new TypeReference<List<CropDefinition>>() {});
            this.cropMap = cropList.stream()
                    .collect(Collectors.toMap(CropDefinition::getId, Function.identity()));
            this.crops = cropList;
            System.out.println("📄 从JSON加载了 " + cropList.size() + " 个作物配置");
        }
    }

    // 转换方法：数据库实体 -> 模型对象
    private ItemDefinition convertItem(GameItem entity) {
        ItemDefinition def = new ItemDefinition();
        def.setId(entity.getId());
        def.setName(entity.getName());
        def.setType(entity.getType());
        def.setLevel(entity.getLevel());
        def.setIcon(entity.getIcon());
        def.setDesc(entity.getDescription());
        def.setBuyPrice(entity.getBuyPrice());
        def.setSellPrice(entity.getSellPrice());
        def.setTradeLimit(entity.getTradeLimit());
        return def;
    }

    private BuildingDefinition convertBuilding(GameBuilding entity) {
        BuildingDefinition def = new BuildingDefinition();
        def.setId(entity.getId());
        def.setName(entity.getName());
        def.setLevel(entity.getLevel());
        def.setSpeedBonus(entity.getSpeedBonus().doubleValue());
        def.setProductionBonus(entity.getProductionBonus().doubleValue());
        def.setDescription(entity.getDescription());
        def.setPrice(entity.getPrice().intValue());
        def.setLimitQueue(entity.getLimitQueue());
        def.setIcon(entity.getIcon());
        return def;
    }

    private ProductionRecipe convertRecipe(GameRecipe entity) {
        ProductionRecipe recipe = new ProductionRecipe();
        recipe.setId(entity.getId());
        recipe.setName(entity.getName());
        recipe.setBuildingId(entity.getBuildingId());
        recipe.setProductionTime(entity.getProductionTime());

        // 加载材料
        if (materialRepository != null) {
            List<GameRecipeMaterial> materials = materialRepository.findByRecipeId(entity.getId());
            recipe.setMaterials(materials.stream()
                    .map(m -> {
                        RecipeMaterial rm = new RecipeMaterial();
                        rm.setId(m.getItemId());
                        rm.setCount(m.getCount());
                        return rm;
                    })
                    .collect(Collectors.toList()));
        }

        // 加载产品
        if (productRepository != null) {
            productRepository.findByRecipeId(entity.getId()).ifPresent(p -> {
                RecipeProduct rp = new RecipeProduct();
                rp.setId(p.getItemId());
                rp.setCount(p.getCount());
                recipe.setProduct(rp);
            });
        }

        return recipe;
    }

    private ShopDefinition convertShop(GameShop entity) {
        ShopDefinition shop = new ShopDefinition();
        shop.setId(entity.getId());
        shop.setName(entity.getName());
        shop.setLevel(entity.getLevel());
        shop.setIcon(entity.getIcon());

        // 加载商店物品
        if (shopItemRepository != null) {
            List<GameShopItem> items = shopItemRepository.findByShopId(entity.getId());
            shop.setItems(items.stream()
                    .map(i -> {
                        ShopItem si = new ShopItem();
                        si.setId(i.getItemId());
                        si.setName(i.getName());
                        si.setPrice(i.getPrice().intValue());
                        return si;
                    })
                    .collect(Collectors.toList()));
        }

        return shop;
    }

    private CropDefinition convertCrop(GameCrop entity) {
        CropDefinition def = new CropDefinition();
        def.setId(entity.getId());
        def.setName(entity.getName());
        def.setType(entity.getType());
        def.setGrowthTime(entity.getGrowthTime());
        def.setProductId(entity.getProductId());
        def.setMinProduct(entity.getMinProduct());
        def.setMaxProduct(entity.getMaxProduct());
        def.setLevel(entity.getLevel());
        def.setUpgradeCost(entity.getUpgradeCost() != null ? entity.getUpgradeCost().intValue() : 0);
        def.setPrice(entity.getPrice() != null ? entity.getPrice().intValue() : 0);
        def.setIconYoung(entity.getIconYoung());
        def.setIconMature(entity.getIconMature());
        return def;
    }

    private <T> List<T> loadList(ObjectMapper mapper, String path, TypeReference<List<T>> type) throws IOException {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path)) {
            if (inputStream == null) {
                return Collections.emptyList();
            }
            return mapper.readValue(inputStream, type);
        }
    }

    // 确保在使用前已初始化
    private void ensureInitialized() {
        if (!initialized) {
            try {
                initializeIfNeeded();
            } catch (IOException e) {
                throw new RuntimeException("初始化游戏数据失败", e);
            }
        }
    }

    public Optional<ItemDefinition> findItem(int id) {
        ensureInitialized();
        return Optional.ofNullable(itemMap.get(id));
    }

    public List<ItemDefinition> getAllItems() {
        ensureInitialized();
        return new ArrayList<>(itemMap.values());
    }

    public Optional<BuildingDefinition> findBuilding(int id) {
        ensureInitialized();
        return Optional.ofNullable(buildingMap.get(id));
    }

    public Optional<ProductionRecipe> findRecipe(int id) {
        ensureInitialized();
        return Optional.ofNullable(recipeMap.get(id));
    }

    public List<ProductionRecipe> getAllRecipes() {
        ensureInitialized();
        return new ArrayList<>(recipeMap.values());
    }

    public List<BuildingDefinition> getAllBuildings() {
        ensureInitialized();
        return new ArrayList<>(buildingMap.values());
    }

    public List<ShopDefinition> getShops() {
        ensureInitialized();
        return shops;
    }

    public List<CropDefinition> getCrops() {
        ensureInitialized();
        return crops;
    }

    public Optional<CropDefinition> findCrop(Integer id) {
        ensureInitialized();
        return Optional.ofNullable(cropMap.get(id));
    }
}
