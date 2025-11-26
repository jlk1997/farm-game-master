package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameCrop;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameCropRepository extends JpaRepository<GameCrop, Integer> {
    List<GameCrop> findByEnabledTrue();
    Optional<GameCrop> findByIdAndEnabledTrue(Integer id);
}

