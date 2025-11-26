package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameShop;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameShopRepository extends JpaRepository<GameShop, Integer> {
    List<GameShop> findByEnabledTrue();
}

