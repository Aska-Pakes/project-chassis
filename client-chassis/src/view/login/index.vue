<template>
  <div class="auth-page">
    <main class="auth-page__content">
      <!-- 卡片 — feature-card style: white elevated + hairline -->
      <div class="auth-card">
        <header class="auth-card__header">
          <h1 class="auth-card__brand">{{ APP_CONFIG.title }}</h1>
          <p class="auth-card__eyebrow">SIGN IN OR CREATE ACCOUNT</p>
        </header>

        <!-- 登录 / 注册切换 -->
        <nav class="auth-tabs">
          <button
            type="button"
            class="auth-tabs__item"
            :class="{ 'auth-tabs__item--active': mode === 'login' }"
            @click="switchMode('login')"
          >登录</button>
          <button
            type="button"
            class="auth-tabs__item"
            :class="{ 'auth-tabs__item--active': mode === 'register' }"
            @click="switchMode('register')"
          >注册</button>
        </nav>

        <!-- 错误提示 -->
        <transition name="fade">
          <p v-if="errorMsg" class="auth-card__error" role="alert">{{ errorMsg }}</p>
        </transition>

        <!-- 登录表单 -->
        <form v-if="mode === 'login'" key="login" class="auth-card__form" @submit.prevent="handleLogin">
          <FormField
            id="login-username"
            v-model="loginParams.username"
            label="用户名"
            placeholder="请输入用户名"
            autocomplete="username"
            :error="loginTouched.username ? loginErrors.username : undefined"
            @blur="loginTouched.username = true"
          />
          <FormField
            id="login-password"
            v-model="loginParams.password"
            type="password"
            label="密码"
            placeholder="请输入密码"
            autocomplete="current-password"
            :error="loginTouched.password ? loginErrors.password : undefined"
            @blur="loginTouched.password = true"
          />
          <button type="submit" class="auth-card__submit" :disabled="loading">
            {{ loading ? '登录中...' : '登录' }}
          </button>
        </form>

        <!-- 注册表单 -->
        <form v-else key="register" class="auth-card__form" @submit.prevent="handleRegister">
          <FormField
            id="register-username"
            v-model="registerParams.username"
            label="用户名"
            placeholder="4-10 位字母或数字"
            autocomplete="username"
            :error="registerTouched.username ? registerErrors.username : undefined"
            @blur="registerTouched.username = true"
          />
          <FormField
            id="register-nickname"
            v-model="registerParams.nickname"
            label="昵称"
            placeholder="2-10 位字母、数字或下划线"
            autocomplete="nickname"
            :error="registerTouched.nickname ? registerErrors.nickname : undefined"
            @blur="registerTouched.nickname = true"
          />
          <FormField
            id="register-password"
            v-model="registerParams.password"
            type="password"
            label="密码"
            placeholder="6-20 位字母与数字组合"
            autocomplete="new-password"
            :error="registerTouched.password ? registerErrors.password : undefined"
            @blur="registerTouched.password = true"
          />
          <FormField
            id="register-confirm"
            v-model="registerParams.confirmPassword"
            type="password"
            label="确认密码"
            placeholder="请再次输入密码"
            autocomplete="new-password"
            :error="registerTouched.confirmPassword ? registerErrors.confirmPassword : undefined"
            @blur="registerTouched.confirmPassword = true"
          />
          <button type="submit" class="auth-card__submit" :disabled="loading">
            {{ loading ? '注册中...' : '注册' }}
          </button>
        </form>

        <footer class="auth-card__footer">
          <button v-if="mode === 'login'" type="button" class="auth-card__footer-link" @click="switchMode('register')">
            还没有账号？立即注册
          </button>
          <button v-else type="button" class="auth-card__footer-link" @click="switchMode('login')">
            已有账号？立即登录
          </button>
        </footer>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { loginApi, registerApi } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import type { FieldErrors, LoginParams, RegisterParams } from '@/types'
import { touchAll } from '@/composables/useFormValidation'
import FormField from '@/components/FormField.vue'
import { APP_CONFIG } from '@/config'

type FormMode = 'login' | 'register'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const mode = ref<FormMode>('login')
const loading = ref(false)
const errorMsg = ref('')

const loginParams = reactive<LoginParams>({ username: 'Piter', password: '!a123456' })
const registerParams = reactive<RegisterParams>({ username: '', password: '', confirmPassword: '', nickname: '' })

const loginTouched = reactive<Record<keyof LoginParams, boolean>>({ username: false, password: false })
const registerTouched = reactive<Record<keyof RegisterParams, boolean>>({
  username: false, password: false, confirmPassword: false, nickname: false,
})

const loginErrors = computed<FieldErrors<LoginParams>>(() => {
  const errors: FieldErrors<LoginParams> = {}
  if (!loginParams.username.trim()) errors.username = '用户名不能为空'
  if (!loginParams.password) errors.password = '密码不能为空'
  return errors
})

