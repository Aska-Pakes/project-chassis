/**
 * 路由模块
 * 每个模块负责一个业务域的路由配置，由 router/index.ts 统一聚合
 */

import type { RouteRecordRaw } from 'vue-router'

/** 固定路由 — 无需权限即可访问的页面 */
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    children: [
      {
        path: '',
        redirect: '/home',
      },
      {
        path: 'home',
        component: () => import('@/view/home/index.vue'),
        meta: {
          requiresAuth: false,
        },
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/view/profile/index.vue'),
        meta: {
          title: '个人主页',
          requiresAuth: true,
        },
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/view/settings/index.vue'),
        meta: {
          title: '账号设置',
          requiresAuth: true,
        },
      },
      {
        path: 'security',
        name: 'Security',
        component: () => import('@/view/security/index.vue'),
        meta: {
          title: '账号安全',
          requiresAuth: true,
        },
      },
    ],
    meta: {
      requiresAuth: false,
    },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/view/login/index.vue'),
    meta: {
      title: '登录',
      requiresAuth: false,
    },
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/view/error/NotFoundView.vue'),
    meta: {
      title: '404',
      requiresAuth: false,
    },
  },
]

/**
 * 异步路由 — 登录后根据角色动态添加
 * 业务模块路由请在此数组中配置，由 router/index.ts 在登录后注入
 */
export const asyncRoutes: RouteRecordRaw[] = []

/**
 * 兜底路由 — 匹配所有未定义的路径，重定向到 404
 * 必须放在路由配置数组的最后
 */
export const catchAllRoute: RouteRecordRaw = {
  path: '/:pathMatch(.*)*',
  redirect: '/404',
}
