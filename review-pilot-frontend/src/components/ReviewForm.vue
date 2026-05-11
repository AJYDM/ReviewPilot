<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-width="92px">
    <el-form-item label="平台" prop="platform">
      <el-select v-model="form.platform" placeholder="选择电商平台">
        <el-option label="淘宝" value="TAOBAO" />
        <el-option label="京东" value="JD" />
        <el-option label="拼多多" value="PDD" />
        <el-option label="其他" value="OTHER" />
      </el-select>
    </el-form-item>
    <el-form-item label="商品名称" prop="productName">
      <el-input v-model="form.productName" placeholder="例如：夏季透气运动鞋" />
    </el-form-item>
    <el-form-item label="订单号">
      <el-input v-model="form.orderNo" placeholder="可选" />
    </el-form-item>
    <el-form-item label="差评内容" prop="reviewContent">
      <el-input
        v-model="form.reviewContent"
        type="textarea"
        :rows="7"
        maxlength="1200"
        show-word-limit
        placeholder="粘贴用户差评内容"
      />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" :loading="loading" :icon="Promotion" @click="submit">一键分析并生成回复</el-button>
      <el-button @click="fillDemo">填入示例</el-button>
    </el-form-item>
  </el-form>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { Promotion } from '@element-plus/icons-vue'

const emit = defineEmits(['submit'])
defineProps({ loading: Boolean })

const formRef = ref()
const form = reactive({
  platform: 'TAOBAO',
  productName: '',
  orderNo: '',
  reviewContent: ''
})

const rules = {
  platform: [{ required: true, message: '请选择平台', trigger: 'change' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  reviewContent: [{ required: true, message: '请输入差评内容', trigger: 'blur' }]
}

function fillDemo() {
  form.platform = 'JD'
  form.productName = '蓝牙降噪耳机'
  form.orderNo = 'DEMO20260510'
  form.reviewContent = '物流太慢了，客服也没人理，耳机收到后还有杂音，真的非常失望，再也不想买了。'
}

async function submit() {
  await formRef.value.validate()
  emit('submit', { ...form })
}
</script>
