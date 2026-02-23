<template>
  <div class="login-container">
    <!-- 动态背景装饰 -->
    <div class="bg-shape shape-1"></div>
    <div class="bg-shape shape-2"></div>

    <div class="login-box">
      <div class="login-header">
        <div class="logo-circle">
          <el-icon><School /></el-icon>
        </div>
        <h2>高校实习管理系统</h2>
        <p class="subtitle">让实习管理更简单、更高效</p>
      </div>

      <el-tabs v-model="activeTab" class="custom-tabs" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="rules" ref="loginRef" size="large" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="full-width submit-btn" :loading="loading" @click="handleLogin">
                立即登录
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" :rules="rules" ref="registerRef" size="large" class="login-form">
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="设置用户名" prefix-icon="User" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="设置密码" prefix-icon="Lock" show-password />
            </el-form-item>
            <el-form-item prop="realName">
              <el-input v-model="registerForm.realName" placeholder="真实姓名" prefix-icon="Postcard" />
            </el-form-item>
            <el-form-item prop="mobile">
              <el-input v-model="registerForm.mobile" placeholder="手机号码" prefix-icon="Iphone" />
            </el-form-item>
            <el-form-item>
              <el-button type="success" class="full-width submit-btn" :loading="loading" @click="handleRegister">
                注册账户
              </el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('login')
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })
const registerForm = reactive({ username: '', password: '', realName: '', mobile: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }]
}

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await request.post('/auth/login', loginForm)
    userStore.setLoginInfo(res)
    ElMessage.success(`欢迎回来，${res.realName}`)
    router.push('/')
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  loading.value = true
  try {
    await request.post('/auth/register', registerForm)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  position: relative;
  overflow: hidden;
}

/* 动态背景球 */
.bg-shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  z-index: 0;
  opacity: 0.6;
  animation: float 10s infinite ease-in-out;
}
.shape-1 {
  width: 400px;
  height: 400px;
  background: #6366f1;
  top: -100px;
  left: -100px;
}
.shape-2 {
  width: 300px;
  height: 300px;
  background: #10b981;
  bottom: -50px;
  right: -50px;
  animation-delay: -5s;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(20px); }
}

/* 磨砂玻璃卡片 */
.login-box {
  width: 90%;
  max-width: 420px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: 24px;
  padding: 40px 30px; /* 移动端适当减小内边距 */
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  z-index: 1;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

@media (max-width: 480px) {
  .login-box {
    padding: 30px 20px;
  }
  .login-header h2 {
    font-size: 20px;
  }
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo-circle {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  color: white;
  font-size: 30px;
  box-shadow: 0 10px 15px -3px rgba(99, 102, 241, 0.4);
}

.login-header h2 {
  margin: 0;
  font-size: 24px;
  color: #1f2937;
  font-weight: 700;
}

.subtitle {
  margin: 8px 0 0;
  color: #6b7280;
  font-size: 14px;
}

.login-form {
  margin-top: 20px;
}

.full-width {
  width: 100%;
}

.submit-btn {
  font-weight: 600;
  letter-spacing: 1px;
  background: linear-gradient(90deg, #6366f1, #4f46e5);
  border: none;
  height: 44px;
  transition: transform 0.2s;
}

.submit-btn:active {
  transform: scale(0.98);
}

/* 覆盖 Tabs 样式 */
:deep(.el-tabs__nav-wrap::after) {
  height: 1px;
  background-color: #e5e7eb;
}
:deep(.el-tabs__active-bar) {
  height: 3px;
  border-radius: 3px;
}
</style>