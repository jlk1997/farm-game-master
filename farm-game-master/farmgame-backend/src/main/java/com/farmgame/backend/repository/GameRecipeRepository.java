package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameRecipe;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRecipeRepository extends JpaRepository<GameRecipe, Integer> {
    List<GameRecipe> findByEnabledTrue();
    List<GameRecipe> findByBuildingIdAndEnabledTrue(Integer buildingId);
    Optional<GameRecipe> findByIdAndEnabledTrue(Integer id);
}

