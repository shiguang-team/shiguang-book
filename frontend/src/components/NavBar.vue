<template>
  <el-header class="header">
    <div class="brand" role="button" tabindex="0" @click="$router.push('/')" @keyup.enter="$router.push('/')">
      拾光<span class="sub">校园二手书</span>
    </div>
    <div class="actions">
      <el-button
        text
        size="small"
        :aria-label="isDark ? '切换为浅色模式' : '切换为深色模式'"
        @click="toggleTheme"
      >
        {{ isDark ? '浅色模式' : '深色模式' }}
      </el-button>
      <el-button text size="small" :class="{ 'nav-active': route.path === '/wants' }" @click="$router.push('/wants')">求购专区</el-button>
      <el-button type="primary" plain size="small" :class="{ 'nav-active': route.path === '/publish' }" @click="$router.push('/publish')">发布书籍</el-button>
      <template v-if="user">
        <el-button text size="small" :class="{ 'nav-active': route.path === '/favorites' }" @click="$router.push('/favorites')">我的收藏</el-button>
        <el-badge :value="unreadCount" :hidden="unreadCount <= 0" :max="99" class="badge-wrap">
          <el-button text size="small" :class="{ 'nav-active': route.path === '/profile' }" @click="$router.push('/profile')">{{ user.nickname }}</el-button>
        </el-badge>
        <el-button text size="small" @click="handleLogout">退出</el-button>
      </template>
      <template v-else>
        <el-button text size="small" @click="$router.push('/login')">登录</el-button>
        <el-button text size="small" @click="$router.push('/register')">注册</el-button>
      </template>
    </div>
  </el-header>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api'

const router = useRouter()
const route = useRoute()
const user = ref(null)
const unreadCount = ref(0)
let pollTimer = null
let ws = null
let reconnectTimer = null

const isDark = ref(localStorage.getItem('theme') === 'dark')

function toggleTheme() {
  isDark.value = !isDark.value
  document.documentElement.classList.toggle('dark', isDark.value)
  localStorage.setItem('theme', isDark.value ? 'dark' : 'light')
}

function refreshUser() {
  try {
    const raw = localStorage.getItem('user')
    user.value = raw ? JSON.parse(raw) : null
  } catch {
    user.value = null
  }
}

async function fetchUnreadCount() {
  if (!localStorage.getItem('token')) {
    unreadCount.value = 0
    return
  }
  try {
    const data = await request.get('/messages/unread-count')
    unreadCount.value = data?.unreadCount || 0
  } catch {
    // 忽略轮询瞬时错误
  }
}

function closeWebSocket() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (ws) {
    ws.onclose = null
    ws.close()
    ws = null
  }
}

function connectWebSocket() {
  const token = localStorage.getItem('token')
  if (!token) {
    closeWebSocket()
    return
  }
  if (ws && (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING)) {
    return
  }
  const proto = location.protocol === 'https:' ? 'wss:' : 'ws:'
  const url = `${proto}//${location.host}/api/ws/messages?token=${encodeURIComponent(token)}`
  try {
    ws = new WebSocket(url)
    ws.onmessage = (event) => {
      try {
        const msg = JSON.parse(event.data)
        if (msg.type === 'UNREAD_COUNT') {
          unreadCount.value = msg.unreadCount || 0
          if (msg.preview) {
            ElMessage.info(`收到新留言：${msg.preview}`)
          }
        } else if (msg.type === 'WANT_MATCH' && msg.bookTitle) {
          ElMessage.success(`求购匹配提醒：新上架《${msg.bookTitle}》符合你的求购《${msg.wantTitle}》`)
          window.dispatchEvent(new Event('want-matched'))
        }
      } catch {
        // 忽略非 JSON 心跳帧
      }
    }
    ws.onclose = () => {
      ws = null
      if (localStorage.getItem('token')) {
        reconnectTimer = setTimeout(connectWebSocket, 10000)
      }
    }
  } catch {
    // 降级依赖兜底轮询
  }
}

function handleStorageSync(event) {
  if (event.key === 'token' || event.key === 'user') {
    refreshUser()
    if (!localStorage.getItem('token')) {
      unreadCount.value = 0
      closeWebSocket()
      if (route.meta.auth) {
        router.replace('/login')
      }
    } else {
      fetchUnreadCount()
      connectWebSocket()
    }
  }
}

function handleAuthChanged() {
  refreshUser()
  if (!localStorage.getItem('token')) {
    unreadCount.value = 0
    closeWebSocket()
  }
}

async function handleLogout() {
  try {
    if (localStorage.getItem('token')) {
      await request.post('/auth/logout')
    }
  } catch {
    // 即使网络异常也继续清理本地登录态
  } finally {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    user.value = null
    unreadCount.value = 0
    closeWebSocket()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}

watch(
  () => route.fullPath,
  () => {
    refreshUser()
    fetchUnreadCount()
    connectWebSocket()
  }
)

onMounted(() => {
  refreshUser()
  fetchUnreadCount()
  connectWebSocket()
  pollTimer = setInterval(() => {
    if (!ws || ws.readyState !== WebSocket.OPEN) {
      fetchUnreadCount()
    }
  }, 30000)
  window.addEventListener('unread-updated', fetchUnreadCount)
  window.addEventListener('storage', handleStorageSync)
  window.addEventListener('auth-changed', handleAuthChanged)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
  closeWebSocket()
  window.removeEventListener('unread-updated', fetchUnreadCount)
  window.removeEventListener('storage', handleStorageSync)
  window.removeEventListener('auth-changed', handleAuthChanged)
})
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
  min-height: 60px;
  height: auto;
  padding: 8px 16px;
  background: var(--sg-card-bg);
  border-bottom: 1px solid var(--sg-border);
}
.brand {
  font-size: 20px;
  font-weight: 700;
  color: var(--sg-accent, #c0392b);
  cursor: pointer;
}
.brand .sub {
  font-size: 12px;
  font-weight: 400;
  color: var(--sg-text-muted, #909399);
  margin-left: 8px;
}
.actions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}
.badge-wrap :deep(.el-badge__content.is-fixed) {
  top: 4px;
  right: 6px;
}
.nav-active {
  color: var(--sg-accent, #c0392b);
  font-weight: 600;
}
</style>
