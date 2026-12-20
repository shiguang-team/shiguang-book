<template>
  <div class="profile">
    <el-card shadow="never">
      <h2>{{ user?.nickname || '个人中心' }}</h2>
      <p class="sub">{{ user?.phone }} · {{ user?.dept }}</p>
    </el-card>

    <el-tabs v-model="tab" class="tabs" @tab-change="onTabChange">
      <el-tab-pane label="我发布的书籍" name="books">
        <div class="tool-bar">
          <el-input
            v-model="bookKeyword"
            placeholder="搜索书名关键词"
            clearable
            size="small"
            style="max-width: 220px"
          />
          <el-radio-group v-model="bookStatusFilter" size="small">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="on">在售</el-radio-button>
            <el-radio-button value="off">已下架</el-radio-button>
          </el-radio-group>
        </div>

        <el-table :data="pagedBooks" size="small">
          <el-table-column prop="title" label="书名" min-width="160" />
          <el-table-column prop="price" label="价格" width="80">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '在售' : '已下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="210">
            <template #default="{ row }">
              <el-button link type="primary" @click="$router.push(`/publish?id=${row.id}`)">编辑</el-button>
              <el-button link type="primary" @click="toggle(row)">
                {{ row.status === 1 ? '下架' : '重新上架' }}
              </el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-if="filteredBooks.length > pageSize"
          background
          small
          layout="prev, pager, next"
          :total="filteredBooks.length"
          :page-size="pageSize"
          v-model:current-page="bookPage"
          class="pager"
        />
      </el-tab-pane>

      <el-tab-pane name="messages">
        <template #label>
          <span>消息会话与回复</span>
          <el-badge v-if="totalUnread > 0" :value="totalUnread" :max="99" class="tab-badge" />
        </template>

        <div class="tool-bar msg-tools">
          <el-input
            v-model="msgKeyword"
            placeholder="搜索书名、对方昵称或留言内容"
            clearable
            size="small"
            style="max-width: 240px"
          />
          <el-switch v-model="onlyUnreadThreads" active-text="只看未读" size="small" />
          <el-button
            size="small"
            plain
            :disabled="totalUnread === 0"
            @click="markAllRead"
          >
            全部标为已读
          </el-button>
        </div>

        <el-empty v-if="filteredThreads.length === 0" description="暂无符合条件的留言会话" :image-size="60" />
        <el-card v-for="t in filteredThreads" :key="t.key" shadow="never" class="thread-card">
          <div class="thread-head">
            <div class="thread-title-wrap">
              <span
                class="thread-title"
                :class="{ disabled: t.bookStatus === -1 }"
                @click="openBook(t)"
              >
                《{{ t.bookTitle || `书籍 #${t.bookId}` }}》
              </span>
              <el-tag :type="statusTagType(t.bookStatus)" size="small">
                {{ statusText(t.bookStatus) }}
              </el-tag>
              <el-tag v-if="t.unreadCount > 0" type="danger" size="small">
                未读 {{ t.unreadCount }}
              </el-tag>
            </div>
            <div class="thread-head-ops">
              <el-button
                v-if="t.unreadCount > 0"
                link
                type="primary"
                size="small"
                @click="markThreadRead(t)"
              >
                标为已读
              </el-button>
              <el-tag size="small" type="info">{{ t.isSeller ? '买家' : '卖家' }}：{{ t.peerNickname }}</el-tag>
            </div>
          </div>

          <div class="thread-msgs">
            <div v-for="m in t.messages" :key="m.id" class="bubble-row" :class="{ mine: m.senderId === user?.id }">
              <span class="who">{{ m.senderId === user?.id ? '我' : m.senderNickname }}</span>
              <span class="bubble">{{ m.content }}</span>
              <span class="time">{{ m.createdAt }}</span>
            </div>
          </div>

          <el-alert
            v-if="t.bookStatus === 0"
            type="info"
            :closable="false"
            show-icon
            title="该书籍已下架，历史会话保留只读，无法继续发送或回复"
          />
          <el-alert
            v-else-if="t.bookStatus === -1"
            type="warning"
            :closable="false"
            show-icon
            title="该书籍已被卖家删除，无法继续回复"
          />
          <div v-else class="reply-bar">
            <el-input
              v-model="replyDrafts[t.key]"
              size="small"
              maxlength="200"
              :placeholder="t.isSeller ? '快捷回复该同学（如：周六下午图书馆一楼面交）' : '继续追问卖家（如：明天下午方便看书吗）'"
              @keyup.enter="sendReply(t)"
            />
            <el-button
              type="primary"
              size="small"
              :loading="replyLoading[t.key]"
              @click="sendReply(t)"
            >
              {{ t.isSeller ? '快捷回复' : '继续追问' }}
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api'

