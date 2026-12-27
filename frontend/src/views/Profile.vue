<template>
  <div class="profile">
    <el-card shadow="never">
      <div class="user-head">
        <div>
          <h2>{{ user?.nickname || '个人中心' }}</h2>
          <p class="sub">{{ user?.phone }} · {{ user?.dept || '未填写' }}</p>
        </div>
        <el-button size="small" plain @click="openEditProfile">编辑资料</el-button>
      </div>
    </el-card>

    <el-tabs v-model="tab" class="tabs" @tab-change="onTabChange">
      <el-tab-pane label="我发布的书籍" name="books">
        <div class="tool-bar">
          <el-input
            v-model="bookKeyword"
            placeholder="搜索书名关键词"
            clearable
            size="small"
            class="book-kw-input"
          />
          <el-radio-group v-model="bookStatusFilter" size="small">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="on">在售</el-radio-button>
            <el-radio-button value="off">已下架</el-radio-button>
          </el-radio-group>
        </div>

        <el-empty v-if="pagedBooks.length === 0" description="暂无符合条件的发布书籍" :image-size="60" />

        <div v-else-if="isMobile" class="mobile-book-list">
          <el-card v-for="row in pagedBooks" :key="row.id" shadow="never" class="mobile-book-card">
            <div class="mb-top">
              <span class="mb-title" @click="$router.push(`/book/${row.id}`)">{{ row.title }}</span>
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '在售' : '已下架' }}
              </el-tag>
            </div>
            <div class="mb-meta">
              <span class="mb-price">¥{{ row.price }}</span>
              <span>{{ row.category }} · {{ row.conditionLevel }}成新</span>
              <span v-if="row.favoriteCount > 0">{{ row.favoriteCount }}人收藏</span>
            </div>
            <div v-if="row.status === 0 && row.offShelfReason" class="mb-reason">
              下架原因：{{ row.offShelfReason }}
            </div>
            <div class="mb-ops">
              <el-button size="small" plain type="primary" @click="$router.push(`/publish?id=${row.id}`)">编辑</el-button>
              <el-button size="small" plain @click="toggle(row)">
                {{ row.status === 1 ? '下架' : '重新上架' }}
              </el-button>
              <el-button size="small" plain type="danger" @click="remove(row)">删除</el-button>
            </div>
          </el-card>
        </div>

        <el-table v-else :data="pagedBooks" size="small">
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
          :small="isMobile"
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
            class="msg-kw-input"
          />
          <el-switch v-model="onlyUnreadThreads" active-text="只看未读" size="small" />
          <el-button size="small" plain :disabled="totalUnread === 0" @click="markAllRead">
            全部标为已读
          </el-button>
        </div>

        <el-empty v-if="filteredThreads.length === 0" description="暂无符合条件的留言会话" :image-size="60" />
        <el-card v-for="t in filteredThreads" :key="t.key" shadow="never" class="thread-card">
          <div class="thread-head">
            <div class="thread-title-wrap">
              <span class="thread-title" :class="{ disabled: t.bookStatus === -1 }" @click="openBook(t)">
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
              <el-button v-if="t.unreadCount > 0" link type="primary" size="small" @click="markThreadRead(t)">
                标为已读
              </el-button>
              <el-button link type="danger" size="small" @click="clearConversation(t)">
                清理会话
              </el-button>
              <el-tag size="small" type="info">{{ t.isSeller ? '买家' : '卖家' }}：{{ t.peerNickname }}</el-tag>
            </div>
          </div>

          <div class="thread-msgs">
            <div v-for="m in t.messages" :key="m.id" class="bubble-row" :class="{ mine: m.senderId === user?.id }">
              <div class="bubble-meta">
                <span class="who">{{ m.senderId === user?.id ? '我' : m.senderNickname }}</span>
                <span class="time">{{ m.createdAt }}</span>
                <el-button
                  v-if="m.senderId === user?.id"
                  link
                  type="danger"
                  size="small"
                  @click="deleteSingleMessage(m)"
                >
                  删除
                </el-button>
              </div>
              <div v-if="parseIntentCard(m.content)" class="intent-card">
                <div class="intent-head">
                  <el-tag size="small" type="warning">面交意向确认卡</el-tag>
                  <div v-if="t.bookStatus === 1" class="intent-ops">
                    <el-button
                      v-if="m.senderId !== user?.id"
                      size="small"
                      type="success"
                      plain
                      @click="confirmIntent(t)"
                    >
                      确认面交意向
                    </el-button>
                    <el-button
                      v-if="t.isSeller"
                      size="small"
                      type="primary"
                      plain
                      @click="quickOffShelfFromThread(t)"
                    >
                      已成交并下架
                    </el-button>
                  </div>
                </div>
                <div class="intent-line"><strong>地点：</strong>{{ parseIntentCard(m.content).place }}</div>
                <div class="intent-line"><strong>时间：</strong>{{ parseIntentCard(m.content).time }}</div>
                <div v-if="parseIntentCard(m.content).note" class="intent-line">
                  <strong>备注：</strong>{{ parseIntentCard(m.content).note }}
                </div>
              </div>
              <div v-else class="bubble">{{ m.content }}</div>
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
            <el-button size="small" type="warning" plain @click="openIntentDialog(t)">面交意向卡</el-button>
            <el-button type="primary" size="small" :loading="replyLoading[t.key]" @click="sendReply(t)">
              {{ t.isSeller ? '快捷回复' : '继续追问' }}
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="profileDialogVisible" title="编辑个人资料" width="min(92vw, 420px)">
      <el-form :model="profileForm" label-width="64px">
        <el-form-item label="昵称">
          <el-input v-model="profileForm.nickname" maxlength="20" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="院系">
          <el-input v-model="profileForm.dept" maxlength="30" placeholder="选填，如：计算机学院" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="profileDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="profileSubmitting" @click="submitProfile">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="intentVisible" title="发送校内面交意向卡" width="min(92vw, 440px)">
      <el-form :model="intentForm" label-width="64px">
        <el-form-item label="地点">
          <el-input v-model="intentForm.place" maxlength="40" placeholder="如：图书馆一楼大厅" />
          <div class="quick-chips">
            <el-tag
              v-for="p in quickPlaces"
              :key="p"
              size="small"
              class="chip"
              @click="intentForm.place = p"
            >
              {{ p }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="时间">
          <el-input v-model="intentForm.time" maxlength="40" placeholder="如：明天 12:30" />
          <div class="quick-chips">
            <el-tag
              v-for="tm in quickTimes"
              :key="tm"
              size="small"
              class="chip"
              @click="intentForm.time = tm"
            >
              {{ tm }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="intentForm.note" maxlength="60" placeholder="现场验书确认成色" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="intentVisible = false">取消</el-button>
        <el-button type="primary" :loading="intentSubmitting" @click="submitIntentCard">发送意向卡</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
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
const isMobile = ref(window.innerWidth <= 640)

const profileDialogVisible = ref(false)
const profileSubmitting = ref(false)
const profileForm = ref({ nickname: '', dept: '' })

const intentVisible = ref(false)
const intentSubmitting = ref(false)
const intentTarget = ref(null)
const intentForm = ref({ place: '图书馆一楼大厅', time: '明天 12:30', note: '现场验书确认成色' })
const quickPlaces = ['图书馆一楼大厅', '教学楼A座大厅', '学生服务中心门口', '东区食堂门口']
const quickTimes = ['今天 18:30', '明天 12:30', '本周末 14:00']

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

function handleResize() {
  isMobile.value = window.innerWidth <= 640
}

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

function parseIntentCard(content) {
  if (!content || !content.startsWith('【面交意向卡】')) return null
  const body = content.replace('【面交意向卡】', '').trim()
  const parts = body.split('｜')
  const res = { place: '', time: '', note: '' }
  for (const p of parts) {
    if (p.startsWith('地点：')) res.place = p.slice(3).trim()
    else if (p.startsWith('时间：')) res.time = p.slice(3).trim()
    else if (p.startsWith('备注：')) res.note = p.slice(3).trim()
  }
  return res.place || res.time ? res : null
}

function openBook(thread) {
  if (thread.bookStatus === -1) {
    ElMessage.info('该书籍已被删除，无法查看详情')
    return
  }
  router.push(`/book/${thread.bookId}`)
}

function openEditProfile() {
  profileForm.value = {
    nickname: user.value?.nickname || '',
    dept: user.value?.dept === '未填写' ? '' : user.value?.dept || ''
  }
  profileDialogVisible.value = true
}

async function submitProfile() {
  if (!profileForm.value.nickname.trim()) {
    ElMessage.warning('昵称不能为空')
    return
  }
  profileSubmitting.value = true
  try {
    const updated = await request.put('/user/me', profileForm.value)
    user.value = updated
    localStorage.setItem('user', JSON.stringify(updated))
    window.dispatchEvent(new Event('auth-changed'))
    profileDialogVisible.value = false
    ElMessage.success('个人资料已更新')
  } finally {
    profileSubmitting.value = false
  }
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

async function dispatchThreadMessage(thread, contentText) {
  if (thread.isSeller) {
    await request.post('/messages/reply', {
      bookId: thread.bookId,
      receiverId: thread.peerId,
      content: contentText
    })
  } else {
    await request.post('/messages', {
      bookId: thread.bookId,
      content: contentText
    })
  }
  if (thread.unreadCount > 0) {
    await request.put('/messages/conversations/read', null, {
      params: { bookId: thread.bookId, peerId: thread.peerId }
    })
    window.dispatchEvent(new Event('unread-updated'))
  }
  conversations.value = (await request.get('/messages/conversations')) || []
}

async function sendReply(thread) {
  const text = (replyDrafts.value[thread.key] || '').trim()
  if (!text) return
  replyLoading.value[thread.key] = true
  try {
    await dispatchThreadMessage(thread, text)
    replyDrafts.value[thread.key] = ''
    ElMessage.success(thread.isSeller ? '回复已发送' : '追问已发送')
  } finally {
    replyLoading.value[thread.key] = false
  }
}

function openIntentDialog(thread) {
  intentTarget.value = thread
  intentVisible.value = true
}

async function submitIntentCard() {
  const place = intentForm.value.place.trim()
  const time = intentForm.value.time.trim()
  const note = intentForm.value.note.trim()
  if (!place || !time) {
    ElMessage.warning('请填写面交地点与时间')
    return
  }
  const text = `【面交意向卡】地点：${place}｜时间：${time}${note ? `｜备注：${note}` : ''}`
  if (text.length > 200) {
    ElMessage.warning('意向卡总字数请控制在 200 字以内')
    return
  }
  intentSubmitting.value = true
  try {
    await dispatchThreadMessage(intentTarget.value, text)
    intentVisible.value = false
    ElMessage.success('面交意向卡已发送')
  } finally {
    intentSubmitting.value = false
  }
}

async function confirmIntent(thread) {
  await dispatchThreadMessage(thread, '已收到面交意向，按约定时间地点见！')
  ElMessage.success('已确认面交意向')
}

async function quickOffShelfFromThread(thread) {
  await ElMessageBox.confirm(`确认已达成面交并将《${thread.bookTitle}》下架吗？`, '成交下架确认', { type: 'info' })
  await request.put(`/books/${thread.bookId}/status`, null, {
    params: { status: 0, reason: '已达成校内面交意向' }
  })
  ElMessage.success('书籍已下架，保留历史会话')
  await load()
}

async function deleteSingleMessage(m) {
  await ElMessageBox.confirm('确定撤回删除这条留言吗？', '提示', { type: 'warning' })
  await request.delete(`/messages/${m.id}`)
  ElMessage.success('留言已删除')
  conversations.value = (await request.get('/messages/conversations')) || []
}

async function clearConversation(thread) {
  await ElMessageBox.confirm(
    `确定清理《${thread.bookTitle || `#${thread.bookId}`}》与 ${thread.peerNickname} 的全部会话消息吗？`,
    '清理会话',
    { type: 'warning' }
  )
  await request.delete('/messages/conversations', {
    params: { bookId: thread.bookId, peerId: thread.peerId }
  })
  window.dispatchEvent(new Event('unread-updated'))
  ElMessage.success('会话已清理')
  conversations.value = (await request.get('/messages/conversations')) || []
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

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.profile {
  margin: 20px 0 40px;
}
.user-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}
h2 {
  margin: 0;
}
.sub {
  color: var(--sg-text-muted, #909399);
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
.book-kw-input {
  max-width: 220px;
}
.msg-kw-input {
  max-width: 240px;
}
.msg-tools {
  justify-content: flex-start;
}
.mobile-book-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.mobile-book-card {
  border-radius: 8px;
}
.mb-top {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
}
.mb-title {
  font-weight: 600;
  color: var(--sg-text-primary, #303133);
  cursor: pointer;
  word-break: break-word;
}
.mb-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  margin: 8px 0;
  font-size: 12px;
  color: var(--sg-text-secondary, #606266);
}
.mb-price {
  color: var(--sg-accent, #c0392b);
  font-size: 16px;
  font-weight: 700;
}
.mb-reason {
  font-size: 12px;
  color: var(--sg-text-muted, #909399);
  margin-bottom: 8px;
}
.mb-ops {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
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
  color: var(--sg-accent, #c0392b);
  cursor: pointer;
}
.thread-title.disabled {
  color: var(--sg-text-muted, #909399);
  cursor: not-allowed;
}
.thread-msgs {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 10px;
}
.bubble-row {
  padding: 8px 10px;
  border-radius: 6px;
  background: var(--sg-surface-muted, #f5f7fa);
}
.bubble-row.mine {
  border-left: 3px solid var(--sg-success-accent, #1d6f52);
}
.bubble-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 4px;
}
.who {
  font-weight: 600;
  font-size: 13px;
  color: var(--sg-text-primary, #303133);
}
.bubble {
  color: var(--sg-text-primary, #303133);
  font-size: 13px;
  line-height: 1.5;
  word-break: break-word;
}
.time {
  color: var(--sg-text-muted, #909399);
  font-size: 12px;
}
.intent-card {
  padding: 8px 10px;
  border-radius: 6px;
  background: var(--sg-intent-bg, #fdf6ec);
  border: 1px solid var(--sg-intent-border, #f3d19e);
}
.intent-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 6px;
}
.intent-ops {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.intent-line {
  font-size: 13px;
  color: var(--sg-text-primary, #303133);
  line-height: 1.5;
}
.reply-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.reply-bar :deep(.el-input) {
  flex: 1;
  min-width: 180px;
}
.quick-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}
.chip {
  cursor: pointer;
}
@media (max-width: 640px) {
  .book-kw-input,
  .msg-kw-input {
    max-width: 100%;
    width: 100%;
  }
}
</style>
