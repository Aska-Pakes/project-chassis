/**
 * 路由守卫入口
 * 注册全局路由守卫，按序执行各守卫模块
 * 守卫执行顺序即页面导航的流水线
 */
import type { Router } from 'vue-router'
// import { createProgressGuard } from './progress'
import { createTitleGuard } from './title'
import { createAuthGuard } from './auth'
// import { createPermissionGuard } from './permission'

/**
 * 注册所有路由守卫
 * 在路由实例创建后调用，按如下流水线执行：
 *   进度条 → 页面标题 → 鉴权 → 权限 → 滚动
 *
 * @param router - Vue Router 实例
 */
export function setupRouterGuards(router: Router): void {
//   createProgressGuard(router) // 进度条守卫
  createTitleGuard(router) // 标题守卫
  createAuthGuard(router) // 鉴权守卫
//   createPermissionGuard(router) // 权限守卫

  // 页面切换后滚动到顶部
  router.afterEach(() => {
    window.scrollTo({ top: 0, behavior: 'instant' as ScrollBehavior })
  })
}
