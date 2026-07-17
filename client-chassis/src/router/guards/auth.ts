/**
 * 鉴权守卫
 * 校验用户 Token 是否存在，控制页面访问权限
 *
 * 逻辑流程:
 *   Token 存在 → 放行（已登录去 /login 则重定向首页）
 *   Token 不存在 + 在白名单 → 放行
 *   Token 不存在 + 不在白名单 → 跳转 /login?redirect=xxx
 *
 * Token 读取方式:
 *   直接从 storage 读取 persist 写入的 PersistedUserData，
 *   避免引入 store → router 的循环依赖
 */
import type { Router, RouteLocationNormalized } from 'vue-router'
import { STORAGE_CONFIG } from '@/config'
import { storage } from '@/utils/storage'
import type { PersistedUserData } from '@/types'

/** 不需要登录即可访问的白名单路由前缀 */
const WHITE_LIST = ['/login', '/404', '/403', '/500']

/** 判断当前路由是否在白名单中 */
function isWhiteList(path: string): boolean {
  return WHITE_LIST.some((item) => path.startsWith(item))
}

/** 从 persist key 读取 token（避免循环依赖 store） */
function getPersistedToken(): string {
  const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
  return data?.token || ''
}

/**
 * 注册鉴权守卫
 */
export function createAuthGuard(router: Router): void {
  router.beforeEach((to: RouteLocationNormalized, _from, next) => {
    const token = getPersistedToken()

    if (token) {
      // 已登录状态下去登录页 → 重定向到首页
      if (to.path === '/login') {
        next({ path: '/home' })
        return
      }
      next()
      return
    }

    // 未登录
    if (isWhiteList(to.path) || !to.meta.requiresAuth) {
      next()
    } else {
      // 跳转登录页，附带目标路径以便登录后回跳
      next({ path: '/login', query: { redirect: to.fullPath } })
    }
  })
}
