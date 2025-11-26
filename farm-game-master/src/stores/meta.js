import { defineStore } from 'pinia'
import config from '@/config/index.js'
import { itemInfoList as fallbackItems } from '@/game/itemInfoList.js'
import { buildingInfoList as fallbackBuildings } from '@/game/buildingInfoList.js'
import { productionRecipes as fallbackRecipes } from '@/game/productionRecipes.js'
import { shopList as fallbackShops } from '@/game/shopList.js'
import { cropInfoList as fallbackCrops } from '@/game/cropInfoList.js'

export const useMetaStore = defineStore('meta', {
  state: () => ({
    items: [],
    buildings: [],
    recipes: [],
    shops: [],
    crops: [],
    loaded: false,
    error: null
  }),
  actions: {
    async loadMeta() {
      try {
        const res = await fetch(config.apiUrl + 'meta')
        if (!res.ok) throw new Error('获取元数据失败')
        const data = await res.json()
        this.items = data.items || fallbackItems
        this.buildings = data.buildings || fallbackBuildings
        this.recipes = data.recipes || fallbackRecipes
        this.shops = data.shops || fallbackShops
        this.crops = data.crops || fallbackCrops
        this.loaded = true
        this.error = null
      } catch (err) {
        console.warn('加载后端元数据失败，使用本地兜底', err)
        this.items = fallbackItems
        this.buildings = fallbackBuildings
        this.recipes = fallbackRecipes
        this.shops = fallbackShops
        this.crops = fallbackCrops
        this.loaded = true
        this.error = err.message
      }
    },
    findItem(id) {
      return this.items.find(i => i.id === id)
    },
    findBuilding(id) {
      return this.buildings.find(b => b.id === id)
    },
    findRecipe(id) {
      return this.recipes.find(r => r.id === id)
    }
  }
})

