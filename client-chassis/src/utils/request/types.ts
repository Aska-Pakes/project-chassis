/**
 * Axios 请求层类型扩展
 * 扩展 AxiosRequestConfig，加入项目级的自定义配置项
 */
import type { AxiosRequestConfig, InternalAxiosRequestConfig } from 'axios'

declare module 'axios' {
  /**
   * 扩展 axios 请求配置
   * 这些属性在拦截器和请求方法中消费
   */
  export interface AxiosRequestConfig {
    /** 是否显示全局 loading（默认 false） */
    showLoading?: boolean
    /** 是否跳过 token 注入（默认 false，白名单接口使用） */
    skipAuth?: boolean
    /** 是否跳过请求去重（默认 false） */
    skipDedup?: boolean
    /** 失败重试最大次数（默认 3） */
    retryCount?: number
    /** 重试间隔基数 ms，实际延迟 = retryDelay × 2^已重试次数 */
    retryDelay?: number
    /** 当前重试计数（内部使用，业务代码不应设置） */
    _retryCount?: number
  }
}

// 重新导出供外部使用
export type { AxiosRequestConfig, InternalAxiosRequestConfig }
