/**
 * 页面标题守卫
 * 根据路由 meta.title 动态设置 document.title
 */
import type { Router } from 'vue-router'
import { APP_CONFIG } from '@/config'

const BASE_TITLE = APP_CONFIG.title

/**
 * 注册标题守卫
 * 有 meta.title → 设置为 `${title} - ${应用名}`
 * 无 meta.title → 使用默认应用名
 */
export function createTitleGuard(router: Router): void {
  router.afterEach((to) => {
    const pageTitle = to.meta?.title as string | undefined
    document.title = pageTitle ? `${pageTitle} - ${BASE_TITLE}` : BASE_TITLE
  })
}
