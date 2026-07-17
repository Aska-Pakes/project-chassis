/**
 * 应用入口文件
 *
 * 启动流程:
 *   1. 创建 Pinia 实例，注册持久化插件
 *   2. 注册路由（含守卫）
 *   3. 挂载应用
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'

import './assets/style/tokens.css'
import './assets/style/reset.css'
import './assets/style/shared.css'

import App from './App.vue'
import { setupRouter } from './router'
import { createPersistPlugin } from './stores/persist'

/**
 * 启动应用
 */
async function bootstrap(): Promise<void> {
  const app = createApp(App)

  // ===== 状态管理 — 注册持久化插件 =====
  const pinia = createPinia()
  pinia.use(createPersistPlugin) // 启用 Pinia → localStorage 自动持久化
  app.use(pinia)

  // ===== 路由 — 注册守卫 =====
  const router = setupRouter()
  app.use(router)

  // ===== 挂载 =====
  app.mount('#app')
}

bootstrap().catch((err) => {
  console.error('[Bootstrap] 应用启动失败:', err)
})
