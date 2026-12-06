<template>
  <div class="favorites-page">
    <h2>我的收藏</h2>
    <el-empty v-if="!loading && favorites.length === 0" description="还没有收藏任何书籍" />

    <div v-else class="fav-grid">
      <BookCard
        v-for="item in favorites"
        :key="item.bookId"
        :title="item.title"
        :cover-url="item.coverUrl || ''"
        :condition-level="item.conditionLevel || 0"
        :price="item.price"
        :status-mask="getStatusMask(item.status)"
        @select="goDetail(item)"
      >
        <template #footer-right>
          <el-button
            size="small"
            type="danger"
            plain
            @click.stop="handleRemove(item.bookId)"
          >
            移除收藏
          </el-button>
        </template>
      </BookCard>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BookCard from '../components/BookCard.vue'
import { getMyFavorites, removeFavorite } from '../api/favorite'

const router = useRouter()
const favorites = ref([])
const loading = ref(false)

function getStatusMask(status) {
  if (status === 'OFF_SHELF') return '已下架'
  if (status === 'DELETED') return '已删除'
  return ''
}

async function loadFavorites() {
  loading.value = true
  try {
    favorites.value = (await getMyFavorites()) || []
  } finally {
    loading.value = false
  }
}

function goDetail(item) {
  if (item.status === 'DELETED') {
    ElMessage.info('该书籍已被卖家删除，无法查看详情')
    return
  }
  router.push(`/book/${item.bookId}`)
}

async function handleRemove(bookId) {
  await removeFavorite(bookId)
  ElMessage.success('已移除收藏')
  await loadFavorites()
}

onMounted(loadFavorites)
</script>

<style scoped>
.favorites-page {
  margin: 20px 0 40px;
}
h2 {
  margin: 0 0 16px;
}
.fav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 14px;
}
@media (max-width: 640px) {
  .fav-grid {
    grid-template-columns: repeat(2, minmax(145px, 1fr));
    gap: 10px;
  }
}
</style>