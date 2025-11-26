-- ============================================
-- 数据库清理脚本
-- 用于清理冗余数据和未使用的表
-- ⚠️ 执行前请先备份数据库！
-- ============================================

USE farm_game;

-- ============================================
-- 1. 清理 users 表的 save_data 字段
-- ============================================
-- 注意：只有在确认所有数据已迁移到新表后才能执行

-- 检查是否有数据
SELECT '=== 检查 save_data 字段 ===' as step;
SELECT 
    COUNT(*) as total_users,
    COUNT(CASE WHEN save_data IS NOT NULL AND save_data != '' THEN 1 END) as users_with_json_data,
    COUNT(CASE WHEN save_data IS NULL OR save_data = '' THEN 1 END) as users_without_json_data
FROM users;

-- 如果确认已迁移，可以执行以下操作：

-- 选项1：清空 save_data 字段（保留字段）
-- UPDATE users SET save_data = NULL WHERE save_data IS NOT NULL;

-- 选项2：删除 save_data 字段（完全移除）
-- ALTER TABLE users DROP COLUMN save_data;

-- ============================================
-- 2. 删除未使用的表（可选）
-- ============================================

-- 检查表是否有数据
SELECT '=== 检查可选表的数据 ===' as step;
SELECT 
    'user_transactions' as table_name,
    COUNT(*) as record_count
FROM user_transactions
UNION ALL
SELECT 
    'user_achievements' as table_name,
    COUNT(*) as record_count
FROM user_achievements;

-- 如果不需要交易记录功能，可以删除：
-- DROP TABLE IF EXISTS user_transactions;

-- 如果不需要成就功能，可以删除：
-- DROP TABLE IF EXISTS user_achievements;

-- ============================================
-- 3. 清理孤立数据
-- ============================================

-- 清理 user_game_stats 中的孤立记录
-- DELETE FROM user_game_stats 
-- WHERE user_id NOT IN (SELECT id FROM users);

-- 清理 user_inventory 中的孤立记录
-- DELETE FROM user_inventory 
-- WHERE user_id NOT IN (SELECT id FROM users);

-- 清理 user_farm 中的孤立记录
-- DELETE FROM user_farm 
-- WHERE user_id NOT IN (SELECT id FROM users);

-- 清理 user_buildings 中的孤立记录
-- DELETE FROM user_buildings 
-- WHERE user_id NOT IN (SELECT id FROM users);

-- 清理 user_production_queue 中的孤立记录
-- DELETE FROM user_production_queue 
-- WHERE user_id NOT IN (SELECT id FROM users);

-- 清理 user_forest 中的孤立记录
-- DELETE FROM user_forest 
-- WHERE user_id NOT IN (SELECT id FROM users);

-- ============================================
-- 4. 优化表（可选）
-- ============================================

-- 优化所有表（回收空间，更新统计信息）
-- OPTIMIZE TABLE users;
-- OPTIMIZE TABLE user_game_stats;
-- OPTIMIZE TABLE user_inventory;
-- OPTIMIZE TABLE user_farm;
-- OPTIMIZE TABLE user_buildings;
-- OPTIMIZE TABLE user_production_queue;
-- OPTIMIZE TABLE user_forest;
-- OPTIMIZE TABLE game_items;
-- OPTIMIZE TABLE game_buildings;
-- OPTIMIZE TABLE game_recipes;
-- OPTIMIZE TABLE game_crops;
-- OPTIMIZE TABLE game_shops;

-- ============================================
-- 5. 重建索引（可选）
-- ============================================

-- 如果需要，可以重建索引以提高性能
-- ALTER TABLE users ENGINE=InnoDB;
-- ALTER TABLE user_game_stats ENGINE=InnoDB;
-- ALTER TABLE user_inventory ENGINE=InnoDB;
-- ALTER TABLE user_farm ENGINE=InnoDB;
-- ALTER TABLE user_buildings ENGINE=InnoDB;
-- ALTER TABLE user_production_queue ENGINE=InnoDB;
-- ALTER TABLE user_forest ENGINE=InnoDB;

