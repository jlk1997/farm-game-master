-- ============================================
-- 数据库状态检查脚本
-- 用于检查表结构、数据完整性和潜在问题
-- ============================================

USE farm_game;

-- 1. 检查所有表
SELECT '=== 数据库表列表 ===' as info;
SELECT TABLE_NAME, 
       TABLE_ROWS as '行数',
       ROUND((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024, 2) as '大小(MB)'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'farm_game'
ORDER BY TABLE_NAME;

-- 2. 检查 users 表的 save_data 字段使用情况
SELECT '=== users.save_data 字段检查 ===' as info;
SELECT 
    COUNT(*) as '总用户数',
    COUNT(CASE WHEN save_data IS NOT NULL AND save_data != '' THEN 1 END) as '有JSON数据的用户',
    COUNT(CASE WHEN save_data IS NULL OR save_data = '' THEN 1 END) as '无JSON数据的用户'
FROM users;

-- 3. 检查用户数据完整性
SELECT '=== 用户数据完整性检查 ===' as info;
SELECT 
    u.id,
    u.username,
    CASE WHEN s.user_id IS NULL THEN '❌ 缺少统计' ELSE '✅ 有统计' END as stats_status,
    CASE WHEN COUNT(DISTINCT i.id) = 0 THEN '❌ 无背包' ELSE CONCAT('✅ ', COUNT(DISTINCT i.id), '物品') END as inventory_status,
    CASE WHEN COUNT(DISTINCT f.id) = 0 THEN '❌ 无农田' ELSE CONCAT('✅ ', COUNT(DISTINCT f.id), '作物') END as farm_status,
    CASE WHEN COUNT(DISTINCT b.id) = 0 THEN '❌ 无建筑' ELSE CONCAT('✅ ', COUNT(DISTINCT b.id), '建筑') END as building_status
FROM users u
LEFT JOIN user_game_stats s ON u.id = s.user_id
LEFT JOIN user_inventory i ON u.id = i.user_id
LEFT JOIN user_farm f ON u.id = f.user_id
LEFT JOIN user_buildings b ON u.id = b.user_id
GROUP BY u.id, u.username, s.user_id
ORDER BY u.id;

-- 4. 检查配置数据完整性
SELECT '=== 配置数据完整性检查 ===' as info;
SELECT 
    'game_items' as table_name,
    COUNT(*) as count,
    COUNT(CASE WHEN enabled = 1 THEN 1 END) as enabled_count
FROM game_items
UNION ALL
SELECT 
    'game_buildings' as table_name,
    COUNT(*) as count,
    COUNT(CASE WHEN enabled = 1 THEN 1 END) as enabled_count
FROM game_buildings
UNION ALL
SELECT 
    'game_recipes' as table_name,
    COUNT(*) as count,
    COUNT(CASE WHEN enabled = 1 THEN 1 END) as enabled_count
FROM game_recipes
UNION ALL
SELECT 
    'game_crops' as table_name,
    COUNT(*) as count,
    COUNT(CASE WHEN enabled = 1 THEN 1 END) as enabled_count
FROM game_crops
UNION ALL
SELECT 
    'game_shops' as table_name,
    COUNT(*) as count,
    COUNT(CASE WHEN enabled = 1 THEN 1 END) as enabled_count
FROM game_shops;

-- 5. 检查外键关系
SELECT '=== 外键关系检查 ===' as info;
SELECT 
    TABLE_NAME,
    COLUMN_NAME,
    REFERENCED_TABLE_NAME,
    REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'farm_game'
  AND REFERENCED_TABLE_NAME IS NOT NULL
ORDER BY TABLE_NAME, COLUMN_NAME;

-- 6. 检查是否有孤立数据（外键引用不存在的数据）
SELECT '=== 孤立数据检查 ===' as info;

-- 检查 user_game_stats 中的孤立用户
SELECT 'user_game_stats 中的孤立用户' as issue, COUNT(*) as count
FROM user_game_stats s
LEFT JOIN users u ON s.user_id = u.id
WHERE u.id IS NULL

UNION ALL

-- 检查 user_inventory 中的孤立用户
SELECT 'user_inventory 中的孤立用户' as issue, COUNT(*) as count
FROM user_inventory i
LEFT JOIN users u ON i.user_id = u.id
WHERE u.id IS NULL

UNION ALL

-- 检查 user_farm 中的孤立用户
SELECT 'user_farm 中的孤立用户' as issue, COUNT(*) as count
FROM user_farm f
LEFT JOIN users u ON f.user_id = u.id
WHERE u.id IS NULL

UNION ALL

-- 检查 user_farm 中的无效作物ID
SELECT 'user_farm 中的无效作物ID' as issue, COUNT(*) as count
FROM user_farm f
LEFT JOIN game_crops c ON f.crop_id = c.id
WHERE f.crop_id IS NOT NULL AND c.id IS NULL

UNION ALL

-- 检查 user_inventory 中的无效物品ID
SELECT 'user_inventory 中的无效物品ID' as issue, COUNT(*) as count
FROM user_inventory i
LEFT JOIN game_items it ON i.item_id = it.id
WHERE i.item_id IS NOT NULL AND it.id IS NULL;

-- 7. 表使用情况统计
SELECT '=== 表使用情况统计 ===' as info;
SELECT 
    'users' as table_name,
    COUNT(*) as record_count
FROM users
UNION ALL
SELECT 
    'user_game_stats' as table_name,
    COUNT(*) as record_count
FROM user_game_stats
UNION ALL
SELECT 
    'user_inventory' as table_name,
    COUNT(*) as record_count
FROM user_inventory
UNION ALL
SELECT 
    'user_farm' as table_name,
    COUNT(*) as record_count
FROM user_farm
UNION ALL
SELECT 
    'user_buildings' as table_name,
    COUNT(*) as record_count
FROM user_buildings
UNION ALL
SELECT 
    'user_production_queue' as table_name,
    COUNT(*) as record_count
FROM user_production_queue
UNION ALL
SELECT 
    'user_forest' as table_name,
    COUNT(*) as record_count
FROM user_forest
UNION ALL
SELECT 
    'user_transactions' as table_name,
    COUNT(*) as record_count
FROM user_transactions
UNION ALL
SELECT 
    'user_achievements' as table_name,
    COUNT(*) as record_count
FROM user_achievements;

