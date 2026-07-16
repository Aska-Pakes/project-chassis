/**
 * 浏览器存储工具
 *
 * 对 localStorage 增强封装：
 *   - AES 加密（防止 Application 面板直接查看明文 Token）
 *   - 过期时间（默认 7 天无操作后自动清除）
 *   - 前缀隔离（多项目共存不冲突）
 *
 * 加密/解密失败时自动降级为明文读写，确保核心功能不受影响。
 */
import { STORAGE_CONFIG } from '@/config'
import { encrypt, decrypt } from './crypto'

interface StorageItem<T> {
  value: T
  expiry: number
}

interface StorageOptions {
  prefix?: string
  /** 是否加密存储，默认 true */
  encrypt?: boolean
}

function createStorage(options: StorageOptions = {}) {
  const { prefix = '', encrypt: doEncrypt = true } = options
  const memoryFallback = new Map<string, string>()
  const useLocalStorage = isStorageSupported('local')

  const getKey = (key: string): string => `${prefix}${key}`

  function set<T = unknown>(
    key: string,
    value: T,
    expiryMs: number = STORAGE_CONFIG.defaultExpiry
  ): void {
    const item: StorageItem<T> = {
      value,
      expiry: expiryMs < 0 ? -1 : Date.now() + expiryMs,
    }
    let data = JSON.stringify(item)

    if (doEncrypt) {
      try {
        data = encrypt(data)
      } catch {
        // 加密失败 → 降级为明文（不中断写入）
      }
    }

    const finalKey = getKey(key)
    if (useLocalStorage) {
      try {
        localStorage.setItem(finalKey, data)
      } catch {
        memoryFallback.set(finalKey, data)
      }
    } else {
      memoryFallback.set(finalKey, data)
    }
  }

  function get<T = unknown>(key: string): T | null {
    const finalKey = getKey(key)
    let raw: string | null

    if (useLocalStorage) {
      raw = localStorage.getItem(finalKey)
    } else {
      raw = memoryFallback.get(finalKey) ?? null
    }

    if (!raw) return null

    if (doEncrypt) {
      try {
        const decrypted = decrypt(raw)
        // 解密成功 → 用解密结果
        raw = decrypted || raw
      } catch {
        // 解密失败 → 保留原文尝试 JSON.parse（兼容明文数据）
      }
    }

    try {
      const item = JSON.parse(raw) as StorageItem<T>
      if (item.expiry !== -1 && Date.now() > item.expiry) {
        remove(key)
        return null
      }
      return item.value
    } catch {
      // 解析失败 → 清除无效数据
      remove(key)
      return null
    }
  }

  function remove(key: string): void {
    const finalKey = getKey(key)
    if (useLocalStorage) {
      localStorage.removeItem(finalKey)
    } else {
      memoryFallback.delete(finalKey)
    }
  }

  function clear(): void {
    if (useLocalStorage) {
      const toRemove: string[] = []
      for (let i = 0; i < localStorage.length; i++) {
        const k = localStorage.key(i)
        if (k?.startsWith(prefix)) toRemove.push(k)
      }
      toRemove.forEach((k) => localStorage.removeItem(k))
    } else {
      for (const k of memoryFallback.keys()) {
        if (k.startsWith(prefix)) memoryFallback.delete(k)
      }
    }
  }

  function has(key: string): boolean {
    return get(key) !== null
  }

  return { set, get, remove, clear, has }
}

function isStorageSupported(type: 'local' | 'session' = 'local'): boolean {
  try {
    const s = type === 'local' ? localStorage : sessionStorage
    s.setItem('__test__', '1')
    s.removeItem('__test__')
    return true
  } catch {
    return false
  }
}

/** 默认存储实例 — 启用 AES 加密 */
export const storage = createStorage({ prefix: 'APP_', encrypt: true })
