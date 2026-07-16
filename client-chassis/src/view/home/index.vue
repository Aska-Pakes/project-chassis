<template>
  <div class="home">
    <!-- ====== Hero + Mesh Gradient ====== -->
    <section class="hero">
      <div class="hero__gradient" aria-hidden="true" />
      <div class="hero__inner">
        <p class="hero__eyebrow">YOUR PLATFORM</p>
        <h1 class="hero__headline">开发、预览、发布</h1>
        <p class="hero__desc">
          从代码到生产环境只需数秒&mdash;&mdash;全球边缘网络、自动扩缩容、即时回滚，一切开箱即用。
        </p>
        <div class="hero__actions">
          <RouterLink to="/login" class="hero__pill">开始使用</RouterLink>
          <a href="#" class="hero__pill--secondary">查看文档</a>
        </div>
      </div>
    </section>

    <!-- ====== Features Grid ====== -->
    <section class="features">
      <div class="features__head">
        <p class="section-eyebrow">WHY CHOOSE US</p>
        <h2 class="section-heading">为现代团队打造</h2>
      </div>
      <div class="features__grid">
        <article v-for="item in features" :key="item.title" class="card">
          <div class="card__icon" v-html="item.icon" />
          <h3 class="card__title">{{ item.title }}</h3>
          <p class="card__body">{{ item.desc }}</p>
        </article>
      </div>
    </section>

    <!-- ====== CTA Band ====== -->
    <section class="cta">
      <div class="cta__inner">
        <p class="section-eyebrow">READY TO START</p>
        <h2 class="cta__headline">立即开始构建</h2>
        <p class="cta__body">连接你的 Git 仓库，几秒钟内即可获得一个全球可用的部署。</p>
        <RouterLink to="/login" class="hero__pill">免费开始</RouterLink>
      </div>
    </section>

    <!-- ====== Footer ====== -->
    <footer class="footer">
      <div class="footer__grid">
        <div v-for="col in footerCols" :key="col.title" class="footer__col">
          <h3 class="footer__title">{{ col.title }}</h3>
          <a v-for="link in col.links" :key="link" href="#" class="footer__link">{{ link }}</a>
        </div>
      </div>
      <div class="footer__bar">
        <span class="footer__brand">{{ APP_CONFIG.title }}</span>
        <span class="footer__copy">&copy; {{ year }}</span>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { RouterLink } from 'vue-router'
import { APP_CONFIG } from '@/config'

const year = new Date().getFullYear()

const features = [
  {
    icon: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M2 12h20"/><path d="M12 2a15.3 15.3 0 0 1 4 10 15.3 15.3 0 0 1-4 10 15.3 15.3 0 0 1-4-10 15.3 15.3 0 0 1 4-10z"/></svg>',
    title: '全球边缘网络',
    desc: '覆盖全球的边缘节点，用户始终访问最近的服务器，延迟降至最低。',
  },
  {
    icon: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/></svg>',
    title: 'Git 集成部署',
    desc: '推送代码即自动构建和部署，支持 GitHub、GitLab 等主流平台。',
  },
  {
    icon: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z"/><path d="M7 12h2M11 12h2M15 12h2"/></svg>',
    title: '实时分析',
    desc: '内置 Web Analytics，页面性能、用户行为一目了然，无需额外配置。',
  },
  {
    icon: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>',
    title: '安全默认开启',
    desc: '自动 SSL、DDoS 防护、环境变量加密，企业级安全无需配置。',
  },
  {
    icon: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="3" width="20" height="14" rx="2" ry="2"/><line x1="8" y1="21" x2="16" y2="21"/><line x1="12" y1="17" x2="12" y2="21"/></svg>',
    title: '预览部署',
    desc: '每个 PR 自动生成独立预览环境，团队审核后再合并，零线上意外。',
  },
  {
    icon: '<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><polyline points="1 4 1 10 7 10"/><path d="M3.51 15a9 9 0 1 0 2.13-9.36L1 10"/></svg>',
    title: '即时回滚',
    desc: '一键回退到任意历史版本，故障恢复按秒计，告别半夜救火。',
  },
]

const footerCols = [
  { title: '产品', links: ['功能', '定价', '更新日志', '文档'] },
  { title: '公司', links: ['关于', '博客', '招聘', '联系我们'] },
  { title: '资源', links: ['帮助中心', 'API 参考', '社区', '状态'] },
  { title: '法律', links: ['隐私政策', '服务条款', 'Cookie 设置'] },
]
</script>

<style scoped>
/* ========== Hero ========== */

.hero {
  position: relative;
  padding: var(--spacing-section) var(--spacing-lg);
  overflow: hidden;
}

.hero__gradient {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(80% 50% at 20% 30%, rgba(0,124,240,.10), transparent 60%),
    radial-gradient(60% 60% at 60% 20%, rgba(121,40,202,.08), transparent 60%),
    radial-gradient(50% 40% at 80% 60%, rgba(0,223,216,.08), transparent 50%),
    radial-gradient(40% 40% at 40% 80%, rgba(255,0,128,.06), transparent 50%);
  pointer-events: none;
}

