import { STORAGE_CONFIG } from "@/config";
import { decrypt, encrypt } from "./crypto";

/** 存储项元数据 — 包装过期时间等信息 */
interface StorageItem<T> {
  /** 存储的数据 */
  value: T
  /** 过期时间戳 (ms)，-1 表示永不过期 */
  expiry: number
}


/**
 * 创建带前缀的存储工具实例
 *
 * @param prefix - 存储 key 的统一前缀，用于避免多项目 key 冲突
 * @param encryptContent - 是否对存储内容加密
 */
function createStorage(options?: { prefix?: string; encrypt?: boolean }) {
  const { prefix = '', encrypt: encryptContent = false } = options || {}
  /** 使用内存 Map 作为降级方案 */
  const memoryFallback = new Map<string, string>()
  /** 是否使用 localStorage */
  const useLocalStorage = isStorageSupported('local')

  /** 给 key 添加统一前缀 */
  const getKey = (key: string): string => `${prefix}${key}`

  /**
   * 写入数据
   *
   * @param key - 存储键
   * @param value - 存储值（自动 JSON 序列化）
   * @param expiryMs - 过期时间(ms)，默认使用全局配置的 7 天
   */
  function set<T = unknown>(key: string, value: T, expiryMs: number = STORAGE_CONFIG.defaultExpiry): void {

    const item: StorageItem<T> = { value, expiry: expiryMs < 0 ? -1 : Date.now() + expiryMs }

    let data = JSON.stringify(item)

    // 判断是否需要对内容进行加密
    if (encryptContent) {
      data = encrypt(data)
    }
    const finalKey = getKey(key)
    // 判断是否保存至localStorage
    if (useLocalStorage) {
      localStorage.setItem(finalKey, data)
    } else {
      memoryFallback.set(finalKey, data)
    }
  }

  /**
     * 读取数据
     *
     * @param key - 存储键
     * @returns 存储的值，如果已过期或不存在则返回 null
     */
  function get<T = unknown>(key: string): T | null {

    const finalKey = getKey(key)
    let raw: string | null

    if (useLocalStorage) {
      raw = localStorage.getItem(finalKey)
    } else {
      raw = memoryFallback.get(finalKey) ?? null
    }

    if (raw === null || raw === undefined) return null

    // 解密加密的数据
    if (encryptContent) {
      try {
        raw = decrypt(raw)
      } catch {
        remove(key)
        return null
      }
    }

    // 判断是否过期
    try {
      const item = JSON.parse(raw) as StorageItem<T>
      if (item.expiry !== -1 && Date.now() > item.expiry) {
        remove(key)
        return null
      }
      return item.value
    } catch {
      remove(key)
      return null
    }
  }

  /** 删除指定 key */
  function remove(key: string): void {
    const finalKey = getKey(key)
    if (useLocalStorage) {
      localStorage.removeItem(finalKey)
    } else {
      memoryFallback.delete(finalKey)
    }
  }

  /** 清空所有带前缀的存储项 */
  function clear(): void {
    const keysToRemove: string[] = []
    if (useLocalStorage) {
      for (let i = 0; i < localStorage.length; i++) {
        const k = localStorage.key(i)
        if (k && k.startsWith(prefix)) {
          keysToRemove.push(k)
        }
      }
      keysToRemove.forEach((k) => localStorage.removeItem(k))
    } else {
      memoryFallback.forEach((_, k) => {
        if (k.startsWith(prefix)) memoryFallback.delete(k)
      })
    }
  }

  /** 检查 key 是否存在且未过期 */
  function has(key: string): boolean {
    return get(key) !== null
  }


  return { set, get, remove, clear, has }
}

/**
* 判断当前环境是否支持 localStorage
*/
function isStorageSupported(type: 'local' | 'session' = 'local'): boolean {
  try {
    const s = type === 'local' ? localStorage : sessionStorage
    const testKey = '__storage_test__'
    s.setItem(testKey, '1')
    s.removeItem(testKey)
    return true
  } catch {
    return false
  }
}

/**
 * 导出默认存储实例（用于用户信息、token 等本地持久化）
 */
export const storage = createStorage({
  prefix: 'APP_',
  encrypt: true, // 对敏感信息启用加密
})

