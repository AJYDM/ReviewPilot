<template>
  <div class="page">
    <div>
      <h1 class="page-title">首页仪表盘</h1>
      <p class="page-subtitle">实时观察差评风险、挽回概率和客服处理进展。</p>
    </div>
    <div class="grid-4">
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
      <div class="stat-card">
        <div class="stat-label">已挽回</div>
        <div class="stat-value">{{ overview.recoveredCount || 0 }}</div>
      </div>
    </div>
    <div class="grid-2">
      <ChartCard title="差评分类" :option="categoryOption" />
      <ChartCard title="近7天挽回趋势" :option="trendOption" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import ChartCard from '../components/ChartCard.vue'
import { getCategory, getOverview, getTrend } from '../api/statistics'

const overview = ref({})
const category = ref([])
const trend = ref([])

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item' },
  color: ['#1d4ed8', '#16a34a', '#f97316', '#7c3aed', '#0891b2', '#dc2626'],
  series: [{ type: 'pie', radius: ['42%', '70%'], data: category.value }]
}))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  xAxis: { type: 'category', data: trend.value.map((i) => i.date) },
  yAxis: { type: 'value', axisLabel: { formatter: '{value}%' } },
  color: ['#16a34a'],
  series: [{ name: '挽回概率', type: 'line', smooth: true, areaStyle: {}, data: trend.value.map((i) => i.recoverProbability || 0) }]
}))

onMounted(async () => {
  overview.value = await getOverview()
  category.value = await getCategory()
  trend.value = await getTrend()
})
</script>
