/**
 * Store 相关类型定义
 */

import type { UserInfo } from './user'

/**
 * 用户 Store 持久化数据结构
 * 由 persist 插件写入 storage，auth guard 和 interceptor 直接读取
 * 保持与 useUserStore.persist.pick 同步
 */
export interface PersistedUserData {
  /** JWT 认证 token */
  token: string
  /** 刷新 token — 用于无感刷新 access_token */
  refreshToken: string
  /** 用户基本信息 */
  userInfo: UserInfo | null
}
