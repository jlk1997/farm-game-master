package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameRecipeMaterial;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRecipeMaterialRepository extends JpaRepository<GameRecipeMaterial, Long> {
    List<GameRecipeMaterial> findByRecipeId(Integer recipeId);
}

