/**
 * Pinia 持久化插件
 *
 * 职责:
 *   **恢复**: store 创建时从 storage 读回数据，覆盖 ref 默认值
 *   **监听**: store 变更时同步写入 storage（作为兜底，非主要写入路径）
 *
 * 注意: 对于登录等「写后立即跳转」的场景，应由 store 的 action 方法
 * 显式调用 storage.set（见 user.ts），不依赖此处的 $subscribe，
 * 因为 router.beforeEach 守卫同步执行，早于 Vue 的异步 flush。
 */
import type { PiniaPluginContext } from 'pinia'
import { storage } from '@/utils/storage'
import type { AnyObject } from '@/types'

export interface PersistOptions {
  key: string
  pick?: string[]
  omit?: string[]
}

export function createPersistPlugin(context: PiniaPluginContext): void {
  const { store, options } = context
  const persist = (options as { persist?: PersistOptions }).persist
  if (!persist) return

  const { key, pick, omit } = persist

  // ========== 恢复阶段 ==========
  const saved = storage.get<Record<string, unknown>>(key)
  if (saved && typeof saved === 'object') {
    if (pick && pick.length > 0) {
      pick.forEach((field) => {
        if (field in saved) {
          ;(store as AnyObject)[field] = saved[field]
        }
      })
    } else {
      Object.keys(saved).forEach((field) => {
        if (!omit || !omit.includes(field)) {
          ;(store as AnyObject)[field] = saved[field]
        }
      })
    }
  }

  // ========== 监听阶段（兜底） ==========
  store.$subscribe(
    (_mutation, state) => {
      const dataToSave: Record<string, unknown> = {}
      if (pick && pick.length > 0) {
        pick.forEach((field) => {
          dataToSave[field] = (state as AnyObject)[field]
        })
      } else {
        Object.keys(state as object).forEach((field) => {
          if (!omit || !omit.includes(field)) {
            dataToSave[field] = (state as AnyObject)[field]
          }
        })
      }
      storage.set(key, dataToSave)
    },
    { detached: true, flush: 'sync' }
  )
}
