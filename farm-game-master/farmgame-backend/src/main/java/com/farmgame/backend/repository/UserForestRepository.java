package com.farmgame.backend.repository;

import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserForest;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserForestRepository extends JpaRepository<UserForest, Long> {
    Optional<UserForest> findByUser(User user);
    Optional<UserForest> findByUserId(Long userId);
}

