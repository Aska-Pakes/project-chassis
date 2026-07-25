<template>
  <div class="security">
    <section class="security__head">
      <p class="section-eyebrow">SECURITY</p>
      <h1 class="section-heading">账号安全</h1>
    </section>

    <div class="security__grid">
      <!-- 修改密码 -->
      <article class="card">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2" /><path d="M7 11V7a5 5 0 0 1 10 0v4" />
          </svg>
          密码
        </h3>
        <div class="info-row">
          <div class="info-row__text">
            <span class="info-row__label">登录密码</span>
            <span class="info-row__hint">定期更换密码有助于保护账号安全</span>
          </div>
          <button type="button" class="btn-ghost" @click="openPwEdit">修改</button>
        </div>
      </article>

      <!-- 两步验证 (示例) -->
      <article class="card card--muted">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <rect x="3" y="11" width="18" height="11" rx="2" ry="2" /><path d="M7 11V7a5 5 0 0 1 10 0v4" />
            <circle cx="12" cy="16" r="1" />
          </svg>
          两步验证
        </h3>
        <div class="info-row">
          <div class="info-row__text">
            <span class="info-row__label">尚未启用</span>
            <span class="info-row__hint">开启后需要手机验证码才能登录</span>
          </div>
          <span class="info-row__badge info-row__badge--off">未启用</span>
        </div>
      </article>

      <!-- 登录设备 (示例) -->
      <article class="card">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <rect x="2" y="3" width="20" height="14" rx="2" ry="2" /><line x1="8" y1="21" x2="16" y2="21" /><line x1="12" y1="17" x2="12" y2="21" />
          </svg>
          登录设备
        </h3>
        <div class="device-list">
          <div class="device-row">
            <div class="device-row__info">
              <span class="device-row__name">Windows · Chrome</span>
              <span class="device-row__meta">当前设备 · 刚刚</span>
            </div>
            <span class="info-row__badge info-row__badge--on">当前</span>
          </div>
        </div>
      </article>

      <!-- 登录历史 (示例) -->
      <article class="card">
        <h3 class="card__title">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" />
          </svg>
          最近登录
        </h3>
        <div class="timeline">
          <div class="timeline__item">
            <span class="timeline__action">登录成功</span>
            <span class="timeline__meta">Windows · Chrome · 北京 · 刚刚</span>
          </div>
          <div class="timeline__item">
            <span class="timeline__action">登录成功</span>
            <span class="timeline__meta">macOS · Safari · 北京 · 2 小时前</span>
          </div>
        </div>
      </article>

      <!-- 注销账号 (示例) -->
      <article class="card">
        <h3 class="card__title card__title--danger">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"
            stroke-linecap="round" stroke-linejoin="round">
            <polyline points="3 6 5 6 21 6" /><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
          </svg>
          注销账号
        </h3>
        <div class="info-row">
          <div class="info-row__text">
            <span class="info-row__hint">注销后所有数据将被永久删除，不可恢复。</span>
          </div>
          <span class="info-row__badge info-row__badge--off">不可用</span>
        </div>
      </article>
    </div>

    <!-- 密码修改弹窗 -->
    <Teleport to="body">
      <Transition name="modal-fade">
        <div v-if="pwEditVisible" class="modal-overlay" @click.self="closePwEdit">
          <Transition name="modal-panel" appear>
            <div v-if="pwEditVisible" class="modal-panel">
              <header class="modal-panel__header">
                <h3 class="modal-panel__title">修改密码</h3>
                <button type="button" class="modal-panel__close" @click="closePwEdit">&times;</button>
              </header>
              <div class="modal-panel__body">
                <FormField id="pw-old" v-model="pwForm.oldPassword" type="password" label="当前密码"
                  placeholder="请输入当前密码"
                  :error="pwTouched.oldPassword ? pwErrors.oldPassword : undefined"
                  @blur="pwTouched.oldPassword = true" />
                <FormField id="pw-new" v-model="pwForm.newPassword" type="password" label="新密码"
                  placeholder="6-20 位字母与数字组合"
                  :error="pwTouched.newPassword ? pwErrors.newPassword : undefined"
                  @blur="pwTouched.newPassword = true" />
                <FormField id="pw-confirm" v-model="pwForm.confirmPassword" type="password" label="确认新密码"
                  placeholder="请再次输入新密码"
                  :error="pwTouched.confirmPassword ? pwErrors.confirmPassword : undefined"
                  @blur="pwTouched.confirmPassword = true" />
              </div>
              <footer class="modal-panel__footer">
                <button type="button" class="modal-btn modal-btn--secondary" @click="closePwEdit" :disabled="pwSaving">取消</button>
                <button type="button" class="modal-btn modal-btn--primary" @click="savePassword" :disabled="pwSaving">
                  {{ pwSaving ? '保存中...' : '保存' }}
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
import { computed, reactive, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { changePasswordApi } from '@/api/auth'
import { touchAll } from '@/composables/useFormValidation'
import FormField from '@/components/FormField.vue'

const userStore = useUserStore()
const pwEditVisible = ref(false)
const pwSaving = ref(false)

// ========== 密码表单 ==========

const pwForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwTouched = reactive({ oldPassword: false, newPassword: false, confirmPassword: false })

const pwErrors = computed(() => {
  const errors: Record<string, string> = {}
  if (!pwForm.oldPassword) errors.oldPassword = '请输入当前密码'
  const pwd = pwForm.newPassword
  if (!pwd) errors.newPassword = '新密码不能为空'
  else if (pwd.length < 6 || pwd.length > 20) errors.newPassword = '密码长度必须在6-20个字符之间'
  else if (!/^(?=.*[a-zA-Z])(?=.*\d).{6,20}$/.test(pwd)) errors.newPassword = '密码必须包含字母与数字'
  if (!pwForm.confirmPassword) errors.confirmPassword = '确认新密码不能为空'
  else if (pwForm.confirmPassword !== pwd) errors.confirmPassword = '两次输入的密码不一致'
  return errors
})

function openPwEdit() {
  pwForm.oldPassword = ''
  pwForm.newPassword = ''
  pwForm.confirmPassword = ''
  pwTouched.oldPassword = false
  pwTouched.newPassword = false
  pwTouched.confirmPassword = false
  pwEditVisible.value = true
}

function closePwEdit() {
  if (pwSaving.value) return
  pwEditVisible.value = false
}

async function savePassword() {
  touchAll(pwTouched)
  if (Object.keys(pwErrors.value).length > 0) return
  pwSaving.value = true
  try {
    await changePasswordApi({ oldPassword: pwForm.oldPassword, newPassword: pwForm.newPassword })
    pwEditVisible.value = false
  } catch (e) {
    alert(e instanceof Error ? e.message : '修改失败')
  } finally { pwSaving.value = false }
}
</script>

<style scoped>
/* ========== Layout ========== */

.security {
  max-width: 700px;
  margin: 0 auto;
  padding: var(--spacing-3xl) var(--spacing-lg);
}

.security__head { margin-bottom: var(--spacing-xl); }

.security__grid {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

/* ========== Card modifiers ========== */

.card {
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  padding: var(--spacing-lg);
}

.card--muted { background: var(--color-hairline-soft); }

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

.card__title--danger { color: var(--color-error); }

/* ========== Info row ========== */

.info-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-row__text {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-row__label {
  font: var(--text-body-md);
  color: var(--color-ink);
}

.info-row__hint {
  font: var(--text-body-sm);
  color: var(--color-mute);
}

.info-row__badge {
  padding: 2px var(--spacing-sm);
  font: var(--text-body-sm);
  border-radius: var(--rounded-sm);
}

.info-row__badge--on {
  color: var(--color-link);
  background: var(--color-link-soft);
}

.info-row__badge--off {
  color: var(--color-mute);
  background: var(--color-hairline-soft);
}

.btn-ghost {
  display: inline-flex;
  align-items: center;
  height: 32px;
  padding: 0 var(--spacing-sm);
  font: var(--text-button-md);
  color: var(--color-body);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-sm);
  transition: background .15s;
}

.btn-ghost:hover { background: var(--color-hairline-soft); color: var(--color-ink); }

/* ========== Device list ========== */

.device-list { display: flex; flex-direction: column; }

.device-row {
  display: flex; align-items: center; justify-content: space-between;
  padding: var(--spacing-sm) 0;
}

.device-row__info {
  display: flex; flex-direction: column; gap: 2px;
}

.device-row__name { font: var(--text-body-md); color: var(--color-ink); }
.device-row__meta { font: var(--text-body-sm); color: var(--color-faint); }

/* ========== Timeline ========== */

.timeline { display: flex; flex-direction: column; gap: var(--spacing-sm); }

.timeline__item {
  display: flex; flex-direction: column; gap: 2px;
  padding-left: var(--spacing-md);
  border-left: 2px solid var(--color-hairline);
}

.timeline__action { font: var(--text-body-sm-strong); color: var(--color-ink); }
.timeline__meta { font: var(--text-body-sm); color: var(--color-faint); }

/* ========== Modal ========== */

.modal-overlay {
  position: fixed; inset: 0; z-index: 200;
  display: flex; align-items: center; justify-content: center;
  padding: var(--spacing-lg);
  background: rgba(0, 0, 0, 0.55);
}

.modal-panel {
  width: 100%; max-width: 420px;
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  box-shadow: var(--shadow-level-2);
}

.modal-panel__header {
  display: flex; align-items: center; justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-hairline);
}

.modal-panel__title { font: var(--text-label-sm); color: var(--color-ink); }

.modal-panel__close {
  width: 28px; height: 28px;
  display: flex; align-items: center; justify-content: center;
  font-size: 18px; color: var(--color-mute);
  border-radius: var(--rounded-sm);
  transition: color 0.15s, background 0.15s;
}

.modal-panel__close:hover { color: var(--color-ink); background: var(--color-hairline-soft); }

.modal-panel__body {
  padding: var(--spacing-lg);
  display: flex; flex-direction: column; gap: var(--spacing-md);
}

.modal-panel__footer {
  display: flex; justify-content: flex-end; gap: var(--spacing-sm);
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--color-hairline);
}

