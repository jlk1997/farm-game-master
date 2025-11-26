-- ============================================
-- 游戏配置数据表（替代JSON文件）
-- ============================================

USE farm_game;

-- 1. 物品配置表
CREATE TABLE IF NOT EXISTS game_items (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '物品名称',
    type VARCHAR(50) NOT NULL COMMENT '物品类型',
    level INT NOT NULL DEFAULT 1 COMMENT '等级',
    icon VARCHAR(255) NOT NULL COMMENT '图标路径',
    description TEXT COMMENT '描述',
    buy_price BIGINT NOT NULL DEFAULT 0 COMMENT '购买价格',
    sell_price BIGINT NOT NULL DEFAULT 0 COMMENT '出售价格',
    trade_limit INT NOT NULL DEFAULT 0 COMMENT '交易限制：0=可买卖，1=不能买，2=不能卖，3=不能买卖',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_items_type (type),
    INDEX idx_items_level (level),
    INDEX idx_items_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. 建筑配置表
CREATE TABLE IF NOT EXISTS game_buildings (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '建筑名称',
    level INT NOT NULL DEFAULT 1 COMMENT '等级',
    speed_bonus INT NOT NULL DEFAULT 0 COMMENT '速度加成',
    production_bonus INT NOT NULL DEFAULT 0 COMMENT '产量加成',
    description TEXT COMMENT '描述',
    price BIGINT NOT NULL DEFAULT 0 COMMENT '价格',
    limit_queue INT NOT NULL DEFAULT 3 COMMENT '队列限制',
    icon VARCHAR(255) NOT NULL COMMENT '图标路径',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_buildings_level (level),
    INDEX idx_buildings_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. 生产配方配置表
CREATE TABLE IF NOT EXISTS game_recipes (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '配方名称',
    building_id INT NOT NULL COMMENT '建筑ID',
    production_time INT NOT NULL COMMENT '生产时间（秒）',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (building_id) REFERENCES game_buildings(id) ON DELETE RESTRICT,
    INDEX idx_recipes_building (building_id),
    INDEX idx_recipes_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. 配方材料表
CREATE TABLE IF NOT EXISTS game_recipe_materials (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recipe_id INT NOT NULL COMMENT '配方ID',
    item_id INT NOT NULL COMMENT '物品ID',
    count INT NOT NULL DEFAULT 1 COMMENT '数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recipe_id) REFERENCES game_recipes(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES game_items(id) ON DELETE RESTRICT,
    INDEX idx_materials_recipe (recipe_id),
    INDEX idx_materials_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. 配方产品表
CREATE TABLE IF NOT EXISTS game_recipe_products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recipe_id INT NOT NULL COMMENT '配方ID',
    item_id INT NOT NULL COMMENT '物品ID',
    count INT NOT NULL DEFAULT 1 COMMENT '数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (recipe_id) REFERENCES game_recipes(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id) REFERENCES game_items(id) ON DELETE RESTRICT,
    UNIQUE KEY uk_products_recipe (recipe_id),
    INDEX idx_products_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. 商店配置表
CREATE TABLE IF NOT EXISTS game_shops (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '商店名称',
    level INT NOT NULL DEFAULT 1 COMMENT '等级',
    icon VARCHAR(255) NOT NULL COMMENT '图标路径',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_shops_level (level),
    INDEX idx_shops_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. 商店物品表
CREATE TABLE IF NOT EXISTS game_shop_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    shop_id INT NOT NULL COMMENT '商店ID',
    item_id VARCHAR(100) NOT NULL COMMENT '物品ID（可能是字符串ID）',
    name VARCHAR(100) COMMENT '物品名称',
    price BIGINT NOT NULL DEFAULT 0 COMMENT '价格',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (shop_id) REFERENCES game_shops(id) ON DELETE CASCADE,
    INDEX idx_shop_items_shop (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. 作物配置表
CREATE TABLE IF NOT EXISTS game_crops (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '作物名称',
    type VARCHAR(50) NOT NULL COMMENT '类型：grass/tree',
    growth_time INT NOT NULL COMMENT '生长时间（秒）',
    product_id INT NOT NULL COMMENT '产品ID',
    min_product INT NOT NULL DEFAULT 1 COMMENT '最小产量',
    max_product INT NOT NULL DEFAULT 1 COMMENT '最大产量',
    level INT NOT NULL DEFAULT 1 COMMENT '等级',
    upgrade_cost BIGINT NOT NULL DEFAULT 0 COMMENT '升级成本',
    price BIGINT NOT NULL DEFAULT 0 COMMENT '购买价格',
    icon_young VARCHAR(255) NOT NULL COMMENT '幼苗图标',
    icon_mature VARCHAR(255) NOT NULL COMMENT '成熟图标',
    enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '是否启用',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES game_items(id) ON DELETE RESTRICT,
    INDEX idx_crops_type (type),
    INDEX idx_crops_level (level),
    INDEX idx_crops_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- 数据初始化说明
-- ============================================
-- 1. 执行此脚本创建表结构
-- 2. 运行数据迁移脚本将JSON数据导入数据库
-- 3. 之后可以通过SQL或管理接口修改配置数据
-- 4. GameDataService会自动从数据库加载数据

