<template>
  <div class="wants-page">
    <div class="top-bar">
      <div>
        <h2>校园求购专区</h2>
        <p class="sub">没搜到想要的教材？发条求购信息，让手里有闲置的同学主动联系你</p>
      </div>
      <el-button type="primary" @click="openPublish">发布求购</el-button>
    </div>

    <el-card v-if="myAlerts && myAlerts.totalMatchedWants > 0" shadow="never" class="alert-card">
      <div class="alert-head">
        <span>
          智能匹配提醒：你有 <strong>{{ myAlerts.totalMatchedWants }}</strong> 条求购已找到
          <strong>{{ myAlerts.totalMatchedBooks }}</strong> 本预算内在售教材
        </span>
      </div>
      <div class="alert-items">
        <el-tag
          v-for="a in myAlerts.items"
          :key="a.wantId"
          type="success"
          class="alert-tag"
          @click="openAlertMatches(a)"
        >
          《{{ a.wantTitle }}》命中 {{ a.matchedCount }} 本 →
        </el-tag>
      </div>
    </el-card>

    <el-card shadow="never" class="filter">
      <div class="filter-row">
        <el-input v-model="query.keyword" placeholder="搜索求购书名或说明" clearable class="want-kw-input" @keyup.enter="reload" />
        <el-select v-model="query.category" placeholder="全部分类" clearable style="width: 115px" @change="reload">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-select
          v-model="query.dept"
          placeholder="全部院系"
          clearable
          filterable
          allow-create
          default-first-option
          style="width: 145px"
          @change="reload"
        >
          <el-option v-for="d in depts" :key="d" :label="d" :value="d" />
        </el-select>
        <el-switch v-model="onlyOpenFlag" active-text="只看求购中" @change="reload" />
        <el-button type="primary" @click="reload">筛选</el-button>
      </div>
    </el-card>

    <el-empty v-if="!loading && list.length === 0" description="暂无符合条件的求购需求" />

    <div class="want-grid">
      <el-card v-for="item in list" :key="item.id" shadow="hover" class="want-card">
        <div class="want-head">
          <el-tag :type="item.status === 1 ? 'danger' : 'info'" size="small">
            {{ item.status === 1 ? '求购中' : '已求到' }}
          </el-tag>
          <span class="budget">预算 ≤ ¥{{ item.maxPrice }}</span>
        </div>
        <div class="want-title">{{ item.title }}</div>
        <div class="want-tags">
          <el-tag size="small" type="info">{{ item.category }}</el-tag>
          <el-tag size="small" plain>{{ item.dept || '全校通用' }}</el-tag>
        </div>
        <p class="want-desc">{{ item.description || '无额外要求，校内面交优先' }}</p>
        <div class="want-foot">
          <span class="buyer">{{ item.buyerNickname || '校内同学' }} · {{ item.createdAt?.slice(0, 10) }}</span>
          <div class="foot-ops">
            <el-button link type="success" size="small" @click="openMatches(item)">匹配在售</el-button>
            <template v-if="currentUserId && currentUserId === item.buyerId">
              <el-button link type="primary" size="small" @click="openEdit(item)">编辑</el-button>
              <el-button link type="primary" size="small" @click="toggleStatus(item)">
                {{ item.status === 1 ? '标为已求到' : '重新开启' }}
              </el-button>
              <el-button link type="danger" size="small" @click="removeWant(item.id)">删除</el-button>
            </template>
          </div>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" :title="editWantId ? '编辑教材求购' : '发布教材求购'" width="min(92vw, 480px)">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="85px">
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" maxlength="60" placeholder="如：深入理解计算机系统" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width: 100%">
            <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
          </el-select>
        </el-form-item>
        <el-form-item label="最高预算" prop="maxPrice">
          <el-input-number v-model="form.maxPrice" :min="0.01" :max="99999" :precision="2" />
        </el-form-item>
        <el-form-item label="所属院系">
          <el-input v-model="form.dept" maxlength="30" placeholder="选填，如：计算机学院" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" maxlength="300" placeholder="成色期望、面交地点等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitWant">
          {{ editWantId ? '保存修改' : '发布' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="matchVisible" :title="`智能匹配在售：${matchTitle}`" width="min(92vw, 520px)">
      <div v-loading="matchLoading" class="match-body">
        <el-empty
          v-if="!matchLoading && matchedBooks.length === 0"
          description="暂未匹配到预算内且书名相近的在售书籍"
          :image-size="60"
        />
        <div
          v-for="b in matchedBooks"
          :key="b.id"
          class="match-item"
          @click="goBook(b.id)"
        >
          <div class="match-info">
            <div class="match-book-title">{{ b.title }}</div>
            <div class="match-meta">
              <el-tag size="small" type="info">{{ b.category }}</el-tag>
              <span>{{ b.conditionLevel }} 成新</span>
              <span>{{ b.sellerNickname || '校内卖家' }}（{{ b.sellerDept || '未填院系' }}）</span>
            </div>
          </div>
          <div class="match-right">
            <span class="match-price">¥{{ b.price }}</span>
            <el-button link type="primary" size="small">查看</el-button>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../api'

const router = useRouter()
const categories = ['教材', '考研', '课外', '其他']
const defaultDepts = ['计算机学院', '软件学院', '信息工程学院', '全校通用']
const depts = ref([...defaultDepts])

const list = ref([])
const loading = ref(false)
const onlyOpenFlag = ref(true)
const myAlerts = ref(null)
const query = ref({ page: 1, size: 20, keyword: '', category: '', dept: '' })

const dialogVisible = ref(false)
const editWantId = ref(null)
const submitting = ref(false)
const formRef = ref()
const form = ref({ title: '', category: '教材', maxPrice: 25, dept: '', description: '' })

const matchVisible = ref(false)
const matchLoading = ref(false)
const matchTitle = ref('')
const matchedBooks = ref([])

const rules = {
  title: [{ required: true, message: '请输入求购书名', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  maxPrice: [{ required: true, message: '请填写预算', trigger: 'blur' }]
}

const currentUserId = computed(() => {
  try {
    const raw = localStorage.getItem('user')
    return raw ? JSON.parse(raw).id : null
  } catch {
    return null
  }
})

async function loadDepts() {
  try {
    const remote = (await request.get('/wants/depts')) || []
    depts.value = remote.length > 0 ? remote : [...defaultDepts]
  } catch {
    depts.value = [...defaultDepts]
  }
}

async function loadMyAlerts() {
  if (!localStorage.getItem('token')) {
    myAlerts.value = null
    return
  }
  try {
    myAlerts.value = await request.get('/wants/my-matches')
  } catch {
    myAlerts.value = null
  }
}

async function load() {
  loading.value = true
  try {
    const params = { ...query.value, onlyOpen: onlyOpenFlag.value ? 1 : 0 }
    Object.keys(params).forEach((k) => {
      if (params[k] === '' || params[k] === null) delete params[k]
    })
    const data = await request.get('/wants', { params })
    list.value = data.records || []
  } finally {
    loading.value = false
  }
}

function reload() {
  query.value.page = 1
  load()
}

function openPublish() {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录后再发布求购')
    router.push({ path: '/login', query: { redirect: '/wants' } })
    return
  }
  editWantId.value = null
  form.value = { title: '', category: '教材', maxPrice: 25, dept: '', description: '' }
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

function openEdit(item) {
  editWantId.value = item.id
  form.value = {
    title: item.title || '',
    category: item.category || '教材',
    maxPrice: Number(item.maxPrice) || 25,
    dept: item.dept || '',
    description: item.description || ''
  }
  dialogVisible.value = true
  formRef.value?.clearValidate()
}

async function submitWant() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (editWantId.value) {
      await request.put(`/wants/${editWantId.value}`, form.value)
      ElMessage.success('求购已更新')
} else {
      await request.post('/wants', form.value)
      ElMessage.success('求购发布成功')
    }
    dialogVisible.value = false
    await Promise.all([loadDepts(), load(), loadMyAlerts()])
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(item) {
  const next = item.status === 1 ? 0 : 1
  await request.put(`/wants/${item.id}/status`, null, { params: { status: next } })
  ElMessage.success(next === 0 ? '已标记为求到' : '已重新开启求购')
  await Promise.all([loadDepts(), load(), loadMyAlerts()])
}

async function removeWant(id) {
  await ElMessageBox.confirm('确定删除这条求购记录吗？', '提示', { type: 'warning' })
  await request.delete(`/wants/${id}`)
  ElMessage.success('已删除')
  await Promise.all([loadDepts(), load(), loadMyAlerts()])
}

async function openMatches(item) {
  matchTitle.value = item.title
  matchedBooks.value = []
  matchVisible.value = true
  matchLoading.value = true
  try {
    matchedBooks.value = (await request.get(`/wants/${item.id}/matches`)) || []
  } finally {
    matchLoading.value = false
  }
}

function openAlertMatches(alertItem) {
  matchTitle.value = alertItem.wantTitle
  matchedBooks.value = alertItem.books || []
  matchLoading.value = false
  matchVisible.value = true
}

function goBook(id) {
  matchVisible.value = false
  router.push(`/book/${id}`)
}

onMounted(() => {
  loadDepts()
  load()
  loadMyAlerts()
  window.addEventListener('want-matched', loadMyAlerts)
})

onUnmounted(() => {
  window.removeEventListener('want-matched', loadMyAlerts)
})
</script>

<style scoped>
.wants-page {
  margin: 20px 0 40px;
}
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 14px;
}
h2 {
  margin: 0;
}
.sub {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--sg-text-muted, #909399);
}
.alert-card {
  margin-bottom: 14px;
  border-color: var(--sg-success-accent, #1d6f52);
}
.alert-head {
  font-size: 13px;
  color: var(--sg-text-primary, #303133);
  margin-bottom: 8px;
}
.alert-head strong {
  color: var(--sg-success-accent, #1d6f52);
}
.alert-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.alert-tag {
  cursor: pointer;
}
.filter {
  margin-bottom: 16px;
}
.filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}
.want-kw-input {
  width: 220px;
}
.want-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 14px;
}
.want-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.budget {
  color: var(--sg-accent, #c0392b);
  font-weight: 700;
}
.want-title {
  margin: 10px 0 6px;
  font-size: 16px;
  font-weight: 600;
  color: var(--sg-text-primary, #303133);
}
.want-tags {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}
.want-desc {
  color: var(--sg-text-secondary, #606266);
  font-size: 13px;
  line-height: 1.5;
  min-height: 38px;
  margin: 0 0 10px;
}
.want-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
  border-top: 1px dashed var(--sg-border, #ebeef5);
  padding-top: 8px;
}
.foot-ops {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
}
.buyer {
  font-size: 12px;
  color: var(--sg-text-muted, #909399);
}
.match-body {
  min-height: 80px;
}
.match-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 6px;
  border: 1px solid var(--sg-border, #ebeef5);
  margin-bottom: 8px;
  cursor: pointer;
  transition: background-color 0.15s;
}
.match-item:hover {
  background: var(--sg-surface-muted, #f5f7fa);
}
.match-book-title {
  font-weight: 600;
  color: var(--sg-text-primary, #303133);
  margin-bottom: 4px;
}
.match-meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: var(--sg-text-muted, #909399);
}
.match-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  flex: none;
}
.match-price {
  color: var(--sg-accent, #c0392b);
  font-size: 16px;
  font-weight: 700;
}
@media (max-width: 640px) {
  .want-kw-input {
    width: 100%;
  }
}
</style>
