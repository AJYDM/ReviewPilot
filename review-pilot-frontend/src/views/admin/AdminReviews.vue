<template>
  <div class="page">
    <div>
      <h1 class="page-title">差评审核</h1>
      <p class="page-subtitle">跨用户查看和处理全平台差评记录。</p>
    </div>
    <div class="panel">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索商品或差评" clearable style="width: 220px" />
        <el-select v-model="query.platform" clearable placeholder="平台" style="width: 130px">
          <el-option label="淘宝" value="TAOBAO" />
          <el-option label="京东" value="JD" />
          <el-option label="拼多多" value="PDD" />
          <el-option label="其他" value="OTHER" />
        </el-select>
        <el-select v-model="query.severityLevel" clearable placeholder="等级" style="width: 140px">
          <el-option label="LOW" value="LOW" />
          <el-option label="MEDIUM" value="MEDIUM" />
          <el-option label="HIGH" value="HIGH" />
          <el-option label="CRITICAL" value="CRITICAL" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 140px">
          <el-option label="待处理" value="待处理" />
          <el-option label="已回复" value="已回复" />
          <el-option label="已挽回" value="已挽回" />
          <el-option label="关闭" value="关闭" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      </div>
      <el-table :data="records" class="admin-table" v-loading="loading">
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="platform" label="平台" width="90" />
        <el-table-column prop="productName" label="商品" min-width="150" />
        <el-table-column prop="reviewContent" label="差评内容" min-width="280" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="110" />
        <el-table-column label="等级" width="120">
          <template #default="{ row }">
            <el-tag :type="levelType(row.severityLevel)">{{ row.severityLevel }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="辱骂" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.abusive" type="danger">是</el-tag>
            <span v-else class="muted">否</span>
          </template>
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
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
      <el-pagination
        v-model:current-page="query.current"
        class="pager"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="load"
      />
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { pageAdminReviews, updateAdminReviewStatus } from '../../api/admin'

const query = reactive({ current: 1, size: 10, keyword: '', platform: '', severityLevel: '', status: '' })
const records = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const page = await pageAdminReviews(query)
    records.value = page.records
    total.value = page.total
  } finally {
    loading.value = false
  }
}

async function changeStatus(row) {
  await updateAdminReviewStatus(row.id, row.status)
  ElMessage.success('状态已更新')
}

function levelType(level) {
  return { LOW: 'info', MEDIUM: 'warning', HIGH: 'danger', CRITICAL: 'danger' }[level] || 'info'
}

onMounted(load)
</script>

<style scoped>
.admin-table {
  margin-top: 14px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
