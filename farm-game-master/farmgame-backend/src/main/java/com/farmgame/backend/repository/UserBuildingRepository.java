package com.farmgame.backend.repository;

import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserBuilding;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserBuildingRepository extends JpaRepository<UserBuilding, Long> {
    List<UserBuilding> findByUser(User user);
    List<UserBuilding> findByUserId(Long userId);
    Optional<UserBuilding> findByUserAndBuildingId(User user, Integer buildingId);
    Optional<UserBuilding> findByUserIdAndBuildingId(Long userId, Integer buildingId);
}