const router = useRouter()
const tab = ref('books')
const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
const myBooks = ref([])
const conversations = ref([])
const bookPage = ref(1)
const pageSize = 8
const bookKeyword = ref('')
const bookStatusFilter = ref('all')
const msgKeyword = ref('')
const onlyUnreadThreads = ref(false)
const replyDrafts = ref({})
const replyLoading = ref({})

const myBookIds = computed(() => new Set(myBooks.value.map((b) => b.id)))

const filteredBooks = computed(() => {
  const kw = bookKeyword.value.trim().toLowerCase()
  return myBooks.value.filter((b) => {
    if (bookStatusFilter.value === 'on' && b.status !== 1) return false
    if (bookStatusFilter.value === 'off' && b.status !== 0) return false
    if (kw && !(b.title || '').toLowerCase().includes(kw)) return false
    return true
  })
})

const pagedBooks = computed(() => {
  const start = (bookPage.value - 1) * pageSize
  return filteredBooks.value.slice(start, start + pageSize)
})

const totalUnread = computed(() => {
  const uid = user.value?.id
  if (!uid) return 0
  return conversations.value.filter((m) => m.receiverId === uid && m.isRead === 0).length
})

const threads = computed(() => {
  const uid = user.value?.id
  if (!uid) return []
  const map = new Map()
  for (const m of conversations.value) {
    const peerId = m.senderId === uid ? m.receiverId : m.senderId
    const peerNickname =
      m.senderId === uid ? m.receiverNickname || `用户#${peerId}` : m.senderNickname || `用户#${peerId}`
    const key = `${m.bookId}-${peerId}`
    if (!map.has(key)) {
      map.set(key, {
        key,
        bookId: m.bookId,
        bookTitle: m.bookTitle,
        bookStatus: m.bookStatus ?? 1,
        peerId,
        peerNickname,
        isSeller: myBookIds.value.has(m.bookId),
        unreadCount: 0,
        messages: []
      })
    }
    const thread = map.get(key)
    if (m.bookStatus !== null && m.bookStatus !== undefined) {
      thread.bookStatus = m.bookStatus
    }
    if (m.receiverId === uid && m.isRead === 0) {
      thread.unreadCount += 1
    }
    thread.messages.push(m)
  }
  return Array.from(map.values()).reverse()
})

const filteredThreads = computed(() => {
  const kw = msgKeyword.value.trim().toLowerCase()
  return threads.value.filter((t) => {
    if (onlyUnreadThreads.value && t.unreadCount <= 0) return false
    if (!kw) return true
    if ((t.bookTitle || '').toLowerCase().includes(kw)) return true
    if ((t.peerNickname || '').toLowerCase().includes(kw)) return true
    return t.messages.some((m) => (m.content || '').toLowerCase().includes(kw))
  })
})

watch(
  () => filteredBooks.value.length,
  (len) => {
    const maxPage = Math.max(1, Math.ceil(len / pageSize))
    if (bookPage.value > maxPage) bookPage.value = maxPage
  }
)

watch([bookKeyword, bookStatusFilter], () => {
  bookPage.value = 1
})

function statusText(status) {
  if (status === 1) return '在售'
  if (status === 0) return '已下架'
  return '已删除'
}

function statusTagType(status) {
  if (status === 1) return 'success'
  if (status === 0) return 'info'
  return 'warning'
}

function openBook(thread) {
  if (thread.bookStatus === -1) {
    ElMessage.info('该书籍已被删除，无法查看详情')
    return
  }
  router.push(`/book/${thread.bookId}`)
}

