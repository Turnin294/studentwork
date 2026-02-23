<template>
  <div class="user-profile-container">
    <el-row :gutter="20">
      <!-- 左侧头像信息 -->
      <el-col :xs="24" :sm="8">
        <el-card class="profile-card" shadow="never">
          <div class="user-avatar-section">
            <el-avatar :size="100" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <h3 class="name">{{ profileForm.realName || profileForm.username }}</h3>
            <p class="role">{{ getRoleLabel(userStore.roleId) }}</p>
          </div>
          <el-divider />
          <div class="user-info-section">
            <div class="info-item">
              <el-icon><User /></el-icon>
              <span>{{ profileForm.username }}</span>
            </div>
            <div class="info-item">
              <el-icon><Iphone /></el-icon>
              <span>{{ profileForm.mobile || '暂无手机号' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧表单 -->
      <el-col :xs="24" :sm="16">
        <el-card class="content-card" shadow="never">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="个人资料" name="info">
              <el-form :model="profileForm" label-width="100px" style="max-width: 500px; margin-top: 20px">
                <el-form-item label="真实姓名">
                  <el-input v-model="profileForm.realName" />
                </el-form-item>
                <el-form-item label="手机号码">
                  <el-input v-model="profileForm.mobile" />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="saveLoading" @click="handleUpdateProfile">保存修改</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <el-tab-pane label="修改密码" name="password">
              <el-form :model="pwdForm" :rules="pwdRules" ref="pwdRef" label-width="100px" style="max-width: 500px; margin-top: 20px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认新密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="danger" :loading="pwdLoading" @click="handleUpdatePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getProfile, updateProfile, changePassword } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const saveLoading = ref(false)
const pwdLoading = ref(false)
const pwdRef = ref(null)

const profileForm = reactive({
  username: '',
  realName: '',
  mobile: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }, { min: 6, message: '密码长度至少6位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== pwdForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const fetchProfile = async () => {
  try {
    const res = await getProfile()
    Object.assign(profileForm, res)
  } catch (error) {
    console.error(error)
  }
}

const handleUpdateProfile = async () => {
  saveLoading.value = true
  try {
    await updateProfile(profileForm)
    ElMessage.success('个人资料已更新')
    // 同步更新 Store
    userStore.userInfo.realName = profileForm.realName
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
  } catch (error) {
    console.error(error)
  } finally {
    saveLoading.value = false
  }
}

const handleUpdatePassword = async () => {
  if (!pwdRef.value) return
  await pwdRef.value.validate(async (valid) => {
    if (valid) {
      pwdLoading.value = true
      try {
        await changePassword(pwdForm)
        ElMessage.success('密码修改成功，请重新登录')
        userStore.logout()
        location.reload()
      } catch (error) {
        console.error(error)
      } finally {
        pwdLoading.value = false
      }
    }
  })
}

const getRoleLabel = (id) => {
  return { 1: '管理员', 2: '学生', 3: '老师' }[id] || '用户'
}

onMounted(() => {
  fetchProfile()
})
</script>

<style scoped>
.user-profile-container {
  padding: 20px;
}
.profile-card {
  text-align: center;
}
.user-avatar-section {
  padding: 20px 0;
}
.user-avatar-section .name {
  margin: 15px 0 5px;
  font-size: 20px;
}
.user-avatar-section .role {
  color: #909399;
  font-size: 14px;
}
.user-info-section {
  text-align: left;
  padding: 10px 20px;
}
.info-item {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  color: #606266;
  font-size: 14px;
}
.content-card {
  min-height: 400px;
}
</style>
