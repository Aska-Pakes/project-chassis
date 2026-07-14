/**
 * Store 相关类型定义
 */

/** 用户信息 */
declare interface UserInfo {
  /** 用户唯一 ID */
  id: number | string
  /** 用户名 */
  username: string
  /** 用户昵称/显示名 */
  nickname: string
  /** 头像 URL */
  avatar?: string
  /** 邮箱 */
  email?: string
  /** 手机号 */
  phone?: string
  /** 角色列表 */
  roles: string[]
  /** 权限标识列表（粒度更细的按钮级权限） */
  permissions: string[]
}

/**
 * 用户 Store 持久化数据结构
 * 由 persist 插件写入 storage，auth guard 和 interceptor 直接读取
 * 保持与 useUserStore.persist.pick 同步
 */
declare interface PersistedUserData {
  /** JWT 认证 token */
  token: string
  /** 刷新 token — 用于无感刷新 access_token */
  refreshToken: string
  /** 用户基本信息 */
  userInfo: UserInfo | null
}

/** 系统设置 */
declare interface AppSettings {
  /** 侧边栏是否折叠 */
  sidebarCollapsed: boolean
  /** 主题模式 */
  theme: 'light' | 'dark'
  /** 全局 loading 计数（>0 时显示全局加载动画） */
  loadingCount: number
}
