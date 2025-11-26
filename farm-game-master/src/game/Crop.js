import { v4 as uuidv4 } from 'uuid'
import { cropInfoList } from './cropInfoList'
import { useMetaStore } from '@/stores/meta.js'

export class Crop {
  constructor({ id, tileIndex, uuid, info }) {
    const meta = info || this.lookupInfo(id)
    if (!meta) {
      throw new Error(`未找到作物 ID: ${id}`)
    }

    // 唯一标识符
    this.uuid = uuid || uuidv4()

    // 基础属性（从 cropInfoList 复制）
    this.id = meta.id
    this.name = meta.name
    this.type = meta.type
    this.growthTime = meta.growthTime
    this.productId = meta.productId
    this.minProduct = meta.minProduct
    this.maxProduct = meta.maxProduct
    this.level = meta.level
    this.upgradeCost = meta.upgradeCost
    this.price = meta.price
    this.iconYoung = meta.iconYoung
    this.iconMature = meta.iconMature

    // 运行时属性
    this.tileIndex = tileIndex
    this.elapsedTime = 0
    this.sprite = null
    this.fruitCount = this.getRandomInt(info.minProduct, info.maxProduct)
  }

  // 更新每帧或每秒调用
  update(delta) {
    this.elapsedTime += delta / 1000
    if (this.sprite) {
      if (!this.isMature()) {
        // 可以做小动画，例如摇摆、缩放
        // const scale = 1 + 0.03 * Math.sin(this.elapsedTime * 2)
        // this.sprite.setScale(scale)
      } else {
        this.sprite.setScale(1)
        if (this.sprite.texture.key !== this.iconMature) {
          this.sprite.setTexture(this.iconMature)
        }
      }
    }
  }

  // 离线更新：增加 elapsedTime
  offlineUpdate(seconds) {
    this.elapsedTime += seconds
    if (this.elapsedTime > this.growthTime) this.elapsedTime = this.growthTime
  }

  computeGrowthStage() {
    return Math.min(this.elapsedTime / this.growthTime, 1)
  }

  isMature() {
    return this.elapsedTime >= this.growthTime
  }

  getRandomInt(min, max) {
    return Math.floor(Math.random() * (max - min + 1)) + min
  }

  lookupInfo(id) {
    try {
      const meta = useMetaStore()
      const fromStore = meta.crops?.find(c => c.id === id)
      if (fromStore) return fromStore
    } catch (err) {
      // Pinia 可能未初始化
    }
    return cropInfoList.find(c => c.id === id)
  }
}
