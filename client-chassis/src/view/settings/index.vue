<template>
  <div class="settings">
    <!-- ====== Header ====== -->
    <section class="settings__head">
      <p class="section-eyebrow">SETTINGS</p>
      <h1 class="section-heading">账号设置</h1>
    </section>

    <div class="settings__grid">

      <!-- ====== 头像 ====== -->
      <article class="card">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2" />
            <circle cx="8.5" cy="8.5" r="1.5" />
            <polyline points="21 15 16 10 5 21" />
          </svg>
          头像
        </h3>
        <div class="avatar-section">
          <div
            class="avatar-section__preview"
            :class="{ 'avatar-section__preview--uploading': uploading }"
            @click="openFilePicker"
          >
            <img v-if="avatarUrl" :src="avatarUrl" :alt="userStore.displayName"
              class="card__avatar-img" />
            <span v-else class="card__avatar-letter">{{ avatarLetter }}</span>
            <span v-if="uploading" class="avatar-section__uploading">
              <span class="avatar-section__spinner" />
            </span>
            <span v-else class="card__avatar-hint">修改头像</span>
          </div>
          <div class="avatar-section__actions">
            <p class="form__hint">支持 JPG / PNG / WebP，最大 5 MB，自动压缩至 512px。</p>
          </div>
        </div>
      </article>

      <!-- ====== 基本信息 ====== -->
      <article class="card">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
            <circle cx="12" cy="7" r="4" />
          </svg>
          基本信息
          <button type="button" class="card__title-btn" @click="openInfoEdit" aria-label="编辑信息">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
              stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 20h9"/><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4Z"/>
            </svg>
          </button>
        </h3>
        <div class="form">
          <div class="form__row">
            <label class="form__label" for="set-username">用户名</label>
            <input id="set-username" class="form__input form__input--muted" :value="userInfo?.username || ''" disabled />
          </div>
          <div class="form__row">
            <label class="form__label" for="set-nickname">昵称</label>
            <input id="set-nickname" class="form__input" :value="userInfo?.nickname || ''" disabled placeholder="未设置" />
          </div>
          <div class="form__row">
            <label class="form__label" for="set-email">邮箱</label>
            <input id="set-email" class="form__input" :value="userInfo?.email || ''" disabled placeholder="未设置" />
          </div>
          <div class="form__row">
            <label class="form__label" for="set-phone">手机号</label>
            <input id="set-phone" class="form__input" :value="userInfo?.phone || ''" disabled placeholder="未设置" />
          </div>
        </div>
      </article>

      <!-- ====== 偏好设置 (示例) ====== -->
      <article class="card">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="3" />
            <path
              d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z" />
          </svg>
          偏好设置
        </h3>
        <div class="pref-list">
          <div class="pref-row">
            <div class="pref-row__info">
              <span class="pref-row__label">配色主题</span>
              <span class="pref-row__hint">浅色 / 深色 / 跟随系统</span>
            </div>
            <span class="pref-row__value pref-row__value--muted">跟随系统</span>
          </div>
          <div class="pref-row">
            <div class="pref-row__info">
              <span class="pref-row__label">语言</span>
              <span class="pref-row__hint">界面显示语言</span>
            </div>
            <span class="pref-row__value pref-row__value--muted">简体中文</span>
          </div>
        </div>
      </article>

      <!-- ====== 会话管理 ====== -->
      <article class="card">
        <h3 class="card__title card__title--danger">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
            <polyline points="16 17 21 12 16 7" />
            <line x1="21" y1="12" x2="9" y2="12" />
          </svg>
          会话管理
        </h3>
        <div class="session-info">
          <p>当前已登录。你可以在这里管理活动会话、查看登录历史。</p>
        </div>
        <button type="button" class="btn-ghost btn-ghost--danger" @click="handleLogout">
          退出当前账号
        </button>
      </article>
    </div>

    <input ref="fileInputRef" type="file" accept="image/*" class="visually-hidden" @change="handleFileChange" />
    <AvatarCropModal v-model:visible="cropVisible" :file="selectedFile" @confirm="handleCropConfirm" />

    <!-- 信息编辑弹窗 -->
    <Teleport to="body">
      <Transition name="modal-fade">
        <div v-if="infoEditVisible" class="modal-overlay" @click.self="closeInfoEdit">
          <Transition name="modal-panel" appear>
            <div v-if="infoEditVisible" class="modal-panel">
              <header class="modal-panel__header">
                <h3 class="modal-panel__title">编辑信息</h3>
                <button type="button" class="modal-panel__close" @click="closeInfoEdit">&times;</button>
              </header>
              <div class="modal-panel__body">
                <FormField id="edit-nickname" v-model="editForm.nickname" label="昵称" placeholder="请输入昵称" />
                <FormField id="edit-email" v-model="editForm.email" label="邮箱" placeholder="请输入邮箱" />
                <FormField id="edit-phone" v-model="editForm.phone" label="手机号" placeholder="请输入手机号" />
              </div>
              <footer class="modal-panel__footer">
                <button type="button" class="modal-btn modal-btn--secondary" @click="closeInfoEdit" :disabled="infoSaving">取消</button>
                <button type="button" class="modal-btn modal-btn--primary" @click="saveInfo" :disabled="infoSaving">
                  {{ infoSaving ? '保存中...' : '保存' }}
                </button>
              </footer>
            </div>
          </Transition>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { storage } from '@/utils/storage'
