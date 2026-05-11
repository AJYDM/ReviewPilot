<template>
  <div class="page">
    <div>
      <h1 class="page-title">AI回复生成</h1>
      <p class="page-subtitle">独立生成三种客服回复风格，适合客服临时处理或话术打磨。</p>
    </div>
    <div class="panel">
      <el-input v-model="content" type="textarea" :rows="6" maxlength="1200" show-word-limit placeholder="输入差评内容" />
      <div class="toolbar generate-bar">
        <el-button type="primary" :loading="loading" :icon="MagicStick" @click="generate">生成三风格回复</el-button>
      </div>
    </div>
    <div v-if="replies.length" class="reply-grid">
      <ReplyCard v-for="reply in replies" :key="reply.style" :reply="reply" @collect="collect" />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick } from '@element-plus/icons-vue'
import ReplyCard from '../components/ReplyCard.vue'
import { analyzeText, generateAllReplies } from '../api/ai'
import { saveTemplate } from '../api/template'

const content = ref('这家店发货慢，客服回复也很敷衍，东西收到还有瑕疵，非常失望。')
const replies = ref([])
const loading = ref(false)

async function generate() {
  if (!content.value.trim()) return ElMessage.warning('请输入差评内容')
  loading.value = true
  try {
    const analysis = await analyzeText(content.value)
    replies.value = await generateAllReplies({
      reviewContent: content.value,
      analysisJson: JSON.stringify(analysis)
    })
  } finally {
    loading.value = false
  }
}

async function collect(reply) {
  await saveTemplate({ title: `${reply.style}回复模板`, content: reply.replyContent, style: reply.style, category: '通用' })
  ElMessage.success('已收藏为模板')
}
</script>

<style scoped>
.generate-bar {
  margin-top: 14px;
}
</style>
