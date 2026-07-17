<template>
  <div class="profile">
    <!-- ====== Header ====== -->
    <section class="profile__head">
      <p class="section-eyebrow">PROFILE</p>
      <h1 class="section-heading">个人主页</h1>
    </section>

    <!-- ====== 用户信息卡片 ====== -->
    <section class="profile__grid">
      <!-- 头像 + 基础信息 -->
      <article class="card card--info">
        <div class="card__hero">
          <div class="card__avatar" @click="previewAvatar">
            <img v-if="avatarUrl" :src="avatarUrl" :alt="userStore.displayName" class="card__avatar-img" />
            <span v-else class="card__avatar-letter">{{ avatarLetter }}</span>
            <span class="card__avatar-hint">查看头像</span>
          </div>
          <div class="card__identity">
            <h2 class="card__name">{{ userStore.displayName }}</h2>
            <p class="card__username">{{ userInfo?.username || '-' }}</p>
          </div>
        </div>

        <div class="card__stats">
          <div class="stat">
            <svg class="stat__icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
              stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="10" /><line x1="12" y1="8" x2="12" y2="12" /><line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <span class="stat__value">{{ roles.length ? roles.join('、') : '普通用户' }}</span>
            <span class="stat__label">角色</span>
          </div>
          <div class="stat">
            <svg class="stat__icon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
              stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 2l-2 2m-7.61 7.61a5.5 5.5 0 1 1-7.778 7.778 5.5 5.5 0 0 1 7.777-7.777zm0 0L15.5 7.5m0 0l3 3L22 7l-3-3m-3.5 3.5L19 4" />
            </svg>
            <span class="stat__value">{{ permissions.length }}</span>
            <span class="stat__label">权限项</span>
          </div>
        </div>
      </article>

      <!-- 联系信息 -->
      <article class="card">
        <h3 class="card__section-title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
            <polyline points="22,6 12,13 2,6" />
          </svg>
          联系信息
        </h3>
        <div class="contact-list">
          <div class="contact-row">
            <span class="contact-row__label">邮箱</span>
            <span class="contact-row__value">{{ userInfo?.email || '未设置' }}</span>
          </div>
          <div class="contact-row">
            <span class="contact-row__label">手机</span>
            <span class="contact-row__value">{{ userInfo?.phone || '未设置' }}</span>
          </div>
          <div class="contact-row">
            <span class="contact-row__label">ID</span>
            <span class="contact-row__value contact-row__value--mono">{{ userInfo?.id || '-' }}</span>
          </div>
        </div>
      </article>

      <!-- 权限列表 -->
      <article v-if="permissions.length" class="card">
        <h3 class="card__section-title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2" /><path d="M7 11V7a5 5 0 0 1 10 0v4" />
          </svg>
          权限
        </h3>
        <ul class="perm-list">
          <li v-for="perm in permissions" :key="perm" class="perm-item">{{ perm }}</li>
        </ul>
      </article>

      <article v-else class="card card--muted">
        <div class="card__placeholder">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1"
            stroke-linecap="round" stroke-linejoin="round" opacity="0.3">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2" /><path d="M7 11V7a5 5 0 0 1 10 0v4" />
          </svg>
          <p>暂无权限信息</p>
        </div>
      </article>
    </section>

    <!-- 头像大图预览 -->
    <Teleport to="body">
      <Transition name="img-fade">
        <div v-if="imgPreviewVisible" class="img-preview-overlay" @click.self="closePreview">
          <button class="img-preview-close" @click="closePreview" aria-label="关闭">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>
          </button>

          <!-- 缩放工具栏 -->
          <div class="img-preview-toolbar">
            <button class="img-preview-toolbar__btn" @click.stop="zoomOut" :disabled="previewScale <= 1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"><line x1="5" y1="12" x2="19" y2="12"/></svg>
            </button>
            <span class="img-preview-toolbar__label">{{ Math.round(previewScale * 100) }}%</span>
            <button class="img-preview-toolbar__btn" @click.stop="zoomIn" :disabled="previewScale >= 5">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
            </button>
            <button class="img-preview-toolbar__btn" @click.stop="resetZoom" :disabled="previewScale === 1">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M15 3h6v6M9 21H3v-6M21 3l-7 7M3 21l7-7"/></svg>
            </button>
          </div>

          <img
            v-if="largeAvatarUrl"
            :src="largeAvatarUrl"
            :alt="userStore.displayName"
            class="img-preview"
            :style="{ transform: `scale(${previewScale})` }"
            @click.stop
            @wheel.prevent="onPreviewWheel"
          />
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { API_CONFIG, AVATAR_SIZE } from '@/config'

