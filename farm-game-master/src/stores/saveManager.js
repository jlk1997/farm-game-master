import { useGameStore } from './game.js'
import { useInventoryStore } from './inventory.js'
import { useBuildingStore } from './buildingStore.js'
import { Crop } from '../game/Crop.js'
import { Item } from '../game/inventoryItem.js'
import router from '../router'
import config from "@/config/index.js";


export const saveManager = {
    // 缓存上一次存档的 JSON 字符串
    lastSaveCache: null,

    /** 保存存档到服务器 */
    async save() {
        try {
            const game = useGameStore()
            const inventory = useInventoryStore()
            const buildingStore = useBuildingStore()

            if (!game.user || !game.token) {
                console.warn('未登录或 Token 缺失，跳转到登录页')
                router.push('/login')
                return
            }

            // 更新时间
            game.lastSaveTime = new Date().toISOString()

            const saveData = {
                coins: game.coins,
                farm: game.farm.map(crop => crop ? {
                    uuid: crop.uuid,
                    id:crop.id,
                    elapsedTime: crop.elapsedTime || 0,
                    fruitCount: crop.fruitCount,
                    tileIndex: crop.tileIndex,
                } : null),
                inventory: inventory.items.map(item => ({
                    id: item.id,
                    count: item.count
                })),
                buildings: buildingStore.getSaveData(),
                forest: game.forest,
                lastSaveTime: game.lastSaveTime
            }

            // 生成字符串缓存
            const saveStr = JSON.stringify(saveData)

            // 如果和上次一样，就不上传
            if (this.lastSaveCache === saveStr) {
                console.log('⚡ 存档无变化，跳过上传')
                return
            }

            const res = await fetch(config.apiUrl + 'save', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${game.token}`
                },
                body: JSON.stringify({ save: saveData })
            })

            if (res.status === 401) {
                this.handleUnauthorized()
                return
            }

            const result = await res.json()
            if (result.success) {
                this.lastSaveCache = saveStr // 更新缓存
                console.log('✅ 存档已保存到服务器', saveData)
            } else {
                console.error('❌ 保存失败', result.message)
            }
        } catch (err) {
            console.error('保存存档失败', err)
        }
    },

    /** 从服务器加载存档 */
    async load() {
        try {
            const game = useGameStore()

            if (!game.user || !game.token) {
                console.warn('未登录或 Token 缺失，跳转到登录页')
                router.push('/login')
                return false
            }

            const res = await fetch(config.apiUrl + 'load', {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${game.token}`
                }
            })

            if (res.status === 401) {
                this.handleUnauthorized()
                return false
            }

            const data = await res.json()
            if (!data.success) {
                console.warn('没有存档，使用默认数据')
                return false
            }

            return this.applyState(data.save)
        } catch (err) {
            console.error('加载存档失败', err)
            return false
        }
    },
    /** 清除本地存档（不会影响服务器） */
    exit() {
        const game = useGameStore()
        const inventory = useInventoryStore()
        const buildingStore = useBuildingStore()
        game.logout()
        inventory.items = []
        buildingStore.initBuildings(null)
        this.lastSaveCache = null

        console.log('🗑️ 本地存档已清除（服务器数据未变动）')
    },
    handleUnauthorized() {
        console.warn('登录已过期，请重新登录')
        this.exit()
        router.push('/login')
    },
    applyState(save) {
        const game = useGameStore()
        const inventory = useInventoryStore()
        const buildingStore = useBuildingStore()

        // 恢复金币
        game.coins = save.coins || 888

        // 恢复背包
        inventory.items = (save.inventory || []).map(i => new Item(i))

        // 恢复存档时间
        game.lastSaveTime = save.lastSaveTime || null

        // 森林资源
        game.forest = save.forest || { wood: 0, stone: 0 }

        // 初始化建筑
        buildingStore.initBuildings(save.buildings || null)

        // 离线秒数
        const offlineSeconds = save.lastSaveTime
            ? Math.floor((Date.now() - new Date(save.lastSaveTime).getTime()) / 1000)
            : 0

        // 农田作物离线生长
        game.farm = (save.farm || []).map(c => {
            if (!c) return null
            const crop = new Crop({
                id: c.id,
                fruitCount: c.fruitCount,
                tileIndex: c.tileIndex,
                uuid: c.uuid
            })
            crop.elapsedTime = c.elapsedTime || 0
            if (offlineSeconds > 0) crop.offlineUpdate(offlineSeconds)
            return crop
        })

        // 建筑离线生产
        if (offlineSeconds > 0) {
            buildingStore.applyOfflineTime(offlineSeconds, inventory)
        }

        // 同步缓存
        this.lastSaveCache = JSON.stringify(save)
        console.log('✅ 存档已同步', save)
        return true
    }
}
