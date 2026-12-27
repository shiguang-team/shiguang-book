<template>
  <div>
    <el-card v-if="statsOverview" shadow="never" class="stats-strip">
      <div class="stats-inner">
        <div class="stats-numbers">
          <span>在售教材 <strong>{{ statsOverview.onSaleBookCount || 0 }}</strong> 本</span>
          <span class="sep">·</span>
          <span>求购中 <strong>{{ statsOverview.openWantCount || 0 }}</strong> 条</span>
          <span class="sep">·</span>
          <span>累计互动 <strong>{{ statsOverview.totalMessageCount || 0 }}</strong> 次</span>
        </div>
        <div v-if="statsOverview.deptStats?.length" class="stats-depts">
          <span class="dept-label">活跃院系：</span>
          <el-tag
            v-for="d in statsOverview.deptStats.slice(0, 4)"
            :key="d.dept"
            size="small"
            :type="query.dept === d.dept ? 'danger' : 'info'"
            class="dept-pill"
            @click="filterByDept(d.dept)"
          >
            {{ d.dept }} ({{ d.activityScore }})
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="filter">
      <div class="filter-row">
        <el-input
          v-model="query.keyword"
          placeholder="搜索书名、作者、ISBN 或描述"
          clearable
          class="kw-input"
          @keyup.enter="reload"
        />
        <el-select v-model="query.category" placeholder="全部分类" clearable style="width: 115px" @change="reload">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select v-model="query.dept" placeholder="全部院系" clearable filterable allow-create default-first-option style="width: 145px" @change="reload">
          <el-option v-for="d in depts" :key="d" :label="d" :value="d" />
        </el-select>
        <el-input-number v-model="query.minPrice" :min="0" :controls="false" placeholder="最低价" style="width: 84px" />
        <span class="dash">-</span>
        <el-input-number v-model="query.maxPrice" :min="0" :controls="false" placeholder="最高价" style="width: 84px" />
        <el-select v-model="query.sort" style="width: 132px" @change="reload">
          <el-option label="最新发布" value="newest" />
          <el-option label="价格从低到高" value="priceAsc" />
          <el-option label="价格从高到低" value="priceDesc" />
          <el-option label="成色从高到低" value="conditionDesc" />
        </el-select>
        <el-button type="primary" @click="reload">搜索</el-button>
        <el-button text @click="reset">重置</el-button>
      </div>
    </el-card>

    <div v-if="loading" class="grid">
      <el-card v-for="n in 8" :key="n" shadow="never" class="item">
        <el-skeleton animated>
          <template #template>
            <el-skeleton-item variant="image" style="width: 100%; height: 120px; border-radius: 6px" />
            <el-skeleton-item variant="h3" style="width: 75%; margin-top: 12px" />
            <el-skeleton-item variant="text" style="width: 50%; margin-top: 8px" />
          </template>
        </el-skeleton>
      </el-card>
    </div>

    <el-empty v-else-if="list.length === 0" description="还没有符合条件的书，换个关键词试试" />

    <div v-else class="grid">
      <BookCard
        v-for="b in list"
        :key="b.id"
        :title="b.title"
        :cover-url="b.cover || ''"
        :category="b.category"
        :condition-level="b.conditionLevel"
        :price="b.price"
        :seller-nickname="b.sellerNickname || ''"
        @select="go(b.id)"
      />
    </div>

    <el-pagination
      v-if="total > 0"
      background
      :small="isMobile"
      :layout="isMobile ? 'prev, pager, next' : 'prev, pager, next, total'"
      :total="total"
      :page-size="query.size"
      :current-page="query.page"
      @current-change="onPage"
      class="pager"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api'
import BookCard from '../components/BookCard.vue'

const router = useRouter()
const categories = ['教材', '考研', '课外', '其他']
const depts = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const statsOverview = ref(null)
const isMobile = ref(window.innerWidth <= 640)
const query = ref({
  page: 1,
  size: 12,
  keyword: '',
  category: '',
  dept: '',
  minPrice: null,
  maxPrice: null,
  sort: 'newest'
})

async function loadDepts() {
  try {
    depts.value = (await request.get('/books/depts')) || []
  } catch {
    depts.value = []
  }
}

async function loadStats() {
  try {
    statsOverview.value = await request.get('/stats/overview')
  } catch {
    statsOverview.value = null
  }
}

function filterByDept(dept) {
  query.value.dept = query.value.dept === dept ? '' : dept
  reload()
}

function handleResize() {
  isMobile.value = window.innerWidth <= 640
}

async function load() {
  if (
    query.value.minPrice !== null &&
    query.value.maxPrice !== null &&
    query.value.minPrice > query.value.maxPrice
  ) {
    ElMessage.warning('最低价不能高于最高价')
    return
  }
  loading.value = true
  try {
    const params = { ...query.value }
    Object.keys(params).forEach((k) => {
      if (params[k] === '' || params[k] === null || params[k] === undefined) delete params[k]
    })
    const data = await request.get('/books', { params })
    list.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function reload() {
  query.value.page = 1
  load()
}

function onPage(p) {
  query.value.page = p
  load()
  window.scrollTo(0, 0)
}

function reset() {
  query.value = {
    page: 1,
    size: 12,
    keyword: '',
    category: '',
    dept: '',
    minPrice: null,
    maxPrice: null,
    sort: 'newest'
  }
  loadDepts()
  loadStats()
  load()
}

function go(id) {
  router.push(`/book/${id}`)
}

onMounted(() => {
  loadDepts()
  loadStats()
  load()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.stats-strip {
  margin: 14px 0 0;
}
.stats-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  font-size: 13px;
  color: var(--sg-text-secondary, #606266);
}
.stats-numbers strong {
  color: var(--sg-accent, #c0392b);
}
.sep {
  margin: 0 6px;
  color: var(--sg-text-muted, #909399);
}
.stats-depts {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}
.dept-label {
  font-size: 12px;
  color: var(--sg-text-muted, #909399);
}
.dept-pill {
  cursor: pointer;
}
.filter {
  margin: 14px 0 16px;
}
.filter-row {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}
.kw-input {
  width: 220px;
}
.dash {
  color: var(--sg-text-muted, #909399);
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 14px;
}
.pager {
  margin: 24px 0;
  justify-content: center;
}
@media (max-width: 640px) {
  .kw-input {
    width: 100%;
  }
  .grid {
    grid-template-columns: repeat(2, minmax(145px, 1fr));
    gap: 10px;
  }
}
</style>
