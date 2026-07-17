/**
 * Axios 拦截器集合
 *
 * 请求拦截:
 *   1. Token 注入 — 从 persist storage 读取，附 sa-token header
 *   2. 全局 Loading — 计数器模式，并发不闪烁
 *
 * 响应拦截:
 *   1. 业务状态码解析 — code !== 200 统一 reject
 *   2. Token 无感刷新 — 401 时 refreshToken 换新 token，重试原请求
 *   3. 失败重试 — 网络错误指数退避（默认最多 3 次）
 *
 * 注意: 请求去重已移至 index.ts 的请求方法包装层（Promise 级别），不在此处理
 */

import type { AxiosError, AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from "axios"
import { storage } from "../storage"
import { API_CONFIG, HTTP_CODE, STORAGE_CONFIG } from "@/config"
import { handleHttpError, isCancelError } from "./error-handler"
import type { ApiResponse, PersistedUserData } from "@/types"

/**
 * 请求拦截器
 * @param instance 
 */
export function setupRequestInterceptors(instance: AxiosInstance): void {
    instance.interceptors.request.use((config: InternalAxiosRequestConfig) => {
        // 是否跳过 token 注入（默认 false，白名单接口使用）
        if (!config.skipAuth) {
            const token = getPersistedToken()// 获取token
            // 有登录token则添加至请求头中
            if (token && config.headers) {
                // config.headers[API_CONFIG.tokenKey] = token
                // config.headers.set(API_CONFIG.tokenKey, token)
                config.headers.Authorization = `Bearer ${token}`
            }
        }

        // 全局 Loading 计数器（待实现 AppStore 后启用）
        // if (config.showLoading) { useAppStore().startLoading() }

        return config
    },
        (error) => Promise.reject(error)
    )
}

/**
 * 响应拦截器
 * @param instance 
 */
export function setupResponseInterceptors(instance: AxiosInstance): void {
    instance.interceptors.response.use((response: AxiosResponse) => {

        // 全局 Loading 关闭（待实现 AppStore 后启用）
        // if (response.config.showLoading) { useAppStore().stopLoading() }

        // 提取响应状态码和状态信息
        const { code, message } = response.data as ApiResponse
        // 状态码非200
        if (code !== undefined && code !== HTTP_CODE.SUCCESS) {
            return Promise.reject(new Error(message || '请求失败'))
        }

        return response
    },
        async (error: AxiosError) => {
            if (isCancelError(error)) return Promise.reject(error)

            // 全局 Loading 关闭（待实现 AppStore 后启用）
            // if (error.config?.showLoading) { useAppStore().stopLoading() }

            // 认证失败或过期 Token 无感刷新
            if (error.response?.status === 401) {
                const retryResult = await handle401AndRetry(error, instance)
                if (retryResult) return retryResult
                window.location.href = '/login'
                return Promise.reject(error)
            }

            // 网络错误重试
            const config = error.config
            if (config && !error.response) {
                const defaults = instance.defaults as Record<string, unknown>
                const maxRetry = (config.retryCount ?? defaults['retryCount'] ?? 3) as number
                const retried = (config._retryCount ?? 0) as number

                if (retried < maxRetry) {
                    config._retryCount = retried + 1
                    const delay = (
                        (config as unknown as Record<string, unknown>)['retryDelay'] ??
                        defaults['retryDelay'] ??
                        1000
                    ) as number
                    await new Promise((resolve) => setTimeout(resolve, delay * Math.pow(2, retried)))
                    return instance.request(config)
                }
            }
            // 处理 HTTP 错误 — 将 Axios 错误转为用户友好的消息
            const msg = handleHttpError(error)
            if (msg) console.error(`[Request Error] ${msg}`, error)

            return Promise.reject(error)
        }
    )
}


// ============ token 无感刷新方法 =============

let isRefreshing = false; // 是否已有刷新正在进行
let refreshQueue: Array<{ resolve: (token: string) => void, reject: (error: Error) => void }> = []; // 刷新队列

/**
 * 发送token刷新请求
 * @param error 
 * @param instance 
 * @returns 
 */
async function handle401AndRetry(error: AxiosError, instance: AxiosInstance): Promise<AxiosResponse | null> {
    const config = error.config

    if (!config) return null
    if (config.url?.includes('/auth/refresh')) return null

    // 已有刷新进行中 → 排队
    if (isRefreshing) {
        return new Promise((resolve, reject) => {
            // 添加进刷新队列中，等待执行
            refreshQueue.push({
                resolve: async (newToken: string) => {
                    if (config.headers) {
                        // config.headers[API_CONFIG.tokenKey] = newToken
                        config.headers.Authorization = `Bearer ${newToken}`
                    }
                    try {
                        const retryRes = await instance.request(config)
                        resolve(retryRes)
                    } catch (e) {
                        reject(e as Error)
                    }
                },
                reject,
            })
        })
    }

    isRefreshing = true
    const newToken = await tryRefreshToken()

    if (newToken) {
        if (config.headers) {
            // config.headers[API_CONFIG.tokenKey] = newToken
            config.headers.Authorization = `Bearer ${newToken}`
        }
        for (const item of refreshQueue) item.resolve(newToken)
        refreshQueue = []
        isRefreshing = false
        try {
            return await instance.request(config)
        } catch {
            return null
        }
    }

    // 刷新失败
    for (const item of refreshQueue) item.reject(new Error('登录已过期'))
    refreshQueue = []
    isRefreshing = false
    storage.remove(STORAGE_CONFIG.userStoreKey)
    return null
}

/**
 * 获取新的tokne
 * @returns 
 */
async function tryRefreshToken(): Promise<string | null> {
    // 从 persist key 读取 refreshToken
    const refreshToken = getPersistedRefreshToken()
    if (!refreshToken) return null

    try {
        // 独立 axios 实例（避免本实例拦截器递归）
        const axios = (await import('axios')).default
        const baseURL = API_CONFIG.baseURL;
        const res = await axios.post<ApiResponse<{ token: string; refreshToken?: string }>>(
            `${baseURL}/auth/refresh`,
            { refreshToken }
        )
        if (res.data.code === HTTP_CODE.SUCCESS && res.data.data?.token) {
            const newToken = res.data.data.token
            updatePersistedToken(newToken)
            if (res.data.data.refreshToken) {
                const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
                if (data) {
                    data.refreshToken = res.data.data.refreshToken
                    storage.set(STORAGE_CONFIG.userStoreKey, data)
                }
            }
            return newToken
        }
        return null
    } catch {
        return null
    }
}

/** 从 persist key 读取 refreshToken */
function getPersistedRefreshToken(): string {
    const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
    return data?.refreshToken || ''
}

/** 更新 persist key 中的 token（刷新成功后调用） */
function updatePersistedToken(newToken: string): void {
    const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
    if (data) {
        data.token = newToken
        storage.set(STORAGE_CONFIG.userStoreKey, data)
    }
}

/** 从 persist key 读取 token */
function getPersistedToken(): string {
    const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
    return data?.token || ''
}
