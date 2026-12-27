<template>
  <el-card v-if="loading" shadow="never" class="detail">
    <el-skeleton :rows="6" animated />
  </el-card>

  <el-card v-else-if="loadError" shadow="never" class="detail">
    <el-empty description="书籍不存在、已删除或加载失败">
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </el-empty>
  </el-card>

  <template v-else-if="book">
    <el-card shadow="never" class="detail">
      <div class="head">
        <div class="cover-wrap">
          <el-carousel v-if="gallery.length > 1" height="220px" indicator-position="outside">
            <el-carousel-item v-for="(img, idx) in gallery" :key="img + idx">
              <el-image
                :src="img"
                :preview-src-list="gallery"
                :initial-index="idx"
                preview-teleported
                fit="cover"
                class="carousel-img"
              />
            </el-carousel-item>
          </el-carousel>
          <div v-else class="cover">
            <el-image
              v-if="gallery.length === 1"
              :src="gallery[0]"
              :preview-src-list="gallery"
              preview-teleported
              fit="cover"
              class="carousel-img"
            />
            <span v-else>{{ book.title.slice(0, 2) }}</span>
          </div>
        </div>

        <div class="info">
          <div class="title-row">
            <h2>
              {{ book.title }}
              <el-tag v-if="book.status === 0" type="info" size="small">已下架</el-tag>
            </h2>
            <div class="fav-box">
              <el-tag v-if="book.favoriteCount > 0" size="small" type="warning" effect="plain">
                {{ book.favoriteCount }} 人收藏
              </el-tag>
              <el-button
                :type="isFav ? 'warning' : 'default'"
                :plain="!isFav"
                size="small"
                :loading="favLoading"
                @click="toggleFavorite"
              >
                {{ isFav ? '已收藏' : '加入收藏' }}
              </el-button>
            </div>
          </div>
          <div class="price">¥{{ book.price }}</div>
          <el-descriptions :column="isMobile ? 1 : 2" border size="small">
            <el-descriptions-item label="分类">{{ book.category }}</el-descriptions-item>
            <el-descriptions-item label="成色">{{ book.conditionLevel }} 成新</el-descriptions-item>
            <el-descriptions-item label="卖家">{{ book.sellerNickname }}</el-descriptions-item>
            <el-descriptions-item label="院系">{{ book.sellerDept }}</el-descriptions-item>
            <el-descriptions-item v-if="book.author" label="作者">{{ book.author }}</el-descriptions-item>
            <el-descriptions-item v-if="book.isbn" label="ISBN">
              <span>{{ book.isbn }}</span>
              <el-button link type="primary" size="small" style="margin-left: 6px" @click="copyIsbn">
                复制
              </el-button>
            </el-descriptions-item>
          </el-descriptions>
          <p class="desc">{{ book.description || '卖家没有写描述' }}</p>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="msgs">
      <h3>留言（{{ messages.length }}）</h3>

      <el-alert
        v-if="book.status === 0"
        type="info"
        :closable="false"
        :title="book.offShelfReason ? `该书籍已下架（原因：${book.offShelfReason}），无法新增留言` : '该书籍已下架，无法新增留言'"
        show-icon
      />

      <div v-for="m in messages" :key="m.id" class="msg">
        <span class="who">{{ m.senderNickname }}</span>
        <span class="text">{{ m.content }}</span>
        <span class="time">{{ m.createdAt }}</span>
      </div>
      <el-empty v-if="messages.length === 0" description="还没有人留言" :image-size="60" />

      <template v-if="book.status === 1">
        <el-alert
          v-if="isOwner"
          type="info"
          :closable="false"
          show-icon
          style="margin-top: 12px"
          title="这是你发布的书籍，前往「个人中心 → 消息会话与回复」即可快捷回复买家"
        />
        <div v-else class="form">
          <el-input
            v-model="content"
            maxlength="200"
            show-word-limit
            placeholder="问问成色、能不能自提……"
            @keyup.enter="send"
          />
          <el-button
            type="primary"
            :loading="sending"
            :disabled="!content.trim() || sending"
            @click="send"
          >
            发送
          </el-button>
        </div>
      </template>
    </el-card>
  </template>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api'
import { addFavorite, removeFavorite, checkFavorite } from '../api/favorite'

