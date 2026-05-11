<template>
  <div class="reply-card">
    <div class="reply-head">
      <el-tag :type="tagType">{{ styleName }}</el-tag>
      <span>建议优惠券 {{ reply.couponAmount || 0 }} 元</span>
    </div>
    <p class="reply-content">{{ reply.replyContent }}</p>
    <div class="compensation">{{ reply.compensationSuggestion }}</div>
    <div class="reply-actions">
      <el-button :icon="DocumentCopy" @click="copy">复制</el-button>
      <el-button type="primary" :icon="Star" @click="$emit('collect', reply)">收藏</el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ElMessage } from 'element-plus'
import { DocumentCopy, Star } from '@element-plus/icons-vue'

const props = defineProps({
  reply: { type: Object, required: true }
})

defineEmits(['collect'])

const styleName = computed(() => ({
  OFFICIAL: '官方客服',
  GENTLE: '温柔道歉',
  HUMOR: '幽默风格'
})[props.reply.style] || props.reply.style)

const tagType = computed(() => ({
  OFFICIAL: 'primary',
  GENTLE: 'success',
  HUMOR: 'warning'
})[props.reply.style] || 'info')

async function copy() {
  await navigator.clipboard.writeText(props.reply.replyContent || '')
  ElMessage.success('已复制回复内容')
}
</script>

<style scoped>
.reply-card {
  min-height: 260px;
  background: #fff;
  border: 1px solid #e7eaf0;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.reply-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  color: #697386;
  font-size: 13px;
}

.reply-content {
  flex: 1;
  line-height: 1.75;
  color: #27324a;
  margin: 0;
}

.compensation {
  padding: 10px 12px;
  border-radius: 8px;
  background: #f3f7f1;
  color: #3f5e32;
}

.reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
