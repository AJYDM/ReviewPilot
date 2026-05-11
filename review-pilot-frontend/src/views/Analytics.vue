<template>
  <div class="page">
    <div>
      <h1 class="page-title">数据分析</h1>
      <p class="page-subtitle">从分类、平台、关键词和趋势理解店铺差评来源。</p>
    </div>
    <div class="grid-2">
      <ChartCard title="差评分类统计" :option="categoryOption" />
      <ChartCard title="平台分布" :option="platformOption" />
      <ChartCard title="关键词云分析" :option="wordOption" />
      <ChartCard title="满意度趋势" hint="以挽回概率代表满意度改善机会" :option="trendOption" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import ChartCard from '../components/ChartCard.vue'
import { getCategory, getKeywords, getPlatform, getTrend } from '../api/statistics'

const category = ref([])
const platform = ref([])
const keywords = ref([])
const trend = ref([])

const categoryOption = computed(() => ({
  tooltip: { trigger: 'item' },
  color: ['#1d4ed8', '#16a34a', '#f97316', '#0891b2', '#dc2626', '#7c3aed'],
  series: [{ type: 'pie', radius: '68%', data: category.value }]
}))

const platformOption = computed(() => ({
  tooltip: {},
  xAxis: { type: 'category', data: platform.value.map((i) => i.name) },
  yAxis: { type: 'value' },
  color: ['#f97316'],
  series: [{ type: 'bar', barWidth: 28, data: platform.value.map((i) => i.value) }]
}))

const wordOption = computed(() => ({
  tooltip: {},
  series: [{
    type: 'wordCloud',
    shape: 'circle',
    sizeRange: [16, 48],
    rotationRange: [-35, 35],
    textStyle: {
      color() {
        const colors = ['#1d4ed8', '#16a34a', '#f97316', '#0891b2', '#dc2626']
        return colors[Math.floor(Math.random() * colors.length)]
      }
    },
    data: keywords.value
  }]
}))

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['挽回概率', '已挽回数'] },
  xAxis: { type: 'category', data: trend.value.map((i) => i.date) },
  yAxis: [{ type: 'value' }, { type: 'value' }],
  color: ['#16a34a', '#1d4ed8'],
  series: [
    { name: '挽回概率', type: 'line', smooth: true, data: trend.value.map((i) => i.recoverProbability || 0) },
    { name: '已挽回数', type: 'bar', yAxisIndex: 1, data: trend.value.map((i) => i.recoveredCount || 0) }
  ]
}))

onMounted(async () => {
  ;[category.value, platform.value, keywords.value, trend.value] = await Promise.all([
    getCategory(),
    getPlatform(),
    getKeywords(),
    getTrend()
  ])
})
</script>
