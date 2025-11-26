import { createRouter, createWebHashHistory } from 'vue-router'
import Login from '../views/LoginView.vue'
import Farm from '../views/FarmView.vue'
import Home from '../views/HomeView.vue'
import Forest from '../views/ForestView.vue'
import { useGameStore } from '@/stores/game'
const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/farm', component: Farm },
  { path: '/home', component: Home },
  { path: '/forest', component: Forest },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const game = useGameStore()
  if (!game.token) {
    const savedUser = localStorage.getItem('farmUser')
    const savedToken = localStorage.getItem('farmToken')
    if (savedUser && savedToken) {
      game.login(savedUser, savedToken)
    }
  }

  if (to.path !== '/login' && !game.token) {
    return next('/login')
  }
  if (to.path === '/login' && game.token) {
    return next('/farm')
  }
  next()
})

export default router