const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo)
const roles = computed(() => userStore.roles)
const permissions = computed(() => userStore.permissions)
const avatarLetter = computed(() => (userStore.displayName || 'U').charAt(0).toUpperCase())
const imgPreviewVisible = ref(false)
const previewScale = ref(1)

const avatarUrl = computed(() => {
  if (!userStore.userInfo?.avatar) return undefined
  return API_CONFIG.fileBaseURL + userStore.userInfo.avatar + AVATAR_SIZE.default + '?t=' + userStore.nowTimestamp
})

const largeAvatarUrl = computed(() => {
  if (!userStore.userInfo?.avatar) return undefined
  return API_CONFIG.fileBaseURL + userStore.userInfo.avatar + AVATAR_SIZE.large + '?t=' + userStore.nowTimestamp
})

function previewAvatar() {
  if (!avatarUrl.value) return
  previewScale.value = 1
  imgPreviewVisible.value = true
}

function closePreview() {
  imgPreviewVisible.value = false
  previewScale.value = 1
}
function zoomIn()  { previewScale.value = Math.min(5, previewScale.value + 0.25) }
function zoomOut() { previewScale.value = Math.max(1, previewScale.value - 0.25) }
function resetZoom() { previewScale.value = 1 }
function onPreviewWheel(e: WheelEvent) {
  e.deltaY < 0 ? zoomIn() : zoomOut()
}
</script>

<style scoped>
/* ========== Layout ========== */

.profile {
  max-width: 800px;
  margin: 0 auto;
  padding: var(--spacing-3xl) var(--spacing-lg);
}

.profile__head { margin-bottom: var(--spacing-xl); }

.profile__grid {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

/* ========== Card modifiers ========== */

.card--muted { background: var(--color-hairline-soft); }

.card__section-title {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font: var(--text-label-sm);
  color: var(--color-ink);
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-sm);
  border-bottom: 1px solid var(--color-hairline);
}

/* ========== Info card hero ========== */

.card--info { padding: var(--spacing-xl); }

.card__hero {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.card__avatar {
  position: relative;
  width: 96px;
  height: 96px;
  padding: 4px;
  border: 1px dashed var(--color-mute);
  border-radius: 50%;
  cursor: pointer;
  flex-shrink: 0;
  transition: border-color 0.2s;
}

.card__avatar:hover { border-color: var(--color-ink); }
.card__avatar:hover .card__avatar-hint { opacity: 1; }

.card__avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: var(--rounded-full);
}

.card__avatar-letter {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--rounded-full);
  background: var(--color-primary);
  font: 600 28px/1 var(--font-sans);
  color: var(--color-on-primary);
}

.card__avatar-hint {
  position: absolute;
  inset: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.85);
  font: var(--text-body-sm-strong);
  color: var(--color-ink);
  opacity: 0;
  transition: opacity 0.2s;
  pointer-events: none;
}

.card__identity { min-width: 0; }

.card__name {
  font: var(--text-heading-md);
  color: var(--color-ink);
  letter-spacing: var(--ls-heading-md);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card__username {
  margin-top: var(--spacing-xxs);
  font: var(--text-body-md);
  color: var(--color-mute);
}

/* ========== Stats row ========== */

.card__stats {
  display: flex;
  gap: var(--spacing-xl);
  margin-top: var(--spacing-lg);
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-hairline);
}

