<template>
  <div class="leave-audit">
    <el-card shadow="never">
      <template #header>请假审批</template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="studentName" label="学生" width="120" />
        <el-table-column label="请假时间" width="220">
          <template #default="{ row }">
            {{ row.startTime }} <br/>至 {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="理由" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleAudit(row, 1)">通过</el-button>
            <el-button type="danger" size="small" @click="handleAudit(row, 2)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getPendingLeaves, auditLeave } from '@/api/leave'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getPendingLeaves({ page: 1, size: 20 })
    tableData.value = res.records || []
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row, status) => {
  if (status === 2) {
    // 驳回需要理由
    const { value } = await ElMessageBox.prompt('请输入驳回理由', '提示')
    await submitAudit(row.id, status, value)
  } else {
    await submitAudit(row.id, status, '同意')
  }
}

const submitAudit = async (id, status, reason) => {
  try {
    await auditLeave({ leaveId: id, status, reason })
    ElMessage.success('操作成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => fetchData())
</script>
