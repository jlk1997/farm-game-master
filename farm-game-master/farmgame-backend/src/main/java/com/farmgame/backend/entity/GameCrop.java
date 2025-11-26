package com.farmgame.backend.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "game_crops")
public class GameCrop {

    @Id
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "growth_time", nullable = false)
    private Integer growthTime;

    @Column(name = "product_id", nullable = false)
    private Integer productId;

    @Column(name = "min_product", nullable = false)
    private Integer minProduct = 1;

    @Column(name = "max_product", nullable = false)
    private Integer maxProduct = 1;

    @Column(nullable = false)
    private Integer level = 1;

    @Column(name = "upgrade_cost", nullable = false)
    private Long upgradeCost = 0L;

    @Column(nullable = false)
    private Long price = 0L;

    @Column(name = "icon_young", nullable = false, length = 255)
    private String iconYoung;

    @Column(name = "icon_mature", nullable = false, length = 255)
    private String iconMature;

    @Column(nullable = false)
    private Boolean enabled = true;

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
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getGrowthTime() { return growthTime; }
    public void setGrowthTime(Integer growthTime) { this.growthTime = growthTime; }
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }
    public Integer getMinProduct() { return minProduct; }
    public void setMinProduct(Integer minProduct) { this.minProduct = minProduct; }
    public Integer getMaxProduct() { return maxProduct; }
    public void setMaxProduct(Integer maxProduct) { this.maxProduct = maxProduct; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public Long getUpgradeCost() { return upgradeCost; }
    public void setUpgradeCost(Long upgradeCost) { this.upgradeCost = upgradeCost; }
    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }
    public String getIconYoung() { return iconYoung; }
    public void setIconYoung(String iconYoung) { this.iconYoung = iconYoung; }
    public String getIconMature() { return iconMature; }
    public void setIconMature(String iconMature) { this.iconMature = iconMature; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

