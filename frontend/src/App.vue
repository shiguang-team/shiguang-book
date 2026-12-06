<template>
  <el-container class="layout">
    <NavBar />

    <el-main class="main">
      <router-view />
    </el-main>

    <el-footer class="footer">拾光小组 · 校园二手书交易平台</el-footer>
  </el-container>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

<style>
:root {
  --sg-bg: #f6f7f9;
  --sg-card-bg: #ffffff;
  --sg-surface-muted: #f2f3f5;
  --sg-text-primary: #303133;
  --sg-text-secondary: #909399;
  --sg-border: #ebeef5;
}
html.dark {
  --sg-bg: #141414;
  --sg-card-bg: #1d1e1f;
  --sg-surface-muted: #262727;
  --sg-text-primary: #e5eaf3;
  --sg-text-secondary: #a3a6ad;
  --sg-border: #363637;
}
body {
  margin: 0;
  background: var(--sg-bg);
  color: var(--sg-text-primary);
  font-family: system-ui, -apple-system, 'Microsoft YaHei', sans-serif;
  transition: background-color 0.2s, color 0.2s;
}
.main {
  max-width: 1080px;
  width: 100%;
  margin: 0 auto;
  box-sizing: border-box;
  padding: 0 12px;
}
.footer {
  text-align: center;
  color: var(--sg-text-secondary);
  font-size: 12px;
  line-height: 48px;
}
</style>