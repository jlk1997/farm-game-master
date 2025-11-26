package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameShopItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameShopItemRepository extends JpaRepository<GameShopItem, Long> {
    List<GameShopItem> findByShopId(Integer shopId);
}