async function load() {
  const [books, convs] = await Promise.all([
    request.get('/books/mine'),
    request.get('/messages/conversations')
  ])
  myBooks.value = books || []
  conversations.value = convs || []
}

async function onTabChange(name) {
  if (name === 'messages') {
    conversations.value = (await request.get('/messages/conversations')) || []
  }
}

async function markThreadRead(thread) {
  await request.put('/messages/conversations/read', null, {
    params: { bookId: thread.bookId, peerId: thread.peerId }
  })
  window.dispatchEvent(new Event('unread-updated'))
  conversations.value = (await request.get('/messages/conversations')) || []
}

async function markAllRead() {
  await request.put('/messages/read-all')
  window.dispatchEvent(new Event('unread-updated'))
  conversations.value = (await request.get('/messages/conversations')) || []
  ElMessage.success('已全部标为已读')
}

async function sendReply(thread) {
  const text = (replyDrafts.value[thread.key] || '').trim()
  if (!text) return
  replyLoading.value[thread.key] = true
  try {
    if (thread.isSeller) {
      await request.post('/messages/reply', {
        bookId: thread.bookId,
        receiverId: thread.peerId,
        content: text
      })
    } else {
      await request.post('/messages', {
        bookId: thread.bookId,
        content: text
      })
    }
    if (thread.unreadCount > 0) {
      await request.put('/messages/conversations/read', null, {
        params: { bookId: thread.bookId, peerId: thread.peerId }
      })
      window.dispatchEvent(new Event('unread-updated'))
    }
    replyDrafts.value[thread.key] = ''
    ElMessage.success(thread.isSeller ? '回复已发送' : '追问已发送')
    conversations.value = (await request.get('/messages/conversations')) || []
  } finally {
    replyLoading.value[thread.key] = false
  }
}

async function toggle(row) {
  if (row.status === 1) {
    const { value } = await ElMessageBox.prompt('可填写下架原因（选填，将展示在书籍详情页）', '下架书籍', {
      confirmButtonText: '确认下架',
      cancelButtonText: '取消',
      inputPlaceholder: '例如：已线下交易出清'
    })
    await request.put(`/books/${row.id}/status`, null, { params: { status: 0, reason: value || '' } })
    ElMessage.success('已下架')
  } else {
    await request.put(`/books/${row.id}/status`, null, { params: { status: 1 } })
    ElMessage.success('已重新上架')
  }
  await load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除《${row.title}》吗？删除后历史留言仍会保留。`, '提示', { type: 'warning' })
  await request.delete(`/books/${row.id}`)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.profile {
  margin: 20px 0 40px;
}
h2 {
  margin: 0;
}
.sub {
  color: var(--sg-text-secondary, #909399);
  font-size: 13px;
  margin: 6px 0 0;
}
.tabs {
  margin-top: 16px;
}
.tab-badge {
  margin-left: 6px;
}
.tool-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}
.msg-tools {
  justify-content: flex-start;
}
.pager {
  margin-top: 14px;
  justify-content: center;
}
.thread-card {
  margin-bottom: 12px;
}
.thread-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}
.thread-title-wrap,
.thread-head-ops {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}
.thread-title {
  font-weight: 600;
  color: #c0392b;
  cursor: pointer;
}
.thread-title.disabled {
  color: var(--sg-text-secondary, #909399);
  cursor: not-allowed;
}
.thread-msgs {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 10px;
}
.bubble-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: baseline;
  padding: 6px 10px;
  border-radius: 6px;
  background: var(--sg-surface-muted, #f5f7fa);
}
.bubble-row.mine {
  border-left: 3px solid #1d6f52;
}
.who {
  font-weight: 600;
  min-width: 56px;
  font-size: 13px;
  color: var(--sg-text-primary, #303133);
}
.bubble {
  flex: 1;
  color: var(--sg-text-primary, #303133);
  font-size: 13px;
  word-break: break-word;
}
.time {
  color: var(--sg-text-secondary, #909399);
  font-size: 12px;
}
.reply-bar {
  display: flex;
  gap: 8px;
}
</style>
