package com.farmgame.backend.repository;

import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserGameStats;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserGameStatsRepository extends JpaRepository<UserGameStats, Long> {
    Optional<UserGameStats> findByUser(User user);
    Optional<UserGameStats> findByUserId(Long userId);
}