.stat { display: flex; align-items: center; gap: var(--spacing-xs); }

.stat__icon { color: var(--color-mute); flex-shrink: 0; }

.stat__value { font: var(--text-body-md-strong); color: var(--color-ink); }

.stat__label { font: var(--text-body-sm); color: var(--color-mute); }

/* ========== Contact list ========== */

.contact-list { display: flex; flex-direction: column; }

.contact-row {
  display: flex; align-items: center; padding: var(--spacing-sm) 0;
}

.contact-row + .contact-row { border-top: 1px solid var(--color-hairline); }

.contact-row__label { width: 64px; font: var(--text-body-sm); color: var(--color-mute); flex-shrink: 0; }

.contact-row__value { font: var(--text-body-md); color: var(--color-ink); }

.contact-row__value--mono { font-family: var(--font-mono); font-size: 13px; }

/* ========== Permissions ========== */

.perm-list { display: flex; flex-wrap: wrap; gap: var(--spacing-xs); }

.perm-item {
  padding: var(--spacing-xxs) var(--spacing-sm);
  font: var(--text-body-sm); color: var(--color-body);
  background: var(--color-hairline-soft); border-radius: var(--rounded-sm);
}

/* ========== Placeholder ========== */

.card__placeholder {
  display: flex; flex-direction: column; align-items: center;
  gap: var(--spacing-sm); padding: var(--spacing-lg) 0;
  color: var(--color-mute); font: var(--text-body-sm);
}

/* ========== Image preview overlay ========== */

.img-preview-overlay {
  position: fixed; inset: 0; z-index: 2000;
  display: flex; align-items: center; justify-content: center;
  background: rgba(0, 0, 0, 0.7);
  cursor: zoom-out;
}

.img-preview-close {
  position: absolute; top: var(--spacing-lg); right: var(--spacing-lg);
  display: flex; align-items: center; justify-content: center;
  width: 40px; height: 40px;
  color: rgba(255, 255, 255, 0.8);
  background: rgba(255, 255, 255, 0.1);
  border-radius: var(--rounded-full);
  cursor: pointer;
  transition: background 0.15s;
}

.img-preview-close:hover { background: rgba(255, 255, 255, 0.2); }

.img-preview {
  max-width: 90vw; max-height: 90vh;
  object-fit: contain;
  border-radius: var(--rounded-sm);
  cursor: grab;
  transition: transform 0.15s ease;
}

/* ===== 缩放工具栏 ===== */

.img-preview-toolbar {
  position: absolute;
  bottom: var(--spacing-lg);
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 2px;
  padding: var(--spacing-xs);
  background: rgba(0, 0, 0, 0.5);
  border-radius: var(--rounded-sm);
  backdrop-filter: blur(4px);
}

.img-preview-toolbar__btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  color: rgba(255, 255, 255, 0.8);
  border-radius: var(--rounded-sm);
  transition: background 0.15s;
}

.img-preview-toolbar__btn:hover:not(:disabled) { background: rgba(255, 255, 255, 0.15); }
.img-preview-toolbar__btn:disabled { opacity: 0.3; cursor: default; }

.img-preview-toolbar__label {
  min-width: 48px;
  font: var(--text-mono-eyebrow);
  color: rgba(255, 255, 255, 0.7);
  text-align: center;
}

.img-fade-enter-active,
.img-fade-leave-active { transition: opacity 0.2s; }

.img-fade-enter-from,
.img-fade-leave-to { opacity: 0; }

/* ========== Responsive ========== */

@media (max-width: 640px) {
  .profile { padding: var(--spacing-xl) var(--spacing-md); }
  .card__hero { align-items: flex-start; }
  .card__avatar { width: 56px; height: 56px; }
  .card__stats { flex-direction: column; gap: var(--spacing-sm); }
}
</style>
