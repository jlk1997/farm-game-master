# 数据库表结构分析报告

## 📊 当前数据库表列表

### 游戏配置表（静态数据 - 8个表）

| 表名 | 作用 | 说明 |
|------|------|------|
| `game_items` | 物品配置 | 存储所有游戏物品的定义（ID、名称、价格、类型等） |
| `game_buildings` | 建筑配置 | 存储所有建筑的定义（ID、名称、等级、加成等） |
| `game_recipes` | 配方配置 | 存储生产配方的定义 |
| `game_recipe_materials` | 配方材料 | 配方的材料列表（多对多关系） |
| `game_recipe_products` | 配方产品 | 配方的产品（一对一关系） |
| `game_shops` | 商店配置 | 存储商店的定义 |
| `game_shop_items` | 商店物品 | 商店出售的物品列表 |
| `game_crops` | 作物配置 | 存储作物的定义（生长时间、产量等） |

### 用户数据表（动态数据 - 9个表）

| 表名 | 作用 | 说明 |
|------|------|------|
| `users` | 用户表 | 存储用户基本信息（用户名、密码哈希） |
| `user_game_stats` | 用户游戏统计 | 存储用户金币、等级、经验等统计数据 |
| `user_inventory` | 用户背包 | 存储用户拥有的物品及数量 |
| `user_farm` | 用户农田 | 存储用户农田中种植的作物 |
| `user_buildings` | 用户建筑 | 存储用户拥有的建筑 |
| `user_production_queue` | 用户生产队列 | 存储用户建筑的生产任务队列 |
| `user_forest` | 用户森林 | 存储用户森林资源（木材、石头等） |
| `user_transactions` | 用户交易记录 | 存储用户的交易历史（可选） |
| `user_achievements` | 用户成就 | 存储用户成就数据（可选） |

## ⚠️ 潜在问题分析

### 1. 数据存储方式重复

**问题**：
- `users` 表中有 `save_data` 字段（LONGTEXT），这是旧的JSON存储方式
- 同时存在新的拆分表（`user_game_stats`, `user_inventory` 等）

**影响**：
- 数据可能同时存储在两种方式中
- 可能导致数据不一致
- 浪费存储空间

**建议**：
- 如果已迁移到新表，可以清空 `users.save_data` 字段
- 或者完全移除该字段（需要确认迁移完成）

### 2. 表结构检查

需要确认以下表是否存在且结构正确：

#### 必需表（核心功能）
- ✅ `users` - 用户认证
- ✅ `user_game_stats` - 游戏统计
- ✅ `user_inventory` - 背包
- ✅ `user_farm` - 农田
- ✅ `user_buildings` - 建筑
- ✅ `user_production_queue` - 生产队列
- ✅ `user_forest` - 森林资源

#### 可选表（扩展功能）
- ⚠️ `user_transactions` - 交易记录（如果不需要可以删除）
- ⚠️ `user_achievements` - 成就系统（如果不需要可以删除）

## 🔍 详细表结构说明

### 用户相关表

#### `users` 表
- **作用**：用户认证和基本信息
- **字段**：
  - `id` - 用户ID（主键）
  - `username` - 用户名（唯一）
  - `password_hash` - 密码哈希
  - `save_data` - **旧字段，建议清理**

#### `user_game_stats` 表
- **作用**：存储用户游戏统计数据
- **关键字段**：
  - `user_id` - 用户ID（外键）
  - `coins` - 当前金币
  - `level` - 玩家等级
  - `experience` - 经验值
  - `last_active_time` - 最后活跃时间

#### `user_inventory` 表
- **作用**：存储用户背包物品
- **关键字段**：
  - `user_id` - 用户ID（外键）
  - `item_id` - 物品ID
  - `count` - 数量

#### `user_farm` 表
- **作用**：存储用户农田作物
- **关键字段**：
  - `user_id` - 用户ID（外键）
  - `crop_id` - 作物ID
  - `tile_index` - 地块索引（0-24）
  - `elapsed_time` - 已生长时间
  - `fruit_count` - 果实数量

#### `user_buildings` 表
- **作用**：存储用户拥有的建筑
- **关键字段**：
  - `user_id` - 用户ID（外键）
  - `building_id` - 建筑ID
  - `level` - 建筑等级
  - `position_x`, `position_y` - 建筑位置

#### `user_production_queue` 表
- **作用**：存储建筑生产队列
- **关键字段**：
  - `user_id` - 用户ID（外键）
  - `building_id` - 建筑ID
  - `recipe_id` - 配方ID
  - `remaining_time` - 剩余时间
  - `queue_index` - 队列索引

#### `user_forest` 表
- **作用**：存储用户森林资源
- **关键字段**：
  - `user_id` - 用户ID（外键）
  - `wood` - 木材数量
  - `stone` - 石头数量

### 配置相关表

所有 `game_*` 表都是静态配置数据，用于定义游戏规则，不存储用户数据。

## 🛠️ 清理建议

### 1. 清理 `users.save_data` 字段

如果已完全迁移到新表结构，可以：

```sql
-- 检查是否有数据
SELECT id, username, LENGTH(save_data) as data_length 
FROM users 
WHERE save_data IS NOT NULL AND save_data != '';

-- 如果确认已迁移，清空字段
UPDATE users SET save_data = NULL WHERE save_data IS NOT NULL;

-- 或者删除字段（需要确认）
-- ALTER TABLE users DROP COLUMN save_data;
```

### 2. 删除未使用的表

如果不需要以下功能，可以删除对应表：

```sql
-- 删除交易记录表（如果不需要）
DROP TABLE IF EXISTS user_transactions;

-- 删除成就表（如果不需要）
DROP TABLE IF EXISTS user_achievements;
```

### 3. 验证数据完整性

```sql
-- 检查是否有用户数据
SELECT COUNT(*) as user_count FROM users;
SELECT COUNT(*) as stats_count FROM user_game_stats;
SELECT COUNT(*) as inventory_count FROM user_inventory;

-- 检查数据一致性
SELECT u.id, u.username, 
       CASE WHEN s.user_id IS NULL THEN '缺少统计' ELSE '正常' END as stats_status,
       CASE WHEN COUNT(i.id) = 0 THEN '无背包' ELSE CONCAT(COUNT(i.id), '物品') END as inventory_status
FROM users u
LEFT JOIN user_game_stats s ON u.id = s.user_id
LEFT JOIN user_inventory i ON u.id = i.user_id
GROUP BY u.id, u.username, s.user_id;
```

## ✅ 总结

### 当前状态
- ✅ 数据库表结构完整
- ✅ 配置表和用户表分离清晰
- ⚠️ `users.save_data` 字段可能冗余（需要确认是否已迁移）

### 建议操作
1. **确认迁移状态**：检查 `users.save_data` 是否还有数据
2. **清理冗余字段**：如果已迁移，清空或删除 `save_data` 字段
3. **删除未使用表**：如果不需要交易记录和成就，可以删除对应表
4. **验证数据一致性**：确保所有用户数据都在新表中

