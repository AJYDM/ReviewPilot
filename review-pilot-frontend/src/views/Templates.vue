<template>
  <div class="page">
    <div>
      <h1 class="page-title">收藏模板</h1>
      <p class="page-subtitle">沉淀高质量客服话术，复用表现稳定的 AI 回复。</p>
    </div>
    <div class="panel">
      <div class="toolbar">
        <el-input v-model="keyword" placeholder="搜索模板" clearable style="width: 240px" />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
        <el-button :icon="Plus" @click="openCreate">新增模板</el-button>
      </div>
      <el-table :data="records" class="template-table" v-loading="loading">
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="content" label="内容" min-width="320" show-overflow-tooltip />
        <el-table-column prop="style" label="风格" width="120" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="useCount" label="使用次数" width="100" />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button text type="primary" @click="copy(row)">复制</el-button>
            <el-button text @click="edit(row)">编辑</el-button>
            <el-button text type="danger" @click="remove(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="current"
        class="pager"
        layout="total, prev, pager, next"
        :total="total"
        @current-change="load"
      />
    </div>
    <el-dialog v-model="dialog" :title="form.id ? '编辑模板' : '新增模板'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="风格">
          <el-select v-model="form.style">
            <el-option label="官方客服" value="OFFICIAL" />
            <el-option label="温柔道歉" value="GENTLE" />
            <el-option label="幽默风格" value="HUMOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { deleteTemplate, pageTemplates, saveTemplate, updateTemplate, useTemplate } from '../api/template'

const keyword = ref('')
const current = ref(1)
const total = ref(0)
const records = ref([])
const loading = ref(false)
const dialog = ref(false)
const form = reactive({ id: null, title: '', content: '', style: 'OFFICIAL', category: '通用' })

async function load() {
  loading.value = true
  try {
    const page = await pageTemplates({ current: current.value, size: 10, keyword: keyword.value })
    records.value = page.records
    total.value = page.total
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, title: '', content: '', style: 'OFFICIAL', category: '通用' })
  dialog.value = true
}

function edit(row) {
  Object.assign(form, row)
  dialog.value = true
}

async function save() {
  if (form.id) {
    await updateTemplate(form.id, form)
  } else {
    await saveTemplate(form)
  }
  dialog.value = false
  await load()
  ElMessage.success('已保存')
}

async function copy(row) {
  await navigator.clipboard.writeText(row.content)
  await useTemplate(row.id)
  row.useCount += 1
  ElMessage.success('已复制模板内容')
}

async function remove(id) {
  await ElMessageBox.confirm('确认删除该模板？', '提示')
  await deleteTemplate(id)
  await load()
  ElMessage.success('已删除')
}

onMounted(load)
</script>

<style scoped>
.template-table {
  margin-top: 14px;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
