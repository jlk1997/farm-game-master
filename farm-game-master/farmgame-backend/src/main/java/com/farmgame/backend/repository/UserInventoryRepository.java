package com.farmgame.backend.repository;

import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserInventory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserInventoryRepository extends JpaRepository<UserInventory, Long> {
    List<UserInventory> findByUser(User user);
    List<UserInventory> findByUserId(Long userId);
    Optional<UserInventory> findByUserAndItemId(User user, Integer itemId);
    Optional<UserInventory> findByUserIdAndItemId(Long userId, Integer itemId);
    void deleteByUserAndItemId(User user, Integer itemId);
    void deleteByUserIdAndItemId(Long userId, Integer itemId);
}