import { API_CONFIG, AVATAR_SIZE, STORAGE_CONFIG } from '@/config'
import type { PersistedUserData } from '@/types'
import { logoutApi } from '@/api/auth'
import { uploadAvatar } from '@/api/file'
import { updateUserInfoApi } from '@/api/auth'
import FormField from '@/components/FormField.vue'
import AvatarCropModal from '@/components/AvatarCropModal.vue'

const router = useRouter()
const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const avatarLetter = computed(() => (userStore.displayName || 'U').charAt(0).toUpperCase())

const fileInputRef = ref<HTMLInputElement | null>(null)
const cropVisible = ref(false)
const selectedFile = ref<File | null>(null)
const uploading = ref(false)

// ========== 信息编辑 ==========

const infoEditVisible = ref(false)
const infoSaving = ref(false)
const editForm = reactive({ nickname: '', email: '', phone: '' })

function openInfoEdit() {
  editForm.nickname = userStore.userInfo?.nickname || ''
  editForm.email = userStore.userInfo?.email || ''
  editForm.phone = userStore.userInfo?.phone || ''
  infoEditVisible.value = true
}

function closeInfoEdit() {
  if (infoSaving.value) return
  infoEditVisible.value = false
}

async function saveInfo() {
  infoSaving.value = true
  try {
    await updateUserInfoApi({
      nickname: editForm.nickname,
      email: editForm.email,
      phone: editForm.phone,
    })
    // 更新本地 store + persist
    userStore.updateUserInfo({
      nickname: editForm.nickname,
      email: editForm.email,
      phone: editForm.phone,
    })
    const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
    if (data?.userInfo) {
      Object.assign(data.userInfo, {
        nickname: editForm.nickname,
        email: editForm.email,
        phone: editForm.phone,
      })
      storage.set(STORAGE_CONFIG.userStoreKey, data)
    }
    infoEditVisible.value = false
  } catch (e) {
    alert(e instanceof Error ? e.message : '保存失败')
  } finally {
    infoSaving.value = false
  }
}

const avatarUrl = computed(() => API_CONFIG.fileBaseURL + userStore.userInfo?.avatar + AVATAR_SIZE.default + '?t=' + userStore.nowTimestamp)


function openFilePicker() {
  fileInputRef.value?.click()
}

async function handleFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return
  selectedFile.value = file
  cropVisible.value = true
  target.value = ''
}

async function handleCropConfirm(blob: Blob) {
  try {
    uploading.value = true
    const res = await uploadAvatar(blob)
    const avatar = res.url
    if (!userStore.userInfo?.avatar) {
      userStore.updateUserInfo({ avatar })
      const data = storage.get<PersistedUserData>(STORAGE_CONFIG.userStoreKey)
      if (data?.userInfo) {
        data.userInfo.avatar = avatar
        storage.set(STORAGE_CONFIG.userStoreKey, data)
      }
    }
    userStore.setTimestamp()
  } catch (error) {
    alert(error instanceof Error ? error.message : '头像上传失败')
  } finally {
    uploading.value = false
  }
}

async function handleLogout() {
  if (!confirm('确定要退出登录吗？')) return
  try {
    await logoutApi(userStore.refreshToken)
  } catch { /* 即使后端失败也清除本地 */ }
  userStore.logout()
  router.push('/login')
}


</script>

<style scoped>
/* ========== Layout ========== */

.settings {
  max-width: 700px;
  margin: 0 auto;
  padding: var(--spacing-3xl) var(--spacing-lg);
}

.settings__head {
  margin-bottom: var(--spacing-xl);
}

.settings__grid {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

/* ========== Card modifiers ========== */

.card__title {
  display: flex;
  align-items: center;
  gap: var(--spacing-xs);
  font: var(--text-label-sm);
  color: var(--color-ink);
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-sm);
  border-bottom: 1px solid var(--color-hairline);
}

.card__title--danger {
  color: var(--color-error);
}

.card__title-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-left: auto;
  color: var(--color-mute);
  border-radius: var(--rounded-sm);
  padding: 2px;
  transition: color 0.15s, background 0.15s;
}

.card__title-btn:hover {
  color: var(--color-ink);
  background: var(--color-hairline-soft);
}

/* ========== Avatar section ========== */

.avatar-section {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
}

.avatar-section__preview:hover {
  border-color: var(--color-ink);
}

.avatar-section__preview:hover .card__avatar-hint {
  opacity: 1;
}

.card__avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

.card__avatar-letter {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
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

/* ===== 上传中遮罩 ===== */

.avatar-section__uploading {
  position: absolute;
  inset: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.85);
}

