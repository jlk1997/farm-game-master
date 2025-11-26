// src/game/inventoryItem.js
import { itemInfoList } from './itemInfoList.js'
import { useMetaStore } from '@/stores/meta.js'

export class Item {
  constructor({ id, count }) {
    this.id = id
    this.count = count

    const info = this.lookupInfo(id)
    if (info) {
      this.name = info.name
      this.icon = info.icon
      this.desc = info.desc
      this.buyPrice = info.buyPrice
      this.sellPrice  = info.sellPrice
      this.level = info.level
      this.tradeLimit = info.tradeLimit
    } else {
      this.name = `未知物品(${id})`
      this.icon = '/assets/items/unknown.png'
    }
  }

  lookupInfo(id) {
    try {
      const meta = useMetaStore()
      const fromStore = meta.items?.find(i => i.id === id)
      if (fromStore) return fromStore
    } catch (err) {
      // Pinia 可能尚未初始化，退回本地
    }
    return itemInfoList.find(i => i.id === id)
  }

  add(count) {
    this.count += count
  }

  remove(count) {
    this.count -= count
    if (this.count < 0) this.count = 0
  }

  isEmpty() {
    return this.count <= 0
  }
}
