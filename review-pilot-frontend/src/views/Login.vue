<template>
  <div class="login-page">
    <div class="login-visual">
      <h1>AI 电商差评转化助手</h1>
      <p>把差评处理变成结构化工作流：分析风险、生成回复、沉淀模板、观察转化。</p>
    </div>
    <div class="login-box">
      <h2>{{ isRegister ? '创建商家账号' : '商家登录' }}</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" size="large" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item v-if="isRegister" label="昵称">
          <el-input v-model="form.nickname" size="large" placeholder="店铺或客服昵称" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="submit">
          {{ isRegister ? '注册并进入' : '登录' }}
        </el-button>
      </el-form>
      <el-button text class="switch-btn" @click="isRegister = !isRegister">
        {{ isRegister ? '已有账号，去登录' : '没有账号，立即注册' }}
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, register } from '../api/auth'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const formRef = ref()
const loading = ref(false)
const isRegister = ref(false)
const form = reactive({ username: 'demo', password: '123456', nickname: '演示商家' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }]
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    const data = isRegister.value ? await register(form) : await login(form)
    auth.setLogin(data)
    ElMessage.success('欢迎回来')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1.1fr 420px;
  background: #f6f7fb;
}

.login-visual {
  padding: 12vh 8vw;
  background: linear-gradient(135deg, #102a43 0%, #1d4ed8 52%, #f97316 100%);
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-visual h1 {
  max-width: 680px;
  font-size: 48px;
  line-height: 1.16;
  margin: 0;
  letter-spacing: 0;
}

.login-visual p {
  margin-top: 20px;
  max-width: 620px;
  font-size: 18px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.88);
}

.login-box {
  background: #fff;
  padding: 10vh 34px;
  border-left: 1px solid #e7eaf0;
}

.login-box h2 {
  margin: 0 0 28px;
  font-size: 26px;
}

.login-btn,
.switch-btn {
  width: 100%;
}

.switch-btn {
  margin-top: 14px;
}

@media (max-width: 860px) {
  .login-page {
    grid-template-columns: 1fr;
  }

  .login-visual {
    min-height: 260px;
    padding: 40px 26px;
  }

  .login-visual h1 {
    font-size: 34px;
  }

  .login-box {
    border-left: 0;
    padding: 34px 24px;
  }
}
</style>