.avatar-section__spinner {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 2px solid var(--color-hairline);
  border-top-color: var(--color-ink);
  animation: spin 0.7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.visually-hidden {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  white-space: nowrap;
  border: 0;
}

.avatar-section__preview {
  position: relative;
  width: 96px;
  height: 96px;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed var(--color-mute);
  border-radius: 50%;
  cursor: pointer;
  flex-shrink: 0;
  transition: border-color 0.2s;
}

.avatar-section__actions {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
  min-width: 0;
}

.btn-ghost {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 32px;
  padding: 0 var(--spacing-sm);
  font: var(--text-button-md);
  color: var(--color-body);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-sm);
  transition: background 0.15s;
  width: fit-content;
}

.btn-ghost:disabled {
  opacity: 0.35;
  cursor: not-allowed;
}

.btn-ghost:hover {
  background: var(--color-hairline-soft);
}

.btn-ghost--danger {
  color: var(--color-error);
}

.btn-ghost--danger:hover {
  border-color: var(--color-error);
}

/* ========== Form rows ========== */

.form {
  display: flex;
  flex-direction: column;
}

.form__row {
  display: flex;
  align-items: center;
  padding: var(--spacing-sm) 0;
}

.form__row+.form__row {
  border-top: 1px solid var(--color-hairline);
}

.form__label {
  width: 88px;
  font: var(--text-body-sm);
  color: var(--color-mute);
  flex-shrink: 0;
}

.form__input {
  flex: 1;
  height: 36px;
  padding: 0 var(--spacing-sm);
  font: var(--text-body-md);
  color: var(--color-ink);
  background: transparent;
}

.form__input:disabled {
  color: var(--color-body);
  cursor: default;
}

.form__input--muted:disabled {
  color: var(--color-mute);
}

.form__input::placeholder {
  color: var(--color-faint);
}

/* ========== Preference list ========== */

.pref-list {
  display: flex;
  flex-direction: column;
}

.pref-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-sm) 0;
}

.pref-row+.pref-row {
  border-top: 1px solid var(--color-hairline);
}

.pref-row__info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.pref-row__label {
  font: var(--text-body-md);
  color: var(--color-ink);
}

.pref-row__hint {
  font: var(--text-body-sm);
  color: var(--color-faint);
}

.pref-row__value--muted {
  font: var(--text-body-sm);
  color: var(--color-mute);
}

/* ========== Session ========== */

.session-info {
  margin-bottom: var(--spacing-md);
}

.session-info p {
  font: var(--text-body-sm);
  color: var(--color-mute);
}

/* ========== Modal ========== */

.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 200;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
  background: rgba(0, 0, 0, 0.55);
}

.modal-panel {
  width: 100%;
  max-width: 420px;
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  box-shadow: var(--shadow-level-2);
}

.modal-panel__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-hairline);
}

.modal-panel__title {
  font: var(--text-label-sm);
  color: var(--color-ink);
}

.modal-panel__close {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: var(--color-mute);
  border-radius: var(--rounded-sm);
  transition: color 0.15s, background 0.15s;
}

.modal-panel__close:hover {
  color: var(--color-ink);
  background: var(--color-hairline-soft);
}

.modal-panel__body {
  padding: var(--spacing-lg);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.modal-panel__footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-sm);
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--color-hairline);
}

.modal-btn {
  height: 36px;
  padding: 0 var(--spacing-lg);
  font: var(--text-button-md);
  border-radius: var(--rounded-sm);
  cursor: pointer;
  transition: background 0.15s, border-color 0.15s;
}

.modal-btn--secondary {
  color: var(--color-body);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
}

.modal-btn--secondary:hover:not(:disabled) { border-color: var(--color-ink); color: var(--color-ink); }
.modal-btn--secondary:disabled { opacity: 0.5; cursor: not-allowed; }

.modal-btn--primary {
  color: var(--color-on-primary);
  background: var(--color-primary);
  border: 1px solid var(--color-primary);
}

.modal-btn--primary:hover:not(:disabled) { background: #000; }
.modal-btn--primary:disabled { opacity: 0.5; cursor: not-allowed; }

/* ========== modal transitions ========== */

.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.2s ease;
}
.modal-fade-enter-from,
.modal-fade-leave-to { opacity: 0; }

.modal-panel-enter-active {
  transition: opacity 0.25s ease, transform 0.25s cubic-bezier(0.16, 1, 0.3, 1);
}
.modal-panel-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease-in;
}
.modal-panel-enter-from {
  opacity: 0;
  transform: translateY(12px) scale(0.97);
}
.modal-panel-leave-to {
  opacity: 0;
  transform: translateY(8px) scale(0.98);
}

/* ========== Responsive ========== */

@media (max-width: 640px) {
  .settings {
    padding: var(--spacing-xl) var(--spacing-md);
  }

  .form__row {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-xxs);
  }

  .form__label {
    width: auto;
  }

  .form__input {
    width: 100%;
  }
}
</style>
