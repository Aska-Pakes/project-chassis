<template>
    <div class="layout">

        <!-- 头部导航栏 -->
        <AppHeader />

        <!-- 内容主体 -->
        <main class="main">
            <RouterView />
        </main>

        <!-- 页脚 -->
        <!-- <AppFooter /> -->
    </div>
</template>

<script setup lang="ts">
import AppHeader from '@/components/AppHeader.vue';
// import AppFooter from '@/components/AppFooter.vue';
</script>

<style scoped>
.layout {
    min-height: 100vh;
    display: flex;
    flex-direction: column;
}

.main {
    flex: 1;
    padding-top: 48px;
}
</style>