<template>
  <div class="page">
    <div>
      <h1 class="page-title">差评分析</h1>
      <p class="page-subtitle">提交差评后，系统会自动完成情绪识别、严重等级、挽回概率和三风格回复生成。</p>
    </div>
    <div class="grid-2">
      <div class="panel">
        <ReviewForm :loading="loading" @submit="handleSubmit" />
      </div>
      <div class="panel">
        <h3>AI 分析结果</h3>
        <el-empty v-if="!result" description="暂无分析结果" />
        <template v-else>
          <div class="tag-row">
            <el-tag>{{ result.sentiment }}</el-tag>
            <el-tag type="success">{{ result.category }}</el-tag>
            <el-tag :type="levelType(result.severityLevel)">{{ result.severityLevel }}</el-tag>
            <el-tag v-if="result.abusive" type="danger">辱骂风险</el-tag>
          </div>
          <el-descriptions :column="1" border class="desc">
            <el-descriptions-item label="挽回概率">{{ result.recoverProbability }}%</el-descriptions-item>
            <el-descriptions-item label="关键词">{{ result.keywords?.join('、') }}</el-descriptions-item>
            <el-descriptions-item label="建议动作">{{ result.replies?.[0]?.compensationSuggestion || '优先道歉并给出明确处理动作' }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </div>
    </div>
    <div v-if="result?.replies?.length" class="reply-grid">
      <ReplyCard v-for="reply in result.replies" :key="reply.id" :reply="reply" @collect="collect" />
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import ReviewForm from '../components/ReviewForm.vue'
import ReplyCard from '../components/ReplyCard.vue'
import { createReview } from '../api/review'
import { saveTemplate } from '../api/template'

const loading = ref(false)
const result = ref(null)

async function handleSubmit(payload) {
  loading.value = true
  try {
    result.value = await createReview(payload)
    ElMessage.success('AI 分析完成')
  } finally {
    loading.value = false
  }
}

async function collect(reply) {
  await saveTemplate({
    title: `${styleName(reply.style)}模板`,
    content: reply.replyContent,
    style: reply.style,
    category: result.value?.category || '通用'
  })
  ElMessage.success('已收藏为模板')
}

function styleName(style) {
  return { OFFICIAL: '官方客服', GENTLE: '温柔道歉', HUMOR: '幽默' }[style] || style
}

function levelType(level) {
  return { LOW: 'info', MEDIUM: 'warning', HIGH: 'danger', CRITICAL: 'danger' }[level] || 'info'
}
</script>

<style scoped>
.desc {
  margin-top: 18px;
}
</style>
