import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import './assets/tailwind.css'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './index.css'
import { useGameStore } from '@/stores/game'
import { useMetaStore } from '@/stores/meta'
import router from './router'

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)

// 在路由注册前恢复登录状态
const gameStore = useGameStore(pinia)
gameStore.hydrateFromStorage()

// 注册路由（路由守卫会检查已恢复的 token）
app.use(router)

const metaStore = useMetaStore(pinia)

async function bootstrap() {
  // 异步加载元数据，不影响路由守卫
  await metaStore.loadMeta()
  app.use(ElementPlus)
  app.mount('#app')
}

bootstrap()
