package com.farmgame.backend.config;

import com.farmgame.backend.service.GameDataMigrationService;
import com.farmgame.backend.service.GameDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 应用启动时自动检查并迁移数据
 * 使用 @Order(1) 确保在 GameDataService 初始化之前执行
 */
@Component
@Order(1)
public class DataMigrationRunner implements CommandLineRunner {

    @Autowired(required = false)
    private GameDataMigrationService migrationService;

    @Override
    public void run(String... args) throws Exception {
        if (migrationService != null) {
            try {
                System.out.println("🔄 开始数据迁移检查...");
                migrationService.migrateAll();
                System.out.println("✅ 数据迁移检查完成");
            } catch (Exception e) {
                System.err.println("⚠️ 数据迁移失败: " + e.getMessage());
                e.printStackTrace();
                // 不抛出异常，允许应用继续启动（使用JSON fallback）
            }
        }
    }
}

