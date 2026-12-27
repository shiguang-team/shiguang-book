<template>
  <el-card shadow="hover" class="book-card" :class="{ disabled: !!statusMask }" @click="$emit('select')">
    <div class="cover">
      <img v-if="coverUrl" :src="coverUrl" loading="lazy" :alt="title" />
      <span v-else>{{ (title || '书').slice(0, 2) }}</span>
      <div v-if="statusMask" class="status-mask">{{ statusMask }}</div>
    </div>
    <div class="title">{{ title }}</div>
    <div v-if="category || conditionLevel" class="meta">
      <el-tag v-if="category" size="small" type="info">{{ category }}</el-tag>
      <span v-if="conditionLevel" class="cond">{{ conditionLevel }} 成新</span>
    </div>
    <div class="bottom">
      <span v-if="price !== null && price !== undefined" class="price">¥{{ price }}</span>
      <span v-else class="deleted-tip">原书已失效</span>
      <slot name="footer-right">
        <span class="seller">{{ sellerNickname }}</span>
      </slot>
    </div>
  </el-card>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  coverUrl: { type: String, default: '' },
  category: { type: String, default: '' },
  conditionLevel: { type: Number, default: 0 },
  price: { type: [Number, String], default: null },
  sellerNickname: { type: String, default: '' },
  statusMask: { type: String, default: '' }
})
defineEmits(['select'])
</script>

<style scoped>
.book-card {
  cursor: pointer;
}
.book-card.disabled {
  opacity: 0.78;
}
.cover {
  position: relative;
  height: 120px;
  border-radius: 6px;
  background: var(--sg-surface-muted, #f2f3f5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  color: var(--sg-accent, #c0392b);
  overflow: hidden;
}
.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.status-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.56);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}
.title {
  margin: 10px 0 6px;
  font-weight: 600;
  color: var(--sg-text-primary, #303133);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--sg-text-secondary, #606266);
  font-size: 12px;
}
.bottom {
  margin-top: 10px;
  display: flex;
  justify-content: space-between;
  align-items: baseline;
}
.price {
  color: var(--sg-accent, #c0392b);
  font-size: 18px;
  font-weight: 700;
}
.seller,
.deleted-tip {
  font-size: 12px;
  color: var(--sg-text-muted, #909399);
}
</style>
