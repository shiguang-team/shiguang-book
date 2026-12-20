<template>
  <el-card shadow="never" class="card">
    <h2>{{ editId ? '编辑书籍' : '发布书籍' }}</h2>
    <el-form :model="form" :rules="rules" ref="formRef" label-width="85px">
      <el-form-item label="ISBN">
        <div class="isbn-row">
          <el-input v-model="form.isbn" maxlength="20" placeholder="选填，输入 10/13 位 ISBN 可自动识别教材" />
          <el-button :loading="isbnLoading" @click="lookupIsbn">智能识别</el-button>
        </div>
      </el-form-item>
      <el-form-item label="书名" prop="title">
        <el-input v-model="form.title" maxlength="60" show-word-limit placeholder="如：高等数学（第七版）" />
      </el-form-item>
      <el-form-item label="作者">
        <el-input v-model="form.author" maxlength="60" placeholder="选填，如：同济大学数学系" />
      </el-form-item>
      <el-form-item label="分类" prop="category">
        <el-select v-model="form.category" placeholder="请选择">
          <el-option v-for="c in categories" :key="c" :label="c" :value="c" />
        </el-select>
      </el-form-item>
      <el-form-item label="成色" prop="conditionLevel">
        <el-rate v-model="form.conditionLevel" :max="10" />
        <span class="hint">{{ form.conditionLevel }} 成新</span>
      </el-form-item>
      <el-form-item label="价格" prop="price">
        <el-input-number v-model="form.price" :min="0.01" :max="99999" :precision="2" :step="1" />
        <span class="hint">元</span>
      </el-form-item>
      <el-form-item label="实物图片">
        <div class="multi-upload">
          <div v-for="(url, idx) in imageList" :key="url + idx" class="thumb-box">
            <img :src="url" alt="" class="preview" />
            <span v-if="idx === 0" class="cover-badge">封面</span>
            <span class="remove-btn" @click="removeImage(idx)">×</span>
          </div>
          <el-upload
            v-if="imageList.length < 5"
            :show-file-list="false"
            :http-request="uploadCover"
            accept="image/png,image/jpeg,image/webp"
          >
            <div class="upload-slot">{{ uploadLoading ? '上传中...' : '+ 上传图片' }}<br /><span>({{ imageList.length }}/5)</span></div>
          </el-upload>
        </div>
        <div class="upload-tip">最多上传 5 张实拍图（每张 2MB 以内），第一张默认作为封面</div>
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="4" maxlength="500" show-word-limit />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="loading" @click="submit">
          {{ editId ? '保存修改' : '发布' }}
        </el-button>
        <el-button @click="$router.back()">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../api'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)
const isbnLoading = ref(false)
const uploadLoading = ref(false)
const categories = ['教材', '考研', '课外', '其他']
const imageList = ref([])

const defaultForm = () => ({
  title: '',
  author: '',
  isbn: '',
  category: '教材',
  conditionLevel: 9,
  price: 10,
  description: '',
  cover: '',
  images: ''
})

const form = ref(defaultForm())
const editId = computed(() => (route.query.id ? Number(route.query.id) : null))

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

function syncImagesToForm() {
  form.value.images = imageList.value.join(',')
  form.value.cover = imageList.value[0] || ''
}

async function initByQuery() {
  if (editId.value) {
    const book = await request.get(`/books/${editId.value}`)
    const imgs = book.images
      ? book.images.split(',').map((s) => s.trim()).filter(Boolean)
      : book.cover
      ? [book.cover]
      : []
    imageList.value = imgs.slice(0, 5)
    form.value = {
      title: book.title || '',
      author: book.author || '',
      isbn: book.isbn || '',
      category: book.category || '教材',
      conditionLevel: book.conditionLevel || 9,
      price: Number(book.price) || 10,
      description: book.description || '',
      cover: book.cover || '',
      images: book.images || ''
    }
    syncImagesToForm()
  } else {
    imageList.value = []
    form.value = defaultForm()
    formRef.value?.clearValidate()
  }
}

watch(() => route.query.id, initByQuery)
onMounted(initByQuery)

async function lookupIsbn() {
  const raw = (form.value.isbn || '').trim()
  if (!raw) {
    ElMessage.warning('请先输入 ISBN 编号')
    return
  }
  isbnLoading.value = true
  try {
    const data = await request.get(`/isbn/${encodeURIComponent(raw)}`)
    form.value.isbn = data.isbn
    if (data.found) {
      form.value.title = data.title || form.value.title
      form.value.author = data.author || form.value.author
      form.value.category = data.category || form.value.category
      ElMessage.success('已自动识别并回填教材信息')
    } else {
      ElMessage.info('ISBN 校验合法，暂未收录至本地教材库，请手动补全书名')
    }
  } finally {
    isbnLoading.value = false
  }
}

function uploadCover(options) {
  if (options.file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 2MB')
    return
  }
  const fd = new FormData()
  fd.append('file', options.file)
  uploadLoading.value = true
  request
    .post('/upload', fd)
    .then((data) => {
      if (imageList.value.length < 5) {
        imageList.value.push(data.url)
        syncImagesToForm()
        ElMessage.success('图片已上传')
      }
    })
    .catch(() => {})
    .finally(() => {
      uploadLoading.value = false
    })
}

function removeImage(idx) {
  imageList.value.splice(idx, 1)
  syncImagesToForm()
}

async function submit() {
  await formRef.value.validate()
  syncImagesToForm()
  loading.value = true
  try {
    if (editId.value) {
      await request.put(`/books/${editId.value}`, form.value)
      ElMessage.success('修改已保存')
      router.replace(`/book/${editId.value}`)
    } else {
      const book = await request.post('/books', form.value)
      ElMessage.success('发布成功')
      router.replace(`/book/${book.id}`)
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.card {
  max-width: 680px;
  margin: 24px auto;
}
h2 {
  margin: 0 0 18px;
}
.isbn-row {
  display: flex;
  gap: 8px;
  width: 100%;
}
.hint {
  margin-left: 10px;
  color: var(--sg-text-secondary, #909399);
  font-size: 13px;
}
.multi-upload {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.thumb-box {
  position: relative;
  width: 100px;
  height: 125px;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid var(--sg-border, #ebeef5);
}
.preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.cover-badge {
  position: absolute;
  left: 4px;
  top: 4px;
  background: rgba(192, 57, 43, 0.88);
  color: #fff;
  font-size: 11px;
  padding: 1px 5px;
  border-radius: 4px;
}
.remove-btn {
  position: absolute;
  right: 4px;
  top: 4px;
  width: 18px;
  height: 18px;
  line-height: 17px;
  text-align: center;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  cursor: pointer;
  font-size: 13px;
}
.upload-slot {
  width: 100px;
  height: 125px;
  border: 1px dashed var(--sg-border, #dcdfe6);
  border-radius: 6px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--sg-text-secondary, #909399);
  font-size: 12px;
  text-align: center;
  cursor: pointer;
}
.upload-slot:hover {
  border-color: #409eff;
  color: #409eff;
}
.upload-tip {
  width: 100%;
  margin-top: 6px;
  font-size: 12px;
  color: var(--sg-text-secondary, #909399);
}
</style>