const registerErrors = computed<FieldErrors<RegisterParams>>(() => {
  const errors: FieldErrors<RegisterParams> = {}
  const username = registerParams.username.trim()
  if (!username) errors.username = '用户名不能为空'
  else if (username.length < 4 || username.length > 10) errors.username = '用户名长度必须在4-10个字符之间'
  else if (!/^[a-zA-Z0-9]+$/.test(username)) errors.username = '用户名只能包含字母、数字'

  const password = registerParams.password
  if (!password) errors.password = '密码不能为空'
  else if (password.length < 6 || password.length > 20) errors.password = '密码长度必须在6-20个字符之间'
  else if (!/^(?=.*[a-zA-Z])(?=.*\d).{6,20}$/.test(password)) errors.password = '密码必须包含字母与数字'

  if (!registerParams.confirmPassword) errors.confirmPassword = '确认密码不能为空'
  else if (registerParams.confirmPassword !== password) errors.confirmPassword = '两次输入的密码不一致'

  const nickname = registerParams.nickname.trim()
  if (!nickname) errors.nickname = '昵称不能为空'
  else if (nickname.length < 2 || nickname.length > 10) errors.nickname = '昵称长度必须在2-10个字符之间'
  else if (!/^[a-zA-Z0-9_]+$/.test(nickname)) errors.nickname = '昵称只能包含字母、数字和下划线'

  return errors
})

function switchMode(target: FormMode) { mode.value = target; errorMsg.value = '' }

function validate<T extends object>(touched: Record<keyof T, boolean>, errors: FieldErrors<T>): boolean {
  touchAll(touched)
  return Object.keys(errors).length === 0
}

// function getErrorMessage(error: unknown, fallback: string): string {
//   return error instanceof Error ? error.message : fallback
// }

async function handleLogin() {
  errorMsg.value = ''
  if (!validate(loginTouched, loginErrors.value)) return
  loading.value = true
  try {
    const res = await loginApi(loginParams)
    userStore.login(res.token, res.refreshToken, res.userInfo)
    router.push((route.query.redirect as string) || '/home')
  } catch (error) {
    console.error(error)
    errorMsg.value = '登录失败，请检查用户名或密码'
    loginParams.password = ''
  } finally { loading.value = false }
}

async function handleRegister() {
  errorMsg.value = ''
  if (!validate(registerTouched, registerErrors.value)) return
  loading.value = true
  try {
    const res = await registerApi(registerParams)
    userStore.login(res.token, res.refreshToken, res.userInfo)
    router.push((route.query.redirect as string) || '/home')
  } catch (error) {
    console.error(error)
    errorMsg.value = '注册失败，请稍后重试'
  } finally { loading.value = false }
}
</script>

<style scoped>
/* ========== 页面 ========== */

.auth-page {
  min-height: calc(100vh - 56px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-lg);
}

.auth-page__content {
  width: 100%;
  max-width: 440px;
}

/* ========== feature-card — hairline white card ========== */

.auth-card {
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  padding: var(--spacing-xl);
}

.auth-card__header {
  text-align: center;
  margin-bottom: var(--spacing-lg);
}

.auth-card__brand {
  font: var(--text-heading-md);
  color: var(--color-ink);
  letter-spacing: var(--ls-heading-md);
}

/* mono-eyebrow */
.auth-card__eyebrow {
  margin-top: var(--spacing-xs);
  font: var(--text-mono-eyebrow);
  color: var(--color-mute);
  text-transform: uppercase;
}

/* ========== 切换标签 ========== */

.auth-tabs {
  display: flex;
  gap: var(--spacing-xs);
  margin-bottom: var(--spacing-lg);
}

.auth-tabs__item {
  flex: 1;
  padding: var(--spacing-xs) 0;
  font: var(--text-label-sm);
  color: var(--color-body);
  text-align: center;
  border-radius: var(--rounded-sm);
  transition: color 0.15s, background 0.15s;
}

.auth-tabs__item:hover {
  color: var(--color-ink);
  background: var(--color-hairline-soft);
}

.auth-tabs__item--active {
  color: var(--color-ink);
  background: var(--color-hairline-soft);
}

/* ========== 错误提示 ========== */

.auth-card__error {
  padding: var(--spacing-sm) var(--spacing-md);
  margin-bottom: var(--spacing-lg);
  font: var(--text-body-sm);
  color: var(--color-error-deep);
  background: var(--color-warning-soft);
  border: 1px solid var(--color-error);
  border-radius: var(--rounded-sm);
}

/* ========== 表单 ========== */

.auth-card__form {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

/* 提交按钮 — button-primary pill */
.auth-card__submit {
  width: 100%;
  height: 40px;
  margin-top: var(--spacing-xs);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font: var(--text-button-md);
  color: var(--color-on-primary);
  background: var(--color-primary);
  border-radius: var(--rounded-pill);
  transition: background 0.15s;
}

.auth-card__submit:hover:not(:disabled) { background: #000; }
.auth-card__submit:disabled { background: var(--color-mute); cursor: not-allowed; }

/* ========== 底部链接 ========== */

.auth-card__footer {
  margin-top: var(--spacing-lg);
  text-align: center;
}

.auth-card__footer-link {
  font: var(--text-body-md);
  color: var(--color-link);
  transition: color 0.15s;
}

.auth-card__footer-link:hover { color: var(--color-link-deep); }

.fade-enter-active, .fade-leave-active { transition: opacity 0.15s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

@media (max-width: 480px) {
  .auth-page {
    padding: var(--spacing-md);
    align-items: flex-start;
    padding-top: 56px;
  }
  .auth-card { padding: var(--spacing-lg); }
}
</style>
