<template>
  <div class="not-found">
    <p class="not-found__eyebrow">404 ERROR</p>
    <h1 class="not-found__headline">页面未找到</h1>
    <p class="not-found__desc">你访问的页面不存在或已被移除，请检查 URL 后重试。</p>
    <RouterLink to="/" class="not-found__btn">返回首页</RouterLink>
  </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<style scoped>
/* ========== 404 — Vercel minimal ========== */

.not-found {
  min-height: calc(100vh - 48px);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  padding: var(--spacing-lg);
  gap: var(--spacing-md);
}

.not-found__eyebrow {
  font: var(--text-mono-eyebrow);
  color: var(--color-mute);
  text-transform: uppercase;
}

.not-found__headline {
  font: var(--text-display-xl);
  color: var(--color-ink);
  letter-spacing: var(--ls-display-xl);
}

.not-found__desc {
  font: var(--text-body-lg);
  color: var(--color-body);
  max-width: 400px;
}

/* button-primary pill */
.not-found__btn {
  display: inline-flex;
  align-items: center;
  height: 40px;
  margin-top: var(--spacing-sm);
  padding: 0px 14px;
  font: var(--text-button-lg);
  color: var(--color-on-primary);
  background: var(--color-primary);
  border-radius: var(--rounded-pill);
  transition: background 0.15s;
}

.not-found__btn:hover { background: #000; }

@media (max-width: 640px) {
  .not-found__headline {
    font-size: 36px;
    line-height: 40px;
  }
}
</style>
