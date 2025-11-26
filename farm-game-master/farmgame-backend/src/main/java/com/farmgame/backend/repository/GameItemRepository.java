package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameItemRepository extends JpaRepository<GameItem, Integer> {
    List<GameItem> findByEnabledTrue();
    Optional<GameItem> findByIdAndEnabledTrue(Integer id);
}

