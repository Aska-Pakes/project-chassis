import { API_CONFIG } from "@/config";
import axios, { type AxiosRequestConfig } from "axios";
import { setupRequestInterceptors, setupResponseInterceptors } from "./interceptors";
import type { AnyObject, ApiResponse } from "@/types";

/**
 * 创建axios实例
 */
const instance = axios.create({
    baseURL: API_CONFIG.baseURL,
    timeout: API_CONFIG.timeout,
    headers: { 'Content-Type': 'application/json' },
})

    // 给 Axios 实例的默认配置追加重试插件参数，为 axios-retry 重试插件提供全局重试规则
    ; (instance.defaults as AnyObject).retryCount = API_CONFIG.maxRetryCount // retryCount：接口请求失败时最大重试次数（从 API_CONFIG 读取配置）
    ; (instance.defaults as AnyObject).retryDelay = API_CONFIG.retryDelay // retryDelay：两次重试之间的等待延迟毫秒数

    setupRequestInterceptors(instance);
    setupResponseInterceptors(instance);


// 请求去重 — Promise 级别缓存
// 原理：缓存正在执行中的请求 Promise，重复调用直接复用
// 优点：不侵入拦截器，无类型错配，无挂起风险

const DEDUP_WINDOW = 500

interface DedupEntry {
    promise: Promise<unknown>
    timestamp: number
}

const pendingPromises = new Map<string, DedupEntry>()

/**
 * 生成请求唯一标识
 */
function getDedupKey(method: string, url: string, body?: unknown): string {
    return [method.toUpperCase(), url, JSON.stringify(body)].join('&')
}

/**
 * 带去重的请求工厂
 *
 * 窗口内相同 (method, url, body) 复用第一个请求的 Promise；
 * factory 返回 AxiosResponse<ApiResponse<T>>，内部解包为 T
 *
 * @param body 请求体，仅在生成去重 key 时使用（不传给 factory）
 */
async function dedupedRequest<T>(
    method: string,
    url: string,
    body: unknown,
    factory: () => Promise<import('axios').AxiosResponse<ApiResponse<T>>>
): Promise<T> {
    const key = getDedupKey(method, url, body)
    const entry = pendingPromises.get(key)
    const now = Date.now()

    if (entry && now - entry.timestamp < DEDUP_WINDOW) {
        const res = await (entry.promise as Promise<import('axios').AxiosResponse<ApiResponse<T>>>);
        return res.data.data;
    }

    const startTimestamp = Date.now()
    const promise = factory()
    pendingPromises.set(key, { promise, timestamp: startTimestamp })

    promise.finally(() => {
        setTimeout(() => {
            const current = pendingPromises.get(key)
            if (current && current.timestamp === startTimestamp) {
                pendingPromises.delete(key)
            }
        }, DEDUP_WINDOW)
    })

    const res_1 = await promise;
    return res_1.data.data;
}


/**
 * GET 请求
 *
 * @template T 响应数据类型
 * @param url   接口路径（相对 baseURL）
 * @param params URL 查询参数
 * @param config 额外配置（showLoading / skipAuth / skipDedup 等）
 */
export async function get<T = unknown>(
    url: string,
    params?: AnyObject,
    config?: AxiosRequestConfig
): Promise<T> {
    const fullUrl = params ? `${url}?${new URLSearchParams(params as Record<string, string>)}` : url
    if (config?.skipDedup) {
        const res = await instance.get<ApiResponse<T>>(url, { ...config, params })
        return res.data.data
    }
    return dedupedRequest<T>('GET', fullUrl, null, () =>
        instance.get<ApiResponse<T>>(url, { ...config, params })
    )
}


/**
 * POST 请求（JSON body）
 */
export async function post<T = unknown>(
  url: string,
  data?: unknown,
  config?: AxiosRequestConfig
): Promise<T> {
  if (config?.skipDedup) {
    const res = await instance.post<ApiResponse<T>>(url, data, config)
    return res.data.data
  }
  return dedupedRequest<T>('POST', url, data, () =>
    instance.post<ApiResponse<T>>(url, data, config)
  )
}

/**
 * PUT 请求（完整替换）
 */
export async function put<T = unknown>(
  url: string,
  data?: unknown,
  config?: AxiosRequestConfig
): Promise<T> {
  if (config?.skipDedup) {
    const res = await instance.put<ApiResponse<T>>(url, data, config)
    return res.data.data
  }
  return dedupedRequest<T>('PUT', url, data, () =>
    instance.put<ApiResponse<T>>(url, data, config)
  )
}

/**
 * PATCH 请求（局部更新）
 */
export async function patch<T = unknown>(
  url: string,
  data?: unknown,
  config?: AxiosRequestConfig
): Promise<T> {
  if (config?.skipDedup) {
    const res = await instance.patch<ApiResponse<T>>(url, data, config)
    return res.data.data
  }
  return dedupedRequest<T>('PATCH', url, data, () =>
    instance.patch<ApiResponse<T>>(url, data, config)
  )
}

/**
 * DELETE 请求
 */
export async function del<T = unknown>(
  url: string,
  config?: AxiosRequestConfig
): Promise<T> {
  if (config?.skipDedup) {
    const res = await instance.delete<ApiResponse<T>>(url, config)
    return res.data.data
  }
  return dedupedRequest<T>('DELETE', url, null, () =>
    instance.delete<ApiResponse<T>>(url, config)
  )
}

/**
 * 上传文件
 *
 * @param url        上传接口
 * @param formData   包含文件的 FormData
 * @param onProgress 进度回调 (0~100)
 */
export async function upload<T = unknown>(
  url: string,
  formData: FormData,
  onProgress?: (percent: number) => void
): Promise<T> {
  const res = await instance.post<ApiResponse<T>>(url, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    skipDedup: true, // 文件上传不去重
    onUploadProgress: (event) => {
      if (event.total && onProgress) {
        onProgress(Math.round((event.loaded * 100) / event.total))
      }
    },
  })
  return res.data.data
}

/**
 * 下载文件 — 触发浏览器下载
 *
 * @param url      接口路径
 * @param fileName 保存的文件名
 */
export async function download(url: string, fileName?: string): Promise<void> {
  const res = await instance.get(url, { responseType: 'blob', skipDedup: true })
  // responseType:'blob' 时 res.data 已经是 Blob，无需再 new Blob()
  const blob: Blob = res.data as Blob
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = fileName || 'download'
  link.click()
  URL.revokeObjectURL(link.href)
}

/** 导出原始 axios 实例（特殊场景用） */
export { instance as request }
