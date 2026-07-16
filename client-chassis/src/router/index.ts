import { APP_CONFIG } from '@/config'
import { createRouter, createWebHistory, type Router } from 'vue-router'
import { asyncRoutes, catchAllRoute, constantRoutes } from './modules'
import { setupRouterGuards } from './guards'

// 暂时 constror 添加基础路由，异步路由通过 setupDynamicRoutes 动态注入
const routes = [...constantRoutes, catchAllRoute]

const router = createRouter({
  history: createWebHistory(APP_CONFIG.baseUrl),
  routes,
  // 页面切换时滚动到顶部
  scrollBehavior: () => ({ top: 0 }),
})

/**
 * 初始化路由 — 注册守卫
 * 在应用入口 main.ts 中调用
 */
export function setupRouter(): Router {
  setupRouterGuards(router)
  return router
}

/**
 * 动态添加异步路由
 * 登录成功后根据用户角色调用此方法，将有权访问的路由注册到 router
 *
 * @param roles - 用户当前角色列表
 */
export function setupDynamicRoutes(roles: string[]): void {
  // 递归过滤：只保留用户角色匹配的路由
  for (const route of asyncRoutes) {
    const metaRoles = route.meta?.roles as string[] | undefined

    // 未设置 roles 或空数组 → 所有角色可访问
    if (!metaRoles || metaRoles.length === 0) {
      router.addRoute(route)
      continue
    }

    // 角色匹配
    if (metaRoles.some((role) => roles.includes(role))) {
      router.addRoute(route)
    }
  }
}

/**
 * 重置路由
 * 退出登录时调用，清除所有动态添加的路由
 */
export function resetRouter(): void {
  // 移除所有已注册路由，重新添加 constantRoutes
  const allRoutes = router.getRoutes()
  for (const route of allRoutes) {
    const name = route.name
    if (name) {
      router.removeRoute(name)
    }
  }
  for (const route of constantRoutes) {
    router.addRoute(route)
  }
  router.addRoute(catchAllRoute)
}

export { router }
export default router
