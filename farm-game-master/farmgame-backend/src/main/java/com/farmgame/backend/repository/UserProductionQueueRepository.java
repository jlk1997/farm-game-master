package com.farmgame.backend.repository;

import com.farmgame.backend.entity.User;
import com.farmgame.backend.entity.UserProductionQueue;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserProductionQueueRepository extends JpaRepository<UserProductionQueue, Long> {
    List<UserProductionQueue> findByUser(User user);
    List<UserProductionQueue> findByUserId(Long userId);
    List<UserProductionQueue> findByUserAndBuildingId(User user, Integer buildingId);
    List<UserProductionQueue> findByUserIdAndBuildingId(Long userId, Integer buildingId);
    
    @Query("SELECT q FROM UserProductionQueue q WHERE q.user = :user AND q.buildingId = :buildingId ORDER BY q.queueIndex ASC")
    List<UserProductionQueue> findByUserAndBuildingIdOrderByQueueIndex(@Param("user") User user, @Param("buildingId") Integer buildingId);
    
    void deleteByUserAndBuildingId(User user, Integer buildingId);
    void deleteByUserIdAndBuildingId(Long userId, Integer buildingId);
    void deleteByUser(User user);
    void deleteByUserId(Long userId);
}

