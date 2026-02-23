<template>
  <div class="agreement-audit">
    <el-card shadow="never">
      <template #header>协议审核</template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column label="协议文件" min-width="200">
          <template #default="{ row }">
            <el-link :href="row.fileUrl" target="_blank" type="primary">
              <el-icon><Document /></el-icon> 查看协议文件
            </el-link>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div v-if="row.status === 1">
              <el-button type="success" size="small" @click="handleAudit(row, 2)">通过</el-button>
              <el-button type="danger" size="small" @click="handleAudit(row, 3)">驳回</el-button>
            </div>
            <span v-else class="text-gray">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAgreementList, auditAgreement } from '@/api/agreement'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAgreementList()
    tableData.value = res || []
  } finally {
    loading.value = false
  }
}

const handleAudit = async (row, status) => {
  if (status === 3) {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '提示')
    await submitAudit(row.id, status, value)
  } else {
    await submitAudit(row.id, status, '同意')
  }
}

const submitAudit = async (id, status, remark) => {
  try {
    await auditAgreement({ id, status, remark })
    ElMessage.success('操作成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const getStatusLabel = (s) => ({ 1: '待审核', 2: '已通过', 3: '已驳回' }[s])
const getStatusType = (s) => ({ 1: 'warning', 2: 'success', 3: 'danger' }[s])
const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : ''

onMounted(() => fetchData())
</script>

<style scoped>
.text-gray {
  color: #909399;
  font-size: 12px;
}
</style>
