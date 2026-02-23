<template>
  <div class="my-leaves">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>请假申请</span>
          <el-button type="warning" icon="Plus" @click="openDialog()">请假申请</el-button>
        </div>
      </template>

      <el-table :data="leaveList" v-loading="loading" style="width: 100%">
        <el-table-column label="请假项目" min-width="150" show-overflow-tooltip>
           <template #default="{ row }">
             {{ getProjectDisplayName(row.applyId) }}
           </template>
        </el-table-column>
        <el-table-column label="请假时间" width="220">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }} <br/>至 {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="days" label="天数" width="80" align="center" />
        <el-table-column prop="reason" label="请假理由" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditReason" label="审核意见" show-overflow-tooltip />
      </el-table>
    </el-card>

    <!-- 申请弹窗 -->
    <el-dialog v-model="dialogVisible" title="提交请假申请" width="500px">
      <el-form :model="form" ref="formRef" label-width="80px">
        <el-form-item label="项目" required>
          <el-select v-model="form.applyId" placeholder="选择实习项目" style="width: 100%">
            <el-option 
              v-for="item in activeApplies" 
              :key="item.id" 
              :label="item.companyName" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="时间" required>
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="handleDateChange"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="天数">
          <el-input-number v-model="form.days" :min="1" />
          <span style="margin-left: 10px; color: #909399">天</span>
        </el-form-item>
        <el-form-item label="理由" required>
          <el-input v-model="form.reason" type="textarea" :rows="3" placeholder="请输入请假事由" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyLeaves, submitLeave } from '@/api/leave'
import { getApplyHistory } from '@/api/student'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const leaveList = ref([])
const activeApplies = ref([]) // 供打卡选择
const allAppliesMap = ref({}) // 供列表回显项目名
const dialogVisible = ref(false)
const dateRange = ref([])

const form = reactive({
  applyId: null,
  startTime: '',
  endTime: '',
  days: 1,
  reason: '',
  type: 1 
})

const fetchData = async () => {
  loading.value = true
  try {
    // 1. 获取所有申请历史
    const applies = await getApplyHistory()
    const allList = applies.records || applies || []
    allList.forEach(item => {
      allAppliesMap.value[item.id] = `${item.companyName} (${item.jobName || item.positionName})`
    })

    // 2. 过滤出正在实习的项目供申请使用
    activeApplies.value = allList.filter(a => a.status === 3)

    // 3. 获取请假记录
    const res = await getMyLeaves({ page: 1, size: 20 })
    leaveList.value = res.records || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  if (activeApplies.value.length === 0) {
    ElMessage.warning('您当前没有进行中的实习项目，无法请假')
    return
  }
  form.applyId = activeApplies.value[0].id
  form.startTime = ''
  form.endTime = ''
  form.days = 1
  form.reason = ''
  dateRange.value = []
  dialogVisible.value = true
}

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    form.startTime = val[0]
    form.endTime = val[1]
    const start = new Date(val[0]); const end = new Date(val[1])
    const diffDays = Math.ceil(Math.abs(end - start) / (1000 * 60 * 60 * 24))
    form.days = diffDays || 1
  }
}

const getProjectDisplayName = (id) => {
  return allAppliesMap.value[id] || '未知项目'
}

const handleSubmit = async () => {
  if (!form.reason || !form.startTime) {
    ElMessage.warning('请填写完整信息')
    return
  }
  try {
    await submitLeave(form)
    ElMessage.success('提交成功')
    dialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : '-'
const getStatusLabel = (s) => ({ 0: '待审核', 1: '通过', 2: '驳回' }[s])
const getStatusType = (s) => ({ 0: 'info', 1: 'success', 2: 'danger' }[s])

onMounted(() => fetchData())
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; }
</style>
