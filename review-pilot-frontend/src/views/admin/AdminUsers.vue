<template>
  <div class="page">
    <div>
      <h1 class="page-title">用户管理</h1>
      <p class="page-subtitle">管理商家账号状态和后台权限。</p>
    </div>
    <div class="panel">
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索用户名或昵称" clearable style="width: 220px" />
        <el-select v-model="query.role" clearable placeholder="角色" style="width: 130px">
          <el-option label="USER" value="USER" />
          <el-option label="ADMIN" value="ADMIN" />
        </el-select>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 130px">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
      </div>
      <el-table :data="records" class="admin-table" v-loading="loading">
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column prop="username" label="用户名" min-width="150" />
        <el-table-column prop="nickname" label="昵称" min-width="150" />
        <el-table-column label="角色" width="150">
          <template #default="{ row }">
            <el-select v-model="row.role" size="small" @change="saveUser(row)">
              <el-option label="USER" value="USER" />
              <el-option label="ADMIN" value="ADMIN" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="130">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              active-text="启用"
              inactive-text="禁用"
              @change="saveUser(row)"
            />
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
import { pageAdminUsers, updateAdminUser } from '../../api/admin'

const query = reactive({ current: 1, size: 10, keyword: '', role: '', status: null })
const records = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const params = { ...query }
    if (params.status === '') params.status = null
    const page = await pageAdminUsers(params)
    records.value = page.records
    total.value = page.total
  } finally {
    loading.value = false
  }
}

async function saveUser(row) {
  await updateAdminUser(row.id, { role: row.role, status: row.status })
  ElMessage.success('用户已更新')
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
