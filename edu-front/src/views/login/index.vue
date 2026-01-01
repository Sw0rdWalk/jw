<template>
  <div class="login-container">
    <div class="login-bg"></div>
    <div class="login-card">
      <div class="login-header">
        <el-icon size="48" color="#409eff"><School /></el-icon>
        <h2>教务管理系统</h2>
        <p>Educational Administration System</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            prefix-icon="User"
            size="large"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-btn"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-footer">
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({

})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    // 1. 登录前清理旧缓存
    localStorage.clear()

    // 2. 执行登录
    const res = await login(form)
    
    // 3. 这里的 res.data 就是后端的 LoginVO，直接存入即可
    if (res.data) {
      userStore.setToken(res.data.token)
      userStore.setUserInfo(res.data) 
      
      ElMessage.success('登录成功')
      router.push('/')
    }
  } catch (error) {
    console.error('登录失败', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  /* Lighter, fresher gradient: Soft Lavender to Sky Blue */
  background: linear-gradient(120deg, #e0c3fc 0%, #8ec5fc 100%);
}

/* ... decorative background elements remain ... */
.login-container::before {
  /* ... same content ... */
  content: '';
  position: absolute;
  top: -100px;
  right: -100px;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.8), rgba(255,255,255,0)); /* Whitened for light bg */
  border-radius: 50%;
  filter: blur(60px);
  animation: float 10s infinite ease-in-out;
}

.login-container::after {
  /* ... same content ... */
  content: '';
  position: absolute;
  bottom: -100px;
  left: -100px;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.8), rgba(255,255,255,0)); /* Whitened for light bg */
  border-radius: 50%;
  filter: blur(50px);
  animation: float 8s infinite ease-in-out reverse;
}

/* Float animation remains the same, assuming it's correctly closed in original */

.login-card {
  width: 420px;
  padding: 40px;
  background: rgba(255, 255, 255, 0.75); /* Slightly more opaque for readability on light bg */
  backdrop-filter: blur(25px);
  border: 1px solid rgba(255, 255, 255, 0.6);
  border-radius: 24px;
  box-shadow: 0 20px 40px rgba(31, 38, 135, 0.1); /* Softer shadow */
  z-index: 10;
  display: flex;
  flex-direction: column;
  
  /* Entrance Animation */
  animation: fadeInUp 0.8s cubic-bezier(0.2, 0.8, 0.2, 1);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 40px;

  h2 {
    margin: 15px 0 8px;
    color: #2c3e50;
    font-size: 28px;
    font-weight: 700;
    letter-spacing: 1px;
  }

  p {
    color: #606266;
    font-size: 14px;
    text-transform: uppercase;
    letter-spacing: 2px;
  }
}

.login-form {
  .el-input {
    --el-input-bg-color: rgba(255, 255, 255, 0.8);
    --el-input-border-color: transparent;
    --el-input-hover-border-color: rgba(64, 158, 255, 0.5);
    --el-input-focus-border-color: #409eff;
    
    :deep(.el-input__wrapper) {
      box-shadow: none;
      background-color: rgba(255, 255, 255, 0.8);
      border-radius: 12px;
      padding: 10px 15px;
      margin-bottom: 20px;
      transition: all 0.3s;
      
      &.is-focus, &:hover {
        background-color: #ffffff;
        box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
      }
    }
  }
}

.login-btn {
  width: 100%;
  height: 50px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 1px;
  border-radius: 12px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
  border: none;
  transition: all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  margin-top: 10px;
  
  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 10px 20px rgba(118, 75, 162, 0.3);
  }
  
  &:active {
    transform: translateY(-1px);
  }
}

.login-footer {
  text-align: center;
  margin-top: 20px;

  p {
    color: #999;
    font-size: 12px;
  }
}
</style>
