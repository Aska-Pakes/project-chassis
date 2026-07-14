/// <reference types="vite/client" />

/**
 * Vite 环境变量全局类型声明
 * 1. 所有 VITE_ 开头环境变量读取后均为 string 类型
 * 2. 布尔/数字变量需手动转换，不能直接使用布尔判断
 * 3. 自动为 import.meta.env 提供代码智能提示
 */
declare global {
  /** 项目环境变量定义 */
  interface ImportMetaEnv {
    // ========== 基础应用配置（必填） ==========
    /** 项目页面标题 */
    readonly VITE_APP_TITLE: string
    /** 项目版本号 */
    readonly VITE_APP_VERSION: string
    /** 接口请求基础域名 */
    readonly VITE_API_BASE_URL: string
    /** 路由部署基础路径，打包部署子目录使用 */
    readonly VITE_APP_BASE_URL: string

    // ========== 功能开关（取值："true" / "false"） ==========
    /** 是否开启Mock模拟接口 */
    readonly VITE_USE_MOCK: 'true' | 'false'
    /** 是否打印全局调试日志 */
    readonly VITE_ENABLE_LOG: 'true' | 'false'

    // ========== 拓展常用环境变量（可选） ==========
    /** 当前运行环境：development / production / test */
    readonly VITE_ENV_MODE?: 'development' | 'production' | 'test'
    /** 后端WebSocket地址 */
    readonly VITE_WS_URL?: string
    /** 上传文件域名 */
    readonly VITE_UPLOAD_URL?: string
  }

  /** 扩展 ImportMeta 绑定 env 类型 */
  interface ImportMeta {
    readonly env: ImportMetaEnv
  }
}

// 空导出，将当前文件标记为 ES Module，防止全局类型污染
export {}