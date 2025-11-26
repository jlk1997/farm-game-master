-- ============================================
-- 扩展数据库方案（可选）
-- 如果未来需要排行榜、统计分析等功能，可以使用此方案
-- ============================================

USE farm_game;

-- ============================================
-- 方案A：最小化拆分（推荐）
-- 在users表上添加关键字段和索引，支持排行榜查询
-- ============================================

-- 添加关键统计字段到users表
ALTER TABLE users 
    ADD COLUMN coins BIGINT DEFAULT 888 COMMENT '当前金币',
    ADD COLUMN total_earned BIGINT DEFAULT 0 COMMENT '累计获得金币',
    ADD COLUMN level INT DEFAULT 1 COMMENT '玩家等级',
    ADD COLUMN experience BIGINT DEFAULT 0 COMMENT '玩家经验值',
    ADD COLUMN last_active_time DATETIME NULL COMMENT '最后活跃时间';

-- 添加索引以支持排行榜查询
CREATE INDEX idx_users_coins ON users(coins DESC);
CREATE INDEX idx_users_level ON users(level DESC, experience DESC);
CREATE INDEX idx_users_last_active ON users(last_active_time DESC);

-- ============================================
-- 方案B：完整拆分（大规模应用）
-- 将游戏数据拆分为多个表，支持复杂查询和统计
-- ============================================

-- 1. 用户游戏统计表
CREATE TABLE IF NOT EXISTS user_game_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    coins BIGINT DEFAULT 888 COMMENT '当前金币',
    total_earned BIGINT DEFAULT 0 COMMENT '累计获得金币',
    total_spent BIGINT DEFAULT 0 COMMENT '累计花费金币',
    level INT DEFAULT 1 COMMENT '玩家等级',
    experience BIGINT DEFAULT 0 COMMENT '玩家经验值',
    play_time_seconds BIGINT DEFAULT 0 COMMENT '游戏时长（秒）',
    last_active_time DATETIME NULL COMMENT '最后活跃时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_stats_user_id (user_id),
    INDEX idx_stats_coins (coins DESC),
    INDEX idx_stats_level (level DESC, experience DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. 用户背包表
CREATE TABLE IF NOT EXISTS user_inventory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id INT NOT NULL COMMENT '物品ID',
    count INT NOT NULL DEFAULT 0 COMMENT '数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_inventory_user_item (user_id, item_id),
    INDEX idx_inventory_user_id (user_id),
    INDEX idx_inventory_item_id (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. 用户农田表
CREATE TABLE IF NOT EXISTS user_farm (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    tile_index INT NOT NULL COMMENT '地块索引（0-24）',
    crop_id INT NULL COMMENT '作物ID',
    crop_uuid VARCHAR(36) NULL COMMENT '作物UUID',
    elapsed_time INT DEFAULT 0 COMMENT '已生长时间（秒）',
    fruit_count INT NULL COMMENT '果实数量',
    planted_at DATETIME NULL COMMENT '种植时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_farm_user_tile (user_id, tile_index),
    INDEX idx_farm_user_id (user_id),
    INDEX idx_farm_crop_id (crop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. 用户建筑表
CREATE TABLE IF NOT EXISTS user_buildings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    building_id INT NOT NULL COMMENT '建筑ID',
    level INT DEFAULT 1 COMMENT '建筑等级',
    experience INT DEFAULT 0 COMMENT '建筑经验',
    exp_to_next_level INT DEFAULT 100 COMMENT '升级所需经验',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_buildings_user_building (user_id, building_id),
    INDEX idx_buildings_user_id (user_id),
    INDEX idx_buildings_building_id (building_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. 生产队列表
CREATE TABLE IF NOT EXISTS user_production_queue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    building_id INT NOT NULL COMMENT '建筑ID',
    recipe_id INT NOT NULL COMMENT '配方ID',
    recipe_name VARCHAR(100) NOT NULL COMMENT '配方名称',
    product_id INT NOT NULL COMMENT '产品ID',
    product_count INT NOT NULL COMMENT '产品数量',
    product_icon VARCHAR(255) NULL COMMENT '产品图标',
    remaining_time INT NOT NULL COMMENT '剩余时间（秒）',
    base_time INT NOT NULL COMMENT '基础生产时间（秒）',
    queue_index INT NOT NULL COMMENT '队列索引',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_queue_user_building (user_id, building_id),
    INDEX idx_queue_user_id (user_id),
    INDEX idx_queue_remaining_time (remaining_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. 森林资源表
CREATE TABLE IF NOT EXISTS user_forest (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    wood INT DEFAULT 0 COMMENT '木头数量',
    stone INT DEFAULT 0 COMMENT '石头数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_forest_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. 交易记录表（可选，用于审计和统计）
CREATE TABLE IF NOT EXISTS user_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    transaction_type ENUM('BUY', 'SELL', 'PRODUCE', 'HARVEST', 'GATHER') NOT NULL,
    item_id INT NULL COMMENT '物品ID（如果是物品交易）',
    item_count INT NULL COMMENT '物品数量',
    coins_change BIGINT NOT NULL COMMENT '金币变化（正数为获得，负数为花费）',
    coins_after BIGINT NOT NULL COMMENT '交易后金币数量',
    description VARCHAR(255) NULL COMMENT '交易描述',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_transactions_user_id (user_id),
    INDEX idx_transactions_type (transaction_type),
    INDEX idx_transactions_created_at (created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 8. 成就系统表（可选）
CREATE TABLE IF NOT EXISTS user_achievements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    achievement_id INT NOT NULL COMMENT '成就ID',
    achievement_name VARCHAR(100) NOT NULL COMMENT '成就名称',
    progress INT DEFAULT 0 COMMENT '进度',
    completed BOOLEAN DEFAULT FALSE COMMENT '是否完成',
    completed_at DATETIME NULL COMMENT '完成时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_achievements_user_achievement (user_id, achievement_id),
    INDEX idx_achievements_user_id (user_id),
    INDEX idx_achievements_completed (completed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- 使用说明
-- ============================================
-- 
-- 方案A（最小化拆分）：
--   1. 执行前5行ALTER TABLE语句
--   2. 在保存存档时，同时更新users表的coins、level等字段
--   3. 支持基本的排行榜查询
--
-- 方案B（完整拆分）：
--   1. 执行所有CREATE TABLE语句
--   2. 需要重写GameStateService，改为操作多个表
--   3. 支持复杂的查询和统计分析
--   4. 可以保留save_data字段作为备份，或完全移除
--
-- 迁移建议：
--   1. 先实施方案A，验证效果
--   2. 如果需求增长，再逐步迁移到方案B
--   3. 可以编写数据迁移脚本，将JSON数据导入到新表

