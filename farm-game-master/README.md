
# VueFarmGame

[![AGPLv3 License](https://img.shields.io/badge/License-AGPL_v3-blue.svg)](https://www.gnu.org/licenses/agpl-3.0)

**许可证声明**  
本项目采用 **GNU Affero General Public License v3.0 (AGPLv3)**。  
- ✅ 允许：自由使用、修改、分发  
- 🔄 要求：衍生作品必须开源并保持相同许可证  
- 🌐 网络服务：若提供基于本项目的在线服务，必须公开修改后的源代码

**网络服务特别说明** 

若你将本项目用于提供在线服务（如 Web API、SaaS 平台），必须：
- 向所有用户公开修改后的源代码  
- 在服务显著位置提供源码获取方式（如页面底部链接）


**⚠️补充说明**  
本项目使用的图片资源来源于互联网，仅供学习与研究使用，不涉及商业用途。

VueFarmGame：一个基于 **Vue3 + Phaser** 开发的农场模拟游戏。
玩家可以体验种植、收获、背包管理、商店交易以及家园建设等玩法。

## ✨ 功能特性

* 🌱 **种植系统**

  * 播种、成长、收获完整流程
  * 不同作物拥有各自的成长周期
![bp](./doc/1.png "bp")
* 🧺 **背包系统**

  * 查看和出售已有物品
  * 支持数量堆叠
![bp](./doc/4.png "bp")
* 🏪 **商店系统**

  * 购买物资
![bp](./doc/3.png "bp")
* 🏡 **家园系统**

  * 丰富的生产建筑
  * 存档与加载机制
![bp](./doc/2.png "bp")
* 🎮 **交互体验**

  * 采用 **Phaser** 实现流畅的 2D 动画与碰撞逻辑
  * 使用 **Vue3** 构建 UI（背包、商店、菜单等）
  * **TailwindCSS** 提供快速样式开发和响应式布局
  * **Element Plus** 作为 UI 组件库，提升交互体验（对话框、菜单、表单等）

## 🛠 技术栈

* [Vue3](https://vuejs.org/) — 前端框架
* [Phaser](https://phaser.io/) — 2D 游戏引擎
* [TailwindCSS](https://tailwindcss.com/) — 原子化 CSS 框架
* [Element Plus](https://element-plus.org/) — Vue3 组件库

## 📦 本地运行

> 前端仍为 Vue3 + Vue CLI，后端已替换为 Java Spring Boot + MySQL。请确保本地已安装 **Node.js 16+**、**JDK 8+**、**Maven** 与 **MySQL 8+**。

### 1. 启动后端（Spring Boot + MySQL）

```bash
# 1) 创建数据库
mysql -u root -p < farmgame-backend/sql/schema.sql

# 2) 配置数据库与 JWT：
#    a. 编辑 farmgame-backend/src/main/resources/application.properties
#    b. 或设置环境变量：
#         setx FARMGAME_DB_URL "jdbc:mysql://localhost:3306/farm_game?useSSL=false&serverTimezone=UTC"
#         setx FARMGAME_DB_USERNAME "root"
#         setx FARMGAME_DB_PASSWORD "your_password"
#         setx FARMGAME_JWT_SECRET "a_long_random_string_with_32_chars_min"
#         setx FARMGAME_JWT_EXPIRATION "4320"

# 3) 启动 Spring Boot
cd farmgame-backend
mvn spring-boot:run
```

默认端口为 `http://localhost:8080`，后端 API 暴露在 `/api/*`。

### 2. 启动前端（Vue）

```bash
cd farm-game-master
npm install
npm run serve
```

前端的接口基址在 `src/config/index.js` 中配置，开发环境默认指向 `http://localhost:8080/api/`。

## 🔐 账号与接口说明

- `POST /api/auth/register`：注册新用户，参数 `{ username, password }`，密码需 6~64 位。成功后直接返回 JWT。
- `POST /api/auth/login`：登录校验，返回 `{ success, message, token, save }`。
- `POST /api/save`：保存存档，需在 Header 携带 `Authorization: Bearer <token>`，Body 为 `{ save: { ... } }`。
- `GET /api/load`：读取存档，同样需要 `Authorization` 头部。
- `POST /api/market/buy`：集市购买，Body `{"items":[{"id":20401,"count":3}]}`。
- `POST /api/inventory/sell`：仓库出售，Body 结构同上。
- `POST /api/buildings/produce`：家园建筑开始生产，Body `{"buildingId":30001,"recipeId":40101}`。
- `POST /api/buildings/cancel`：取消某个生产任务，Body `{"buildingId":30001,"queueIndex":0}`。
- `POST /api/forest/gather`：森林同步资源掉落，Body `{"resourceType":"wood","amount":1}`。
- `GET /api/meta`：返回道具、建筑、配方、商店、作物等静态配置，前端启动时会自动拉取，失败时会回退本地静态文件。

前端会把 token 写入 `localStorage`，刷新页面仍能保持登录状态；若 token 失效，会自动跳回登录页。

## 🗄️ 数据库设计

### 当前架构

项目当前使用**单表 + JSON存储**的简化架构：

- **users 表**：存储用户基本信息和完整游戏存档（JSON格式）
- **save_data 字段**：存储完整的游戏状态（金币、农田、背包、建筑、森林等）

### 设计分析

详细的设计分析和扩展方案请参考：
- 📄 [数据库设计分析文档](farmgame-backend/sql/database_design_analysis.md)
- 📄 [扩展方案SQL脚本](farmgame-backend/sql/schema_extended.sql)

### 当前设计的优缺点

**优点**：
- ✅ 简单高效，一次性加载/保存
- ✅ 开发快速，无需复杂表关联
- ✅ 数据一致性好，原子性操作

**缺点**：
- ❌ 无法高效查询（如排行榜）
- ❌ 无法部分更新（每次都要更新整个JSON）
- ❌ 无法建立索引

### 何时需要扩展？

如果未来需要以下功能，建议参考扩展方案：
- 📊 排行榜系统
- 📈 数据统计分析
- 🔄 交易记录审计
- 🏆 成就系统
- 👥 大规模用户（> 1000）

## 🎮 游戏配置数据管理

### 配置数据存储方式

游戏配置数据（物品、建筑、配方、商店、作物）支持**两种存储方式**：

1. **JSON文件**（默认）：配置数据存储在 `farmgame-backend/src/main/resources/data/` 目录下的JSON文件中
2. **数据库表**（推荐）：配置数据存储在MySQL数据库中，便于动态修改和管理

### 使用数据库存储配置

#### 1. 创建配置表

执行SQL脚本创建配置表结构：

```bash
mysql -u root -p farm_game < farmgame-backend/sql/schema_game_config.sql
```

#### 2. 自动迁移数据

应用启动时会自动检测：
- 如果数据库表为空，会自动从JSON文件导入数据
- 如果数据库表已有数据，则跳过迁移

#### 3. 数据加载优先级

`GameDataService` 会按以下优先级加载配置：
1. **优先从数据库加载**：如果数据库表中有数据，使用数据库配置
2. **回退到JSON文件**：如果数据库表为空，从JSON文件加载（向后兼容）

#### 4. 管理配置数据

配置数据存储在以下表中：
- `game_items`：物品配置
- `game_buildings`：建筑配置
- `game_recipes`：生产配方配置
- `game_recipe_materials`：配方材料
- `game_recipe_products`：配方产品
- `game_shops`：商店配置
- `game_shop_items`：商店物品
- `game_crops`：作物配置

**优势**：
- ✅ 可以通过SQL直接修改配置，无需重新部署
- ✅ 支持动态启用/禁用配置项（`enabled` 字段）
- ✅ 便于版本控制和数据备份
- ✅ 支持多环境配置（开发/测试/生产）

**示例：修改物品价格**
```sql
UPDATE game_items SET buy_price = 1000 WHERE id = 20401;
```

**示例：禁用某个建筑**
```sql
UPDATE game_buildings SET enabled = FALSE WHERE id = 30001;
```

## 📂 项目结构

```

farm-game/
├── src/
│   ├── assets/       # 游戏资源（图片、地图等）
│   ├── components/   # Vue3 组件（菜单、背包等窗口）
│   ├── game/         # Phaser 游戏逻辑
│   ├── store/        # 状态管理（背包、金钱等）
│   ├── view/         # 游戏场景（种植、商店、家园等）
│   ├── config/       # 开发配置（全局常量、环境变量等）
│   ├── route/        # 路由配置
│   └── App.vue       # 应用入口
├── public/           # 公共资源
├── package.json      # 项目依赖与脚本
└── vite.config.js    # Vite 配置文件

```


## 🚀 开发进度

* [x] 种植与收获
* [x] 背包系统
* [x] 商店交易
* [ ] 家园扩展（开发中）
* [ ] 更多作物与任务系统





