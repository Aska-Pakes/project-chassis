/**
 * 用户 Store
 * 管理用户认证信息、角色、权限等状态
 *
 * 持久化策略:
 *  写入: login/logout 中显式调用 storage.set/remove（同步，确保在 router.push 之前落盘）
 *  读取: persist 插件恢复阶段从 storage 读回 ref（页面刷新后）
 */
import { ref, computed } from 'vue'
import { defineStore } from 'pinia'
import { API_CONFIG, STORAGE_CONFIG } from '@/config'
import { resetRouter } from '@/router'
import { storage } from '@/utils/storage'
import type { UserInfo } from '@/types'

export const useUserStore = defineStore(
  'user',
  () => {
    // ========== 状态 ==========
    const token = ref<string>('')
    const refreshToken = ref<string>('')
    const userInfo = ref<UserInfo | null>(null)
    const timestamp = ref<number>(new Date().getTime())
    // const avatarUrl = ref<string | null>(userInfo.value?.avatar ? API_CONFIG.fileBaseURL + userInfo.value.avatar + size + "?t=" + timestamp : null)

    // ========== 计算属性 ==========
    const isLoggedIn = computed(() => !!token.value)
    const roles = computed(() => userInfo.value?.roles || [])
    const permissions = computed(() => userInfo.value?.permissions || [])
    const displayName = computed(
      () => userInfo.value?.nickname || userInfo.value?.username || '用户'
    )
    const nowTimestamp = computed(() => timestamp.value)
    // const avatarUrl = computed(() =>
    //   userInfo.value?.avatar ? API_CONFIG.fileBaseURL + userInfo.value.avatar : null
    // )

    // ========== 方法 ==========

    /**
     * 修改头像时间戳
     */
    function setTimestamp() {
      timestamp.value = new Date().getTime()
    }

    /**
     * 登录 — 写入 ref + 同步持久化到 localStorage
     *
     * 显式调用 storage.set 而非依赖 $subscribe，原因是：
     * login() 后紧跟 router.push()，router.beforeEach 守卫同步执行，
     * 而 $subscribe 默认 flush: 'pre' 在 Vue 异步队列中触发——写入尚未发生。
     */
    function login(newToken: string, newRefreshToken: string, info: UserInfo): void {
      token.value = newToken
      refreshToken.value = newRefreshToken
      userInfo.value = info

      // 同步写入存储，确保 router.push 前已落盘
      storage.set(STORAGE_CONFIG.userStoreKey, {
        token: newToken,
        refreshToken: newRefreshToken,
        userInfo: info,
      })
    }

    /**
     * 登出 — 清除 ref + 同步清除 localStorage + 重置路由
     */
    function logout(): void {
      token.value = ''
      refreshToken.value = ''
      userInfo.value = null
      storage.remove(STORAGE_CONFIG.userStoreKey)
      resetRouter()
    }

    /**
     * 更新用户信息（局部更新）
     */
    function updateUserInfo(partial: Partial<UserInfo>): void {
      if (userInfo.value) {
        userInfo.value = { ...userInfo.value, ...partial }
      }
    }

    return {
      token,
      refreshToken,
      userInfo,
      isLoggedIn,
      roles,
      permissions,
      displayName,
      nowTimestamp,
      // getAvatarUrl,
      timestamp,
      setTimestamp,
      login,
      logout,
      updateUserInfo,
    }
  },
  // persist 插件负责「恢复」—— 页面刷新时从 storage 读回 ref
  {
    // @ts-expect-error persist 由自定义 Pinia 插件提供
    persist: {
      key: STORAGE_CONFIG.userStoreKey,
      pick: ['token', 'refreshToken', 'userInfo'],
    },
  }
)
