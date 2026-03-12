<template>
  <div class="score-weight-config">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>成绩权重配置</span>
          <el-text type="info" size="small">配置教师、企业、总结三项成绩的权重比例（总和必须为100%）</el-text>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-width="140px"
        style="max-width: 600px"
        v-loading="loading"
      >
        <el-form-item label="教师评分权重" prop="teacherWeight">
          <el-slider
            v-model="formData.teacherWeight"
            :min="0"
            :max="100"
            :step="1"
            show-input
            :show-input-controls="false"
            @change="handleWeightChange"
          />
          <el-text type="info" size="small">当前权重：{{ formData.teacherWeight }}%</el-text>
        </el-form-item>

        <el-form-item label="企业评分权重" prop="companyWeight">
          <el-slider
            v-model="formData.companyWeight"
            :min="0"
            :max="100"
            :step="1"
            show-input
            :show-input-controls="false"
            @change="handleWeightChange"
          />
          <el-text type="info" size="small">当前权重：{{ formData.companyWeight }}%</el-text>
        </el-form-item>

        <el-form-item label="实习总结权重" prop="summaryWeight">
          <el-slider
            v-model="formData.summaryWeight"
            :min="0"
            :max="100"
            :step="1"
            show-input
            :show-input-controls="false"
            @change="handleWeightChange"
          />
          <el-text type="info" size="small">当前权重：{{ formData.summaryWeight }}%</el-text>
        </el-form-item>

        <el-form-item label="权重总和">
          <el-tag :type="totalWeight === 100 ? 'success' : 'danger'" size="large">
            {{ totalWeight }}%
          </el-tag>
          <el-text v-if="totalWeight !== 100" type="danger" size="small" style="margin-left: 10px">
            权重总和必须等于100%
          </el-text>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :disabled="totalWeight !== 100">
            保存配置
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-divider />

      <el-alert
        title="配置说明"
        type="info"
        :closable="false"
        show-icon
      >
        <template #default>
          <ul style="margin: 0; padding-left: 20px">
            <li>学生的综合成绩 = 教师评分 × 教师权重 + 企业评分 × 企业权重 + 总结评分 × 总结权重</li>
            <li>三项权重总和必须等于100%</li>
            <li>修改后立即生效，影响所有学生的成绩计算</li>
            <li>建议权重范围：教师20-40%，企业30-50%，总结20-40%</li>
          </ul>
        </template>
      </el-alert>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const formRef = ref(null)

// 表单数据（百分比形式，0-100）
const formData = reactive({
  teacherWeight: 30,
  companyWeight: 40,
  summaryWeight: 30
})

// 原始数据备份
const originalData = reactive({
  teacherWeight: 30,
  companyWeight: 40,
  summaryWeight: 30
})

// 计算权重总和
const totalWeight = computed(() => {
  return formData.teacherWeight + formData.companyWeight + formData.summaryWeight
})

// 表单验证规则
const rules = {
  teacherWeight: [
    { required: true, message: '请设置教师权重', trigger: 'blur' },
    { type: 'number', min: 0, max: 100, message: '权重范围0-100', trigger: 'blur' }
  ],
  companyWeight: [
    { required: true, message: '请设置企业权重', trigger: 'blur' },
    { type: 'number', min: 0, max: 100, message: '权重范围0-100', trigger: 'blur' }
  ],
  summaryWeight: [
    { required: true, message: '请设置总结权重', trigger: 'blur' },
    { type: 'number', min: 0, max: 100, message: '权重范围0-100', trigger: 'blur' }
  ]
}

// 获取当前权重配置
const fetchConfig = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/config/score-weight')
    if (res.code === 200) {
      // 后端返回的是小数（0-1），转换为百分比（0-100）
      formData.teacherWeight = Math.round(res.data.teacherWeight * 100)
      formData.companyWeight = Math.round(res.data.companyWeight * 100)
      formData.summaryWeight = Math.round(res.data.summaryWeight * 100)

      // 备份原始数据
      originalData.teacherWeight = formData.teacherWeight
      originalData.companyWeight = formData.companyWeight
      originalData.summaryWeight = formData.summaryWeight
    }
  } catch (error) {
    ElMessage.error('获取配置失败')
  } finally {
    loading.value = false
  }
}

// 权重变化时自动调整
const handleWeightChange = () => {
  // 可以在这里添加自动调整逻辑，比如自动平衡其他权重
}

// 提交配置
const handleSubmit = async () => {
  if (totalWeight.value !== 100) {
    ElMessage.warning('权重总和必须等于100%')
    return
  }

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      // 转换为小数（0-1）发送给后端
      const data = {
        teacherWeight: formData.teacherWeight / 100,
        companyWeight: formData.companyWeight / 100,
        summaryWeight: formData.summaryWeight / 100
      }

      const res = await request.post('/admin/config/score-weight', data)
      if (res.code === 200) {
        ElMessage.success('权重配置保存成功')
        // 更新备份数据
        originalData.teacherWeight = formData.teacherWeight
        originalData.companyWeight = formData.companyWeight
        originalData.summaryWeight = formData.summaryWeight
      }
    } catch (error) {
      ElMessage.error(error.message || '保存失败')
    } finally {
      loading.value = false
    }
  })
}

// 重置为原始值
const handleReset = () => {
  formData.teacherWeight = originalData.teacherWeight
  formData.companyWeight = originalData.companyWeight
  formData.summaryWeight = originalData.summaryWeight
}

onMounted(() => {
  fetchConfig()
})
</script>

<style scoped>
.score-weight-config {
  padding: 20px;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

:deep(.el-slider__input) {
  width: 80px;
}

:deep(.el-form-item__content) {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
</style>
