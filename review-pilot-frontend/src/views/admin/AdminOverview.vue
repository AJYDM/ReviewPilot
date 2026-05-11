<template>
  <div class="page">
    <div>
      <h1 class="page-title">平台总览</h1>
      <p class="page-subtitle">面向管理员的全平台用户、差评风险和挽回趋势视图。</p>
    </div>
    <div class="grid-4">
      <div class="stat-card">
        <div class="stat-label">用户总数</div>
        <div class="stat-value">{{ overview.userCount || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">差评总数</div>
        <div class="stat-value">{{ overview.totalReviews || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">高风险差评</div>
        <div class="stat-value">{{ overview.highRiskCount || 0 }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">平均挽回概率</div>
        <div class="stat-value">{{ overview.avgRecoverProbability || 0 }}%</div>
      </div>
    </div>
    <div class="grid-2">
      <ChartCard title="全平台差评分类" :option="categoryOption" />
      <ChartCard title="平台来源分布" :option="platformOption" />
      <ChartCard title="近7天挽回趋势" :option="trendOption" />
      <div class="panel risk-panel">
        <strong>运营风险摘要</strong>
        <el-descriptions :column="1" border class="risk-desc">
          <el-descriptions-item label="辱骂风险">{{ overview.abusiveCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="已挽回">{{ overview.recoveredCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="处理建议">优先关注 CRITICAL 和 HIGH 差评，安排资深客服跟进。</el-descriptions-item>
        </el-descriptions>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import ChartCard from '../../components/ChartCard.vue'
import { getAdminCategory, getAdminOverview, getAdminPlatform, getAdminTrend } from '../../api/admin'

const overview = ref({})
const category = ref([])
const platform = ref([])
const trend = ref([])

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item' },
  color: ['#1d4ed8', '#16a34a', '#f97316', '#0891b2', '#dc2626', '#7c3aed'],
  series: [{ type: 'pie', radius: ['42%', '70%'], data: category.value }]
}))

const platformOption = computed(() => ({
  tooltip: {},
  xAxis: { type: 'category', data: platform.value.map((i) => i.name) },
  yAxis: { type: 'value' },
  color: ['#f97316'],
  series: [{ type: 'bar', barWidth: 28, data: platform.value.map((i) => i.value) }]
}))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: trend.value.map((i) => i.date) },
  yAxis: { type: 'value' },
  color: ['#16a34a'],
  series: [{ name: '挽回概率', type: 'line', smooth: true, areaStyle: {}, data: trend.value.map((i) => i.recoverProbability || 0) }]
}))

onMounted(async () => {
  ;[overview.value, category.value, platform.value, trend.value] = await Promise.all([
    getAdminOverview(),
    getAdminCategory(),
    getAdminPlatform(),
    getAdminTrend()
  ])
})
</script>

<style scoped>
.risk-panel {
  min-height: 360px;
}

.risk-desc {
  margin-top: 16px;
}
</style>
