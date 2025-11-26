# 游戏配置数据数据库化说明

## 📋 概述

游戏配置数据（物品、建筑、配方、商店、作物）已从JSON文件迁移到MySQL数据库，支持动态配置管理。

## 🗄️ 数据库表结构

### 核心表

1. **game_items** - 物品配置表
   - 存储所有游戏物品的定义（ID、名称、类型、价格等）
   - 被配方、作物等表引用

2. **game_buildings** - 建筑配置表
   - 存储所有建筑的定义（ID、名称、等级、加成等）
   - 被配方表引用

3. **game_recipes** - 生产配方配置表
   - 存储生产配方的定义
   - 关联 `game_recipe_materials`（材料）和 `game_recipe_products`（产品）

4. **game_shops** - 商店配置表
   - 存储商店的定义
   - 关联 `game_shop_items`（商店物品）

5. **game_crops** - 作物配置表
   - 存储作物的定义（生长时间、产量等）

### 关联表

- **game_recipe_materials** - 配方材料表（多对多）
- **game_recipe_products** - 配方产品表（一对一）
- **game_shop_items** - 商店物品表（一对多）

## 🚀 使用流程

### 1. 创建表结构

```bash
mysql -u root -p farm_game < farmgame-backend/sql/schema_game_config.sql
```

### 2. 自动数据迁移

应用启动时会自动检测：
- 如果数据库表为空，自动从JSON文件导入数据
- 如果数据库表已有数据，跳过迁移

### 3. 数据加载机制

`GameDataService` 按以下优先级加载：
1. **优先从数据库加载**：如果数据库表中有数据
2. **回退到JSON文件**：如果数据库表为空（向后兼容）

## 🔧 管理配置

### 通过SQL直接修改

```sql
-- 修改物品价格
UPDATE game_items SET buy_price = 1000 WHERE id = 20401;

-- 禁用某个建筑
UPDATE game_buildings SET enabled = FALSE WHERE id = 30001;

-- 修改作物生长时间
UPDATE game_crops SET growth_time = 3600 WHERE id = 10001;
```

### 通过API刷新配置

```bash
# 刷新配置（重新从数据库加载）
POST /api/admin/config/refresh

# 查看配置统计
POST /api/admin/config/stats
```

## ⚠️ 注意事项

### 外键约束

数据库表设置了外键约束，确保数据一致性：
- `game_recipes.building_id` → `game_buildings.id`
- `game_recipe_materials.item_id` → `game_items.id`
- `game_recipe_products.item_id` → `game_items.id`
- `game_crops.product_id` → `game_items.id`

**重要**：删除或修改被引用的数据前，请先检查依赖关系。

### 迁移顺序

数据迁移按以下顺序执行（确保外键约束）：
1. 物品（game_items）
2. 建筑（game_buildings）
3. 配方（game_recipes + 材料 + 产品）
4. 商店（game_shops + 商店物品）
5. 作物（game_crops）

### 数据验证

迁移服务会自动验证：
- 必填字段（ID、名称等）
- 外键引用（确保引用的ID存在）
- 数据完整性

## 🔄 热更新

修改数据库配置后，可以通过以下方式使配置生效：

1. **重启应用**（推荐，确保一致性）
2. **调用刷新接口**：`POST /api/admin/config/refresh`

## 📊 数据统计

查看当前配置数据统计：

```bash
curl -X POST http://localhost:8080/api/admin/config/stats
```

返回示例：
```json
{
  "success": true,
  "stats": {
    "items": 150,
    "buildings": 20,
    "recipes": 50,
    "shops": 5,
    "crops": 30
  }
}
```

## 🐛 故障排查

### 问题：迁移失败

**原因**：
- JSON文件格式错误
- 外键引用不存在
- 数据库连接失败

**解决**：
1. 检查JSON文件格式
2. 确保被引用的数据已存在
3. 检查数据库连接配置

### 问题：配置未生效

**原因**：
- 配置已修改但未刷新
- 数据库表为空，仍在使用JSON

**解决**：
1. 调用刷新接口或重启应用
2. 检查数据库表是否有数据

### 问题：外键约束错误

**原因**：
- 尝试删除被引用的数据
- 引用的ID不存在

**解决**：
1. 先删除或修改依赖项
2. 确保引用的ID存在

## 📝 最佳实践

1. **备份数据**：修改配置前先备份数据库
2. **测试环境**：先在测试环境验证配置
3. **版本控制**：重要配置变更记录到版本控制
4. **监控日志**：关注应用启动日志中的迁移信息
5. **定期检查**：定期检查配置数据的完整性

## 🔗 相关文件

- `schema_game_config.sql` - 数据库表结构
- `GameDataService.java` - 数据加载服务
- `GameDataMigrationService.java` - 数据迁移服务
- `GameConfigController.java` - 配置管理接口

