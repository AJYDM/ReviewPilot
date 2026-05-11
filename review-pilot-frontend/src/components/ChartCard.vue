<template>
  <div class="panel chart-card">
    <div class="chart-head">
      <strong>{{ title }}</strong>
      <span v-if="hint">{{ hint }}</span>
    </div>
    <div ref="chartRef" class="chart"></div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import 'echarts-wordcloud'

const props = defineProps({
  title: { type: String, required: true },
  hint: { type: String, default: '' },
  option: { type: Object, required: true }
})

const chartRef = ref()
let chart

function render() {
  if (!chartRef.value) return
  if (!chart) chart = echarts.init(chartRef.value)
  chart.setOption(props.option, true)
}

onMounted(() => {
  render()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chart?.dispose()
})

watch(() => props.option, render, { deep: true })

function resize() {
  chart?.resize()
}
</script>

<style scoped>
.chart-card {
  min-height: 360px;
}

.chart-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #182033;
}

.chart-head span {
  color: #748094;
  font-size: 12px;
}

.chart {
  width: 100%;
  height: 300px;
  margin-top: 12px;
}
</style>
