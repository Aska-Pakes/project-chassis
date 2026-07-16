// /**
//  * 权限守卫
//  * 校验用户角色/权限是否满足路由 meta 中定义的要求
//  *
//  * 设计要点:
//  *   - 支持角色校验 (meta.roles) 和按钮级权限校验 (meta.permissions)
//  *   - 取并集：用户角色在 roles 中 OR 用户权限在 permissions 中，满足其一即可
//  *   - 不满足权限 → 跳转 403 禁止访问页面
//  */
// import type { Router, RouteLocationNormalized } from 'vue-router'
// import { useUserStore } from '@/stores/user'

// /**
//  * 校验用户是否有当前路由的访问权限
//  *
//  * @returns true 表示有权限，false 表示无权限
//  */
// function hasRoutePermission(to: RouteLocationNormalized): boolean {
//   const { roles = [], permissions = [] } = to.meta
//   const userStore = useUserStore()

//   // 未设置任何权限限制 → 所有人可访问
//   if (roles.length === 0 && permissions.length === 0) return true

//   const userRoles = userStore.roles
//   const userPermissions = userStore.permissions

//   // 角色匹配 OR 权限匹配（取并集）
//   const hasRole = roles.some((role) => userRoles.includes(role))
//   const hasPermission = permissions.some((perm) => userPermissions.includes(perm))

//   return hasRole || hasPermission
// }

// /**
//  * 注册权限守卫
//  */
// export function createPermissionGuard(router: Router): void {
//   router.beforeEach((to, _from, next) => {
//     if (hasRoutePermission(to)) {
//       next()
//     } else {
//       next({ path: '/403', query: { from: to.fullPath } })
//     }
//   })
// }
