package com.farmgame.backend.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_farm", uniqueConstraints = {
    @UniqueConstraint(name = "uk_farm_user_tile", columnNames = {"user_id", "tile_index"})
})
public class UserFarm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "tile_index", nullable = false)
    private Integer tileIndex;

    @Column(name = "crop_id")
    private Integer cropId;

    @Column(name = "crop_uuid", length = 36)
    private String cropUuid;

    @Column(name = "elapsed_time", nullable = false)
    private Integer elapsedTime = 0;

    @Column(name = "fruit_count")
    private Integer fruitCount;

    @Column(name = "planted_at")
    private LocalDateTime plantedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getTileIndex() { return tileIndex; }
    public void setTileIndex(Integer tileIndex) { this.tileIndex = tileIndex; }
    public Integer getCropId() { return cropId; }
    public void setCropId(Integer cropId) { this.cropId = cropId; }
    public String getCropUuid() { return cropUuid; }
    public void setCropUuid(String cropUuid) { this.cropUuid = cropUuid; }
    public Integer getElapsedTime() { return elapsedTime; }
    public void setElapsedTime(Integer elapsedTime) { this.elapsedTime = elapsedTime; }
    public Integer getFruitCount() { return fruitCount; }
    public void setFruitCount(Integer fruitCount) { this.fruitCount = fruitCount; }
    public LocalDateTime getPlantedAt() { return plantedAt; }
    public void setPlantedAt(LocalDateTime plantedAt) { this.plantedAt = plantedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

