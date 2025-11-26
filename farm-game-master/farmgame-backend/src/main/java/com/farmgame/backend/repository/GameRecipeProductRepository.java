package com.farmgame.backend.repository;

import com.farmgame.backend.entity.GameRecipeProduct;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRecipeProductRepository extends JpaRepository<GameRecipeProduct, Long> {
    Optional<GameRecipeProduct> findByRecipeId(Integer recipeId);
}

