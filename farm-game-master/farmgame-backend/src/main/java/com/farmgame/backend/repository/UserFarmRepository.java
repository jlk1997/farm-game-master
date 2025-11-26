package com.farmgame.backend.repository;

import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserFarm;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserFarmRepository extends JpaRepository<UserFarm, Long> {
    List<UserFarm> findByUser(User user);
    List<UserFarm> findByUserId(Long userId);
    Optional<UserFarm> findByUserAndTileIndex(User user, Integer tileIndex);
    Optional<UserFarm> findByUserIdAndTileIndex(Long userId, Integer tileIndex);
    void deleteByUser(User user);
    void deleteByUserId(Long userId);
}

