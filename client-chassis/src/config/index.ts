/**
 * 应用全局配置
 * 集中管理所有可配置项，避免魔法字符串散落各处
 */

/** 应用基础配置 */
export const APP_CONFIG = {
    /** 应用标题 */
    title: import.meta.env.VITE_APP_TITLE || 'Vue3 TS Chassis',
    /** 应用版本 */
    version: import.meta.env.VITE_APP_VERSION || '0.0.0',
    /** 路由基础路径 */
    baseUrl: import.meta.env.VITE_APP_BASE_URL || '/',
} as const

/** API 相关配置 */
export const API_CONFIG = {
    /** API 基础地址 */
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    /** 文件访问基础地址 */
    fileBaseURL: import.meta.env.VIT_API_FILE_BASE || 'http://localhost:9000/chassis',
    /** 请求超时时间 (ms) */
    timeout: 30000,
    /** 请求重试最大次数 */
    maxRetryCount: 3,
    /** 请求重试间隔基数 (ms) — 实际延迟 = retryDelay × 2^已重试次数 */
    retryDelay: 1000,
} as const

/** HTTP 业务状态码 */
export const HTTP_CODE = {
  /** 成功 */
  SUCCESS: 200,
  /** 未授权 / Token 过期 */
  UNAUTHORIZED: 401,
  /** 无权限 */
  FORBIDDEN: 403,
  /** 资源不存在 */
  NOT_FOUND: 404,
  /** 请求参数校验失败 */
  UNPROCESSABLE_ENTITY: 422,
  /** 请求过于频繁 */
  TOO_MANY_REQUESTS: 429,
  /** 服务器内部错误 */
  SERVER_ERROR: 500,
} as const

/** 存储相关配置 */
export const STORAGE_CONFIG = {
  /**
   * Pinia 持久化插件 — 用户 Store 的存储 key
   * 内部存储结构: PersistedUserData { token, refreshToken, userInfo }
   * 注意: storage 实例自带 'APP_' 前缀，实际 localStorage key 为 'APP_USER_STORE'
   */
  userStoreKey: 'USER_STORE',
  /**
   * Pinia 持久化插件 — 应用 Store 的存储 key
   * 内部存储结构: { theme: 'light' | 'dark' }
   */
  appStoreKey: 'APP_STORE',
  /** 默认过期时间 (ms) — 7 天 */
  defaultExpiry: 7 * 24 * 60 * 60 * 1000,
} as const

/**
 * 头像尺寸相关配置
 */
export const AVATAR_SIZE = {
    large: '512.webp',
    default: '256.webp',
    small: '48.webp'
}