.hero__inner {
  position: relative;
  max-width: 720px;
  margin: 0 auto;
  text-align: center;
}

.hero__eyebrow {
  font: var(--text-mono-eyebrow);
  color: var(--color-mute);
  text-transform: uppercase;
  margin-bottom: var(--spacing-md);
}

.hero__headline {
  font: var(--text-display-xl);
  color: var(--color-ink);
  letter-spacing: var(--ls-display-xl);
}

.hero__desc {
  margin-top: var(--spacing-lg);
  font: var(--text-body-lg);
  color: var(--color-body);
  max-width: 520px;
  margin-inline: auto;
}

.hero__actions {
  display: flex;
  justify-content: center;
  gap: var(--spacing-sm);
  margin-top: var(--spacing-xl);
}

.hero__pill {
  display: inline-flex;
  align-items: center;
  height: 40px;
  padding: 0 14px;
  font: var(--text-button-lg);
  color: var(--color-on-primary);
  background: var(--color-primary);
  border-radius: var(--rounded-pill);
  transition: background .15s;
}

.hero__pill:hover { background: #000; }

.hero__pill--secondary {
  display: inline-flex;
  align-items: center;
  height: 40px;
  padding: 0 14px;
  font: var(--text-button-lg);
  color: var(--color-ink);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-pill);
  transition: background .15s;
}

.hero__pill--secondary:hover { background: var(--color-hairline-soft); }

/* ========== Section labels ========== */

.section-eyebrow {
  font: var(--text-mono-eyebrow);
  color: var(--color-mute);
  text-transform: uppercase;
  margin-bottom: var(--spacing-md);
}

.section-heading {
  font: var(--text-heading-lg);
  color: var(--color-ink);
  letter-spacing: var(--ls-heading-lg);
}

/* ========== Features ========== */

.features {
  padding: 0 var(--spacing-lg) var(--spacing-3xl);
}

.features__head {
  max-width: 1200px;
  margin: 0 auto var(--spacing-xl);
}

.features__grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: var(--spacing-md);
}

.card {
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-md);
  padding: var(--spacing-lg);
  transition: box-shadow .2s;
}

.card:hover { box-shadow: var(--shadow-level-1); }

.card__icon {
  color: var(--color-ink);
  margin-bottom: var(--spacing-sm);
  display: flex;
}

.card__title {
  font: var(--text-heading-md);
  color: var(--color-ink);
  letter-spacing: var(--ls-heading-md);
  margin-bottom: var(--spacing-xs);
}

.card__body {
  font: var(--text-body-md);
  color: var(--color-body);
}

/* ========== CTA ========== */

.cta {
  padding: var(--spacing-4xl) var(--spacing-lg);
}

.cta__inner {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
}

.cta__headline {
  font: var(--text-heading-lg);
  color: var(--color-ink);
  letter-spacing: var(--ls-heading-lg);
}

.cta__body {
  margin-top: var(--spacing-md);
  font: var(--text-body-lg);
  color: var(--color-body);
  max-width: 480px;
  margin-inline: auto;
}

.cta .hero__pill { margin-top: var(--spacing-xl); }

/* ========== Footer ========== */

.footer {
  border-top: 1px solid var(--color-hairline);
  padding: var(--spacing-3xl) var(--spacing-lg);
}

.footer__grid {
  max-width: 1200px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--spacing-lg);
}

.footer__col {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xs);
}

.footer__title {
  font: var(--text-label-sm);
  color: var(--color-ink);
  margin-bottom: var(--spacing-xxs);
}

.footer__link {
  font: var(--text-body-sm);
  color: var(--color-body);
  transition: color .15s;
}

.footer__link:hover { color: var(--color-ink); }

.footer__bar {
  max-width: 1200px;
  margin: var(--spacing-2xl) auto 0;
  padding-top: var(--spacing-lg);
  border-top: 1px solid var(--color-hairline);
  display: flex;
  justify-content: space-between;
  font: var(--text-body-sm);
  color: var(--color-mute);
}

.footer__brand { font-weight: 600; }

/* ========== Responsive ========== */

@media (max-width: 1024px) {
  .features__grid { grid-template-columns: repeat(2, 1fr); }
}

@media (max-width: 640px) {
  .hero {
    padding: var(--spacing-4xl) var(--spacing-md);
  }

  .hero__headline { font-size: 36px; line-height: 40px; }

  .hero__actions {
    flex-direction: column;
    align-items: center;
  }

  .hero__pill,
  .hero__pill--secondary {
    width: 100%;
    justify-content: center;
  }

  .features {
    padding: 0 var(--spacing-md) var(--spacing-2xl);
  }

  .features__grid { grid-template-columns: 1fr; }

  .cta { padding: var(--spacing-3xl) var(--spacing-md); }

  .footer__grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
