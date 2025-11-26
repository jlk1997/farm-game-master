<template>
  <div class="p-4 bg-blue-50 rounded shadow w-full relative mx-auto">

    <!-- 物品网格 -->
    <div class="grid grid-cols-2 sm:grid-cols-2 md:grid-cols-4 gap-3 xl:grid-cols-6">
      <el-tooltip v-for="item in pagedItems" :key="item.id" class="relative" :hide-after="0" :show-after="0"
        effect="dark" placement="top">
        <template #content>
          <div class="max-w-[100px]">
            {{ item.desc || '没有描述' }}
          </div>
        </template>

        <!-- 物品卡片 -->
        <div class="relative bg-white rounded-lg shadow p-2 cursor-pointer hover:shadow-lg transition"
          :class="getBgClass(item.level)" @click="selectItem(item)">
          <!-- 图片 -->
          <img :src="item.icon" alt="" class="w-16 h-16 mx-auto" />

          <!-- 名称 -->
          <div class="text-center text-sm mt-1 truncate">{{ item.name }}</div>

          <!-- 价格 -->
          <div class="absolute top-1 left-1 text-xs text-blue-700">
            💰{{ item.buyPrice }}
          </div>

          <!-- 购买数量微型控件 -->
          <div class="mt-1 flex justify-center items-center gap-1 text-sm">
            <button class="w-5 h-5 bg-gray-300 rounded text-xs" @click.stop="decrease(item)">-</button>
            <span class="w-6 text-center">{{ buySelections[item.id] || 0 }}</span>
            <button class="w-5 h-5 bg-gray-300 rounded text-xs" @click.stop="increase(item)">+</button>
          </div>
        </div>
      </el-tooltip>
    </div>

    <!-- 分页 -->
    <div class="flex justify-center mt-4">
      <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="filteredItemCount"
        layout="prev, pager, next" size="small" />
    </div>

    <!-- 底部购买栏 -->
    <div class="mt-4 flex flex-col sm:flex-row sm:justify-between sm:items-center gap-2">
      <div class="font-bold text-blue-700 text-center sm:text-left">
        💰 预计花费: {{ totalBuyPrice }}
      </div>
      <div class="flex justify-center sm:justify-end gap-2">
        <el-button size="small" type="success" @click="confirmBuy">确认购买</el-button>
        <el-button size="small" @click="cancelBuy">清空</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useGameStore } from '@/stores/game'
import { useMetaStore } from '@/stores/meta'
import { ElMessage } from "element-plus"
import config from "@/config/index.js"
import { saveManager } from "@/stores/saveManager.js"

const game = useGameStore()
const meta = useMetaStore()

const selectedItem = ref(null)
const buySelections = ref({})  // { itemId: 数量 }

const currentPage = ref(1)
const pageSize = ref(9)  // 每页显示 12 个

// 根据屏幕宽度动态设置 pageSize
function syncPageSize() {
  if (window.innerWidth < 768) { pageSize.value = 4 }
  else if (window.innerWidth < 1280) { pageSize.value = 12 }
  else { pageSize.value = 18 }
  const maxPage = Math.ceil(marketItems.value.length / pageSize.value) - 1
  if (currentPage.value > maxPage) currentPage.value = Math.max(maxPage, 0)
}
// 监听窗口大小变化
let timer = null
const onResize = () => {
  clearTimeout(timer)
  timer = setTimeout(syncPageSize, 100) // 简单防抖
}

onMounted(() => {
  syncPageSize()
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
})

const marketItems = computed(() =>
  (meta.items || []).filter(item => item.tradeLimit !== 1 && item.tradeLimit !== 3)
)

const itemMap = computed(() => {
  const map = new Map()
  marketItems.value.forEach(item => map.set(item.id, item))
  return map
})

const pagedItems = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  return marketItems.value.slice(start, start + pageSize.value)
})

const filteredItemCount = computed(() => marketItems.value.length)

// 预计总价
const totalBuyPrice = computed(() => {
  let sum = 0
  for (const [id, count] of Object.entries(buySelections.value)) {
    const info = itemMap.value.get(Number(id))
    if (!info) continue
    sum += count * (info.buyPrice || 0)
  }
  return sum
})

function selectItem(item) {
  selectedItem.value = item
}

// 微型加减控件
function increase(item) {
  if (!buySelections.value[item.id]) buySelections.value[item.id] = 0
  buySelections.value[item.id]++
}

function decrease(item) {
  if (!buySelections.value[item.id]) buySelections.value[item.id] = 0
  if (buySelections.value[item.id] > 0) buySelections.value[item.id]--
}

// 确认购买
async function confirmBuy() {
const payload = Object.entries(buySelections.value)
    .filter((entry) => entry[1] > 0)
    .map(([id, count]) => ({ id: Number(id), count }))

  if (payload.length === 0) {
    ElMessage.warning('请选择需要购买的物品')
    return
  }

  if (!game.token) {
    ElMessage.error('未登录，无法购买')
    return
  }

  try {
    const res = await fetch(config.apiUrl + 'market/buy', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${game.token}`
      },
      body: JSON.stringify({ items: payload })
    })

    if (res.status === 401) {
      saveManager.handleUnauthorized()
      return
    }

    const data = await res.json()
    if (data.success) {
      saveManager.applyState(data.save)
      ElMessage.success(data.message || '购买成功')
      cancelBuy()
    } else {
      ElMessage.error(data.message || '购买失败')
    }
  } catch (err) {
    console.error(err)
    ElMessage.error('服务器错误')
  }
}

function cancelBuy() {
  buySelections.value = {}
}

function getBgClass(level) {
  switch (level) {
    case 1: return "bg-white border-2 border-gray-300"
    case 2: return "bg-green-100 border-2 border-green-500"
    case 3: return "bg-blue-100 border-2 border-blue-500"
    case 4: return "bg-purple-100 border-2 border-purple-500"
    case 5: return "bg-red-100 border-2 border-red-500"
    case 6: return "bg-amber-100 border-2 border-amber-500"
    default: return "bg-white border border-gray-300"
  }
}
</script>
