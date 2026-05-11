<template>
  <div class="page">
    <div>
      <h1 class="page-title">历史记录</h1>
      <p class="page-subtitle">按平台、风险等级、处理状态筛选差评处理记录。</p>
    </div>
    <div class="panel">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索商品或差评" clearable style="width: 220px" />
        <el-select v-model="query.platform" clearable placeholder="平台" style="width: 140px">
          <el-option label="淘宝" value="TAOBAO" />
          <el-option label="京东" value="JD" />
          <el-option label="拼多多" value="PDD" />
          <el-option label="其他" value="OTHER" />
        </el-select>
        <el-select v-model="query.severityLevel" clearable placeholder="等级" style="width: 150px">
          <el-option label="LOW" value="LOW" />
          <el-option label="MEDIUM" value="MEDIUM" />
          <el-option label="HIGH" value="HIGH" />
          <el-option label="CRITICAL" value="CRITICAL" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 150px">
          <el-option label="待处理" value="待处理" />
          <el-option label="已回复" value="已回复" />
          <el-option label="已挽回" value="已挽回" />
          <el-option label="关闭" value="关闭" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      </div>
      <el-table :data="records" class="history-table" v-loading="loading">
        <el-table-column prop="platform" label="平台" width="90" />
        <el-table-column prop="productName" label="商品" min-width="150" />
        <el-table-column prop="reviewContent" label="差评内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="110" />
        <el-table-column label="等级" width="120">
          <template #default="{ row }">
            <el-tag :type="levelType(row.severityLevel)">{{ row.severityLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="挽回概率" width="110">
          <template #default="{ row }">{{ row.recoverProbability }}%</template>
        </el-table-column>
        <el-table-column label="状态" width="140">
          <template #default="{ row }">
            <el-select v-model="row.status" size="small" @change="changeStatus(row)">
              <el-option label="待处理" value="待处理" />
              <el-option label="已回复" value="已回复" />
              <el-option label="已挽回" value="已挽回" />
              <el-option label="关闭" value="关闭" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="openDetail(row.id)">详情</el-button>
            <el-button text type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.current"
        v-model:page-size="query.size"
        class="pager"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="load"
      />
    </div>
    <el-drawer v-model="drawer" title="差评详情" size="520px">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="商品">{{ detail.productName }}</el-descriptions-item>
          <el-descriptions-item label="差评">{{ detail.reviewContent }}</el-descriptions-item>
          <el-descriptions-item label="关键词">{{ detail.keywords?.join('、') }}</el-descriptions-item>
        </el-descriptions>
        <div class="drawer-replies">
          <ReplyCard v-for="reply in detail.replies" :key="reply.id" :reply="reply" @collect="collect(reply, detail)" />
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import ReplyCard from '../components/ReplyCard.vue'
import { deleteReview, getReview, pageReviews, updateReviewStatus } from '../api/review'
import { saveTemplate } from '../api/template'

const query = reactive({ current: 1, size: 10, keyword: '', platform: '', severityLevel: '', status: '' })
const records = ref([])
const total = ref(0)
const loading = ref(false)
const drawer = ref(false)
const detail = ref(null)

async function load() {
  loading.value = true
  try {
    const page = await pageReviews(query)
    records.value = page.records
    total.value = page.total
  } finally {
    loading.value = false
  }
}

async function changeStatus(row) {
  await updateReviewStatus(row.id, row.status)
  ElMessage.success('状态已更新')
}

async function openDetail(id) {
  detail.value = await getReview(id)
  drawer.value = true
}

async function remove(id) {
  await ElMessageBox.confirm('确认删除这条记录？', '提示')
  await deleteReview(id)
  await load()
  ElMessage.success('已删除')
}

async function collect(reply, review) {
  await saveTemplate({ title: `${review.category || '通用'}回复模板`, content: reply.replyContent, style: reply.style, category: review.category })
  ElMessage.success('已收藏')
}

function levelType(level) {
  return { LOW: 'info', MEDIUM: 'warning', HIGH: 'danger', CRITICAL: 'danger' }[level] || 'info'
}

onMounted(load)
</script>

<style scoped>
.history-table {
  margin-top: 14px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}

.drawer-replies {
  margin-top: 16px;
  display: grid;
  gap: 12px;
}
</style>
