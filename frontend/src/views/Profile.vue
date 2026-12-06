<template>
  <div class="profile">
    <el-card shadow="never">
      <h2>{{ user?.nickname || '个人中心' }}</h2>
      <p class="sub">{{ user?.phone }} · {{ user?.dept }}</p>
    </el-card>

    <el-tabs v-model="tab" class="tabs" @tab-change="onTabChange">
      <el-tab-pane label="我发布的书籍" name="books">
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
          v-if="myBooks.length > pageSize"
          background
          small
          layout="prev, pager, next"
          :total="myBooks.length"
          :page-size="pageSize"
          v-model:current-page="bookPage"
          class="pager"
        />
      </el-tab-pane>

      <el-tab-pane label="消息会话与回复" name="messages">
        <el-empty v-if="threads.length === 0" description="还没有收到或发起任何留言会话" :image-size="60" />
        <el-card v-for="t in threads" :key="t.key" shadow="never" class="thread-card">
          <div class="thread-head">
            <div class="thread-title" @click="$router.push(`/book/${t.bookId}`)">
              《{{ t.bookTitle || `书籍 #${t.bookId}` }}》
            </div>
            <el-tag size="small" type="info">对方：{{ t.peerNickname }}</el-tag>
          </div>
          <div class="thread-msgs">
            <div v-for="m in t.messages" :key="m.id" class="bubble-row" :class="{ mine: m.senderId === user?.id }">
              <span class="who">{{ m.senderId === user?.id ? '我' : m.senderNickname }}</span>
              <span class="bubble">{{ m.content }}</span>
              <span class="time">{{ m.createdAt }}</span>
            </div>
          </div>
          <div v-if="t.canReply" class="reply-bar">
            <el-input
              v-model="replyDrafts[t.key]"
              size="small"
              maxlength="200"
              placeholder="快捷回复该同学（如：周六下午图书馆一楼面交）"
              @keyup.enter="sendReply(t)"
            />
            <el-button type="primary" size="small" :loading="replyLoading[t.key]" @click="sendReply(t)">
              快捷回复
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api'

const tab = ref('books')
const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
const myBooks = ref([])
const conversations = ref([])
const bookPage = ref(1)
const pageSize = 8
const replyDrafts = ref({})
const replyLoading = ref({})

const myBookIds = computed(() => new Set(myBooks.value.map((b) => b.id)))

const pagedBooks = computed(() => {
  const start = (bookPage.value - 1) * pageSize
  return myBooks.value.slice(start, start + pageSize)
})

const threads = computed(() => {
  const uid = user.value?.id
  if (!uid) return []
  const map = new Map()
  for (const m of conversations.value) {
    const peerId = m.senderId === uid ? m.receiverId : m.senderId
    const peerNickname = m.senderId === uid ? m.receiverNickname || `用户#${peerId}` : m.senderNickname || `用户#${peerId}`
    const key = `${m.bookId}-${peerId}`
    if (!map.has(key)) {
      map.set(key, {
        key,
        bookId: m.bookId,
        bookTitle: m.bookTitle,
        peerId,
        peerNickname,
        canReply: myBookIds.value.has(m.bookId),
        messages: []
      })
    }
    map.get(key).messages.push(m)
  }
  return Array.from(map.values()).reverse()
})

watch(
  () => myBooks.value.length,
  (len) => {
    const maxPage = Math.max(1, Math.ceil(len / pageSize))
    if (bookPage.value > maxPage) {
      bookPage.value = maxPage
    }
  }
)

async function load() {
  myBooks.value = await request.get('/books/mine')
  conversations.value = await request.get('/messages/conversations')
}

async function onTabChange(name) {
  if (name === 'messages') {
    await request.put('/messages/read-all')
    window.dispatchEvent(new Event('unread-updated'))
    conversations.value = await request.get('/messages/conversations')
  }
}

async function sendReply(thread) {
  const text = (replyDrafts.value[thread.key] || '').trim()
  if (!text) return
  replyLoading.value[thread.key] = true
  try {
    await request.post('/messages/reply', {
      bookId: thread.bookId,
      receiverId: thread.peerId,
      content: text
    })
    replyDrafts.value[thread.key] = ''
    ElMessage.success('回复已发送')
    conversations.value = await request.get('/messages/conversations')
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
  margin-bottom: 10px;
}
.thread-title {
  font-weight: 600;
  color: #c0392b;
  cursor: pointer;
}
.thread-msgs {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 10px;
}
.bubble-row {
  display: flex;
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
}
.bubble {
  flex: 1;
  color: var(--sg-text-primary, #303133);
  font-size: 13px;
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