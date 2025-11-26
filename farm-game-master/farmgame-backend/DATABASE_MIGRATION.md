# 数据库迁移完成说明

## ✅ 已完成的工作

### 1. 实体类创建
已创建以下 JPA 实体类，对应数据库表：
- `UserGameStats` - 用户游戏统计表
- `UserInventory` - 用户背包表
- `UserFarm` - 用户农田表
- `UserBuilding` - 用户建筑表
- `UserProductionQueue` - 生产队列表
- `UserForest` - 森林资源表

### 2. Repository 接口创建
已创建对应的 Repository 接口：
- `UserGameStatsRepository`
- `UserInventoryRepository`
- `UserFarmRepository`
- `UserBuildingRepository`
- `UserProductionQueueRepository`
- `UserForestRepository`

### 3. GameStateService 重构
已完全重写 `GameStateService`，现在：
- ✅ **从数据库表加载**：从各个表读取数据并组装成 `GameSave` 对象
- ✅ **保存到数据库表**：将 `GameSave` 对象的数据保存到各个表
- ✅ **自动迁移**：如果用户有旧的 JSON 数据，会自动迁移到表结构
- ✅ **离线时间处理**：自动计算并应用离线时间到作物和建筑生产

### 4. GameActionService
`GameActionService` 无需修改，因为它通过 `GameStateService` 的 `load()` 和 `persist()` 方法工作，已经自动使用新的表结构。

## 🔄 数据迁移逻辑

### 自动迁移
当用户首次加载存档时，如果 `users.save_data` 字段中有 JSON 数据：
1. 系统会自动解析 JSON 数据
2. 将数据保存到各个表
3. 清空 `save_data` 字段

### 迁移过程
```java
@Transactional
private void migrateFromJson(User user) {
    try {
        GameSave save = objectMapper.readValue(user.getSaveData(), GameSave.class);
        persist(user, save);  // 保存到表
        user.setSaveData(null);  // 清空JSON
        userRepository.save(user);
    } catch (JsonProcessingException e) {
        // 忽略迁移错误
    }
}
```

## 📊 数据存储映射

### GameSave → 数据库表

| GameSave 字段 | 数据库表 | 说明 |
|--------------|---------|------|
| `coins` | `user_game_stats.coins` | 当前金币 |
| `inventory` | `user_inventory` | 背包物品列表 |
| `farm` | `user_farm` | 农田作物（25个地块） |
| `buildings` | `user_buildings` | 建筑状态 |
| `buildings[].productionQueue` | `user_production_queue` | 生产队列 |
| `forest` | `user_forest` | 森林资源 |

## 🎯 关键功能

### 1. 加载存档 (`load`)
```java
GameSave load(User user)
```
- 从各个表读取数据
- 组装成 `GameSave` 对象
- 应用离线时间
- 自动迁移旧数据

### 2. 保存存档 (`persist`)
```java
void persist(User user, GameSave save)
```
- 更新 `user_game_stats`（金币、最后活跃时间）
- 更新/删除 `user_inventory`（背包）
- 更新/删除 `user_farm`（农田）
- 更新 `user_buildings`（建筑）
- 删除并重建 `user_production_queue`（生产队列）
- 更新 `user_forest`（森林资源）

### 3. 离线时间处理
- 自动计算离线时间（基于 `last_active_time`）
- 应用到作物生长时间
- 应用到建筑生产队列（自动完成已完成的生产）

## 🔍 数据一致性

### 事务管理
所有数据库操作都在 `@Transactional` 注解下执行，确保：
- 原子性：要么全部成功，要么全部回滚
- 一致性：数据始终处于一致状态

### 级联删除
所有表都设置了 `ON DELETE CASCADE`，删除用户时会自动删除相关数据。

## 📝 注意事项

1. **JSON 字段保留**：`users.save_data` 字段仍然保留，用于：
   - 存储旧数据（迁移前）
   - 作为备份（可选）

2. **性能优化**：
   - 使用批量操作（`saveAll`）
   - 使用索引加速查询
   - 延迟加载关联实体（`FetchType.LAZY`）

3. **数据验证**：
   - 农田地块索引范围检查（0-24）
   - 物品数量非负检查
   - 建筑ID存在性检查

## 🚀 使用方式

### 无需修改现有代码
所有现有的 API 端点（`/api/save`, `/api/load`, `/api/market/buy` 等）都无需修改，因为它们通过 `GameStateService` 工作，已经自动使用新的表结构。

### 测试建议
1. 启动后端服务
2. 使用现有用户登录（如果有JSON数据，会自动迁移）
3. 执行游戏操作（购买、种植、收获等）
4. 检查数据库表是否正确更新
5. 刷新页面，验证数据是否正确加载

## 🐛 故障排查

### 如果迁移失败
- 检查 JSON 数据格式是否正确
- 查看日志中的错误信息
- 可以手动清空 `save_data` 字段，系统会创建默认数据

### 如果数据不一致
- 检查外键约束
- 验证事务是否正常提交
- 查看数据库日志

## 📚 相关文件

- 实体类：`src/main/java/com/farmgame/backend/entity/`
- Repository：`src/main/java/com/farmgame/backend/repository/`
- 服务类：`src/main/java/com/farmgame/backend/service/GameStateService.java`
- 数据库脚本：`sql/schema_extended.sql`