.modal-btn {
  height: 36px; padding: 0 var(--spacing-lg);
  font: var(--text-button-md); border-radius: var(--rounded-sm);
  cursor: pointer; transition: background 0.15s, border-color 0.15s;
}

.modal-btn--secondary {
  color: var(--color-body); background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
}

.modal-btn--secondary:hover:not(:disabled) { border-color: var(--color-ink); color: var(--color-ink); }
.modal-btn--secondary:disabled { opacity: 0.5; cursor: not-allowed; }

.modal-btn--primary {
  color: var(--color-on-primary); background: var(--color-primary);
  border: 1px solid var(--color-primary);
}

.modal-btn--primary:hover:not(:disabled) { background: #000; }
.modal-btn--primary:disabled { opacity: 0.5; cursor: not-allowed; }

/* ========== transitions ========== */

.modal-fade-enter-active, .modal-fade-leave-active { transition: opacity 0.2s ease; }
.modal-fade-enter-from, .modal-fade-leave-to { opacity: 0; }

.modal-panel-enter-active {
  transition: opacity 0.25s ease, transform 0.25s cubic-bezier(0.16, 1, 0.3, 1);
}
.modal-panel-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease-in;
}
.modal-panel-enter-from { opacity: 0; transform: translateY(12px) scale(0.97); }
.modal-panel-leave-to { opacity: 0; transform: translateY(8px) scale(0.98); }

/* ========== Responsive ========== */

@media (max-width: 640px) {
  .security { padding: var(--spacing-xl) var(--spacing-md); }
}
</style>
