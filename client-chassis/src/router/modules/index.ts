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
        component: () => import('@/view/home/index.vue'),
        meta: {
          requiresAuth: false,
        },
      }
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
  // {
  //   path: '/403',
  //   name: 'Forbidden',
  //   component: () => import('@/views/error/Forbidden.vue'),
  //   meta: {
  //     title: '403',
  //     requiresAuth: false,
  //   },
  // },
]

/**
 * 异步路由 — 登录后根据角色动态添加
 * 这些路由需要用户具有相应角色才能访问
 */
export const asyncRoutes: RouteRecordRaw[] = [
  //   {
  //     path: '/',
  //     redirect: '/dashboard',
  //   },
  //   {
  //     path: '/dashboard',
  //     name: 'Dashboard',
  //     component: () => import('@/layouts/DefaultLayout.vue'),
  //     meta: {
  //       title: '仪表盘',
  //       icon: 'dashboard',
  //       roles: [], // 空数组表示所有已登录用户可访问
  //     },
  //     redirect: '/dashboard/index',
  //     children: [
  //       {
  //         path: 'index',
  //         name: 'DashboardIndex',
  //         component: () => import('@/views/dashboard/Index.vue'),
  //         meta: {
  //           title: '仪表盘',
  //           keepAlive: true,
  //         },
  //       },
  //     ],
  //   },
]

/**
 * 兜底路由 — 匹配所有未定义的路径，重定向到 404
 * 必须放在路由配置数组的最后
 */
export const catchAllRoute: RouteRecordRaw = {
  path: '/:pathMatch(.*)*',
  redirect: '/404',
}