const route = useRoute()
const router = useRouter()
const book = ref(null)
const messages = ref([])
const content = ref('')
const isFav = ref(false)
const favLoading = ref(false)
const loading = ref(false)
const loadError = ref(false)
const sending = ref(false)
const isMobile = ref(window.innerWidth <= 640)

const currentUserId = computed(() => {
  try {
    const raw = localStorage.getItem('user')
    return raw ? JSON.parse(raw).id : null
  } catch {
    return null
  }
})

const isOwner = computed(
  () => !!(currentUserId.value && book.value && currentUserId.value === book.value.sellerId)
)

const gallery = computed(() => {
  if (!book.value) return []
  if (book.value.images) {
    const arr = book.value.images.split(',').map((s) => s.trim()).filter(Boolean)
    if (arr.length > 0) return arr
  }
  return book.value.cover ? [book.value.cover] : []
})

function handleResize() {
  isMobile.value = window.innerWidth <= 640
}

async function copyIsbn() {
  if (!book.value?.isbn) return
  try {
    await navigator.clipboard.writeText(book.value.isbn)
    ElMessage.success('ISBN 已复制到剪贴板')
  } catch {
    ElMessage.info(`ISBN：${book.value.isbn}`)
  }
}

async function load() {
  const id = route.params.id
  if (!id) return
  loading.value = true
  loadError.value = false
  try {
    const [b, msgs] = await Promise.all([
      request.get(`/books/${id}`),
      request.get('/messages', { params: { bookId: id } })
    ])
    book.value = b
    messages.value = msgs || []
    if (localStorage.getItem('token')) {
      isFav.value = !!(await checkFavorite(id))
    } else {
      isFav.value = false
    }
  } catch {
    book.value = null
    loadError.value = true
  } finally {
    loading.value = false
  }
}

async function toggleFavorite() {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再收藏')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  favLoading.value = true
  try {
    const id = route.params.id
    if (isFav.value) {
      await removeFavorite(id)
      isFav.value = false
      if (book.value && book.value.favoriteCount > 0) book.value.favoriteCount -= 1
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(id)
      isFav.value = true
      if (book.value) book.value.favoriteCount = (book.value.favoriteCount || 0) + 1
      ElMessage.success('已加入收藏')
    }
  } finally {
    favLoading.value = false
  }
}

async function send() {
  if (!content.value.trim() || sending.value) return
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  sending.value = true
  try {
    await request.post('/messages', { bookId: Number(route.params.id), content: content.value.trim() })
    content.value = ''
    messages.value = (await request.get('/messages', { params: { bookId: route.params.id } })) || []
    ElMessage.success('留言已发送')
  } finally {
    sending.value = false
  }
}

watch(() => route.params.id, load)

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.detail {
  margin: 20px 0 14px;
}
.head {
  display: flex;
  gap: 20px;
}
.cover-wrap {
  width: 190px;
  flex: none;
}
.cover {
  width: 190px;
  height: 220px;
  border-radius: 8px;
  background: var(--sg-surface-muted, #f2f3f5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 34px;
  color: var(--sg-accent, #c0392b);
  overflow: hidden;
}
.carousel-img {
  width: 100%;
  height: 100%;
  display: block;
  border-radius: 8px;
  cursor: zoom-in;
}
.info {
  flex: 1;
  min-width: 0;
}
.title-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 8px;
}
.fav-box {
  display: flex;
  align-items: center;
  gap: 8px;
}
.info h2 {
  margin: 0;
  color: var(--sg-text-primary, #303133);
}
.price {
  color: var(--sg-accent, #c0392b);
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 10px;
}
.desc {
  margin-top: 12px;
  color: var(--sg-text-secondary, #606266);
  line-height: 1.7;
  word-break: break-word;
}
.msgs {
  margin-bottom: 30px;
}
.msg {
  padding: 8px 0;
  border-bottom: 1px dashed var(--sg-border, #ebeef5);
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: baseline;
}
.who {
  color: var(--sg-text-primary, #303133);
  font-weight: 600;
  min-width: 70px;
}
.text {
  flex: 1;
  color: var(--sg-text-secondary, #606266);
  word-break: break-word;
}
.time {
  color: var(--sg-text-muted, #909399);
  font-size: 12px;
}
.form {
  display: flex;
  gap: 10px;
  margin-top: 14px;
}
@media (max-width: 640px) {
  .head {
    flex-direction: column;
  }
  .cover-wrap,
  .cover {
    width: 100%;
    height: 200px;
  }
}
</style>
