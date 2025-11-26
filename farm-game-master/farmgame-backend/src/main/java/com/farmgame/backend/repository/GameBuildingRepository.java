package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameBuilding;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameBuildingRepository extends JpaRepository<GameBuilding, Integer> {
    List<GameBuilding> findByEnabledTrue();
    Optional<GameBuilding> findByIdAndEnabledTrue(Integer id);
}

