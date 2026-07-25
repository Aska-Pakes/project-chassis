<template>
  <header class="nav-bar">
    <div class="nav-bar__inner">
      <!-- 品牌字标 → should be black Vercel-style wordmark -->
      <RouterLink to="/" class="nav-bar__brand">{{ APP_CONFIG.title }}</RouterLink>

      <!-- 导航链接（桌面端） -->
      <nav class="nav-bar__links">
        <RouterLink to="/home" class="nav-bar__link" exact-active-class="nav-bar__link--active">首页</RouterLink>
        <RouterLink to="/profile" class="nav-bar__link" exact-active-class="nav-bar__link--active">个人主页</RouterLink>
      </nav>

      <!-- 右侧操作区 -->
      <div class="nav-bar__actions">
        <template v-if="userStore.isLoggedIn">
          <div ref="profileRef" class="nav-bar__profile" @click="toggleDropdown" @mouseenter="openDropdown"
            @mouseleave="closeDropdown">
            <div class="nav-bar__avatar" aria-hidden="true">
              <img v-if="avatarUrl" :src="avatarUrl" :alt="userStore.displayName" />
              <span v-else class="nav-bar__avatar-letter">{{ avatarLetter }}</span>
            </div>
            <span class="nav-bar__name">{{ userStore.displayName }}</span>

            <Transition name="nav-drop">
              <ul v-show="dropdownOpen" class="nav-bar__menu" @click.stop>
                <li>
                  <RouterLink to="/profile" class="nav-bar__menu-link">个人主页</RouterLink>
                </li>
                <li>
                  <RouterLink to="/settings" class="nav-bar__menu-link">账号设置</RouterLink>
                </li>
                <li>
                  <RouterLink to="/security" class="nav-bar__menu-link">账号安全</RouterLink>
                </li>
                <li class="nav-bar__menu-divider" />
                <li><button type="button" class="nav-bar__menu-link" @click="handleLogout">退出登录</button></li>
              </ul>
            </Transition>
          </div>
        </template>

        <template v-else>
          <RouterLink to="/login" class="nav-bar__btn--primary">登录</RouterLink>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import router from '@/router'
import { useUserStore } from '@/stores/user'
import { AVATAR_SIZE, APP_CONFIG, API_CONFIG } from '@/config'

import { logoutApi } from '@/api/auth'

const userStore = useUserStore()
const dropdownOpen = ref(false)
const profileRef = ref<HTMLElement | null>(null)
let closeTimer: ReturnType<typeof setTimeout> | null = null

// const avatarUrl = computed(() =>  userStore.avatarUrl + AVATAR_SIZE.small + '?t=' + new Date().getTime())
const avatarUrl = computed(() => API_CONFIG.fileBaseURL + userStore.userInfo?.avatar + AVATAR_SIZE.default + '?t=' + userStore.nowTimestamp)
const avatarLetter = computed(() => (userStore.displayName || 'U').charAt(0).toUpperCase())

function toggleDropdown() {
  dropdownOpen.value = !dropdownOpen.value
}

function openDropdown() {
  if (closeTimer) { clearTimeout(closeTimer); closeTimer = null }
  dropdownOpen.value = true
}

function closeDropdown() {
  closeTimer = setTimeout(() => { dropdownOpen.value = false }, 150)
}

function onDocumentClick(event: MouseEvent) {
  if (profileRef.value && !profileRef.value.contains(event.target as Node)) {
    dropdownOpen.value = false
  }
}

onMounted(() => document.addEventListener('click', onDocumentClick))
onUnmounted(() => {
  document.removeEventListener('click', onDocumentClick)
  if (closeTimer) clearTimeout(closeTimer)
})

async function handleLogout() {
  if (!confirm('确定要退出登录吗？')) return
  try { await logoutApi(userStore.refreshToken) } catch { /* 即使后端失败也清除本地 */ }
  userStore.logout()
  router.push('/home')
  dropdownOpen.value = false
  
}
</script>

<style scoped>
/* ========== nav-bar ========== */

.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 100;
  background: var(--color-canvas);
  border-bottom: 1px solid var(--color-hairline);
}

.nav-bar__inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-sm) var(--spacing-lg);
  display: flex;
  align-items: center;
  height: 56px;
}

/* ========== 品牌 ========== */

.nav-bar__brand {
  font: var(--text-body-md);
  font-weight: 600;
  color: var(--color-ink);
}

/* ========== 导航链接 — nav-link (ghost, rounded full) ========== */

.nav-bar__links {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  margin-left: var(--spacing-lg);
}

.nav-bar__link {
  position: relative;
  padding: var(--spacing-xs) var(--spacing-sm);
  font: var(--text-body-md);
  color: var(--color-body);
  transition: color 0.15s;
}

.nav-bar__link::after {
  content: '';
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--color-ink);
  transform: scaleX(0);
  transition: transform 0.15s;
}

.nav-bar__link:hover,
.nav-bar__link--active {
  color: var(--color-ink);
}

.nav-bar__link:hover::after,
.nav-bar__link--active::after {
  transform: scaleX(1);
}

/* ========== 右侧操作区 ========== */

.nav-bar__actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  margin-left: auto;
}

/* primary — button-primary-sm (6px square, ink fill) */
.nav-bar__btn--primary {
  display: inline-flex;
  align-items: center;
  height: 36px;
  padding: 0px 14px;
  font: var(--text-button-md);
  letter-spacing: 0.15em;
  color: var(--color-on-primary);
  background: var(--color-primary);
  border-radius: var(--rounded-sm);
  transition: background 0.15s;
}

.nav-bar__btn--primary:hover {
  background: var(--color-ink);
}

/* ========== 用户头像 ========== */

.nav-bar__profile {
  position: relative;
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  cursor: pointer;
}

.nav-bar__avatar {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--rounded-full);
  background: var(--color-primary);
  overflow: hidden;
}

.nav-bar__avatar-letter {
  font: var(--text-label-sm);
  color: var(--color-on-primary);
}

.nav-bar__avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.nav-bar__name {
  font: var(--text-body-md);
  color: var(--color-body);
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 下拉菜单 — 中轴线对齐到头像右边缘附近 */
.nav-bar__menu {
  position: absolute;
  top: calc(100% + var(--spacing-xs));
  left: 24px;
  transform: translateX(-50%);
  min-width: 200px;
  padding: var(--spacing-sm);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  box-shadow: var(--shadow-level-2);
}

.nav-bar__menu-link {
  display: block;
  width: 100%;
  padding: var(--spacing-sm) var(--spacing-md);
  font: var(--text-body-md);
  color: var(--color-body);
  text-align: left;
  border-radius: var(--rounded-sm);
  transition: background 0.15s;
}

.nav-bar__menu-link:hover {
  background: var(--color-hairline-soft);
  color: var(--color-ink);
}

.nav-bar__menu-divider {
  height: 1px;
  margin: var(--spacing-xxs) var(--spacing-md);
  background: var(--color-hairline);
}

/* 下拉动画 */
.nav-drop-enter-active,
.nav-drop-leave-active {
  transition: opacity 0.15s, transform 0.15s;
}

.nav-drop-enter-from,
.nav-drop-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ========== 响应式 ========== */

@media (max-width: 640px) {
  .nav-bar__inner {
    padding: var(--spacing-sm) var(--spacing-md);
  }

  .nav-bar__links {
    display: none;
  }
}
</style>
