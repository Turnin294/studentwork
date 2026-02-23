<template>
  <div class="agreement-confirm">
    <el-card shadow="never">
      <template #header>三方协议确认</template>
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
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <div v-if="row.status === 0">
              <el-popconfirm title="确认签署该协议吗？确认后将提交至学校审核。" @confirm="handleConfirm(row)">
                <template #reference>
                  <el-button type="primary" size="small">确认签署</el-button>
                </template>
              </el-popconfirm>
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
import { getAgreementList } from '@/api/agreement'
import { confirmAgreement } from '@/api/company'
import { ElMessage } from 'element-plus'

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

const handleConfirm = async (row) => {
  try {
    await confirmAgreement(row.id)
    ElMessage.success('已确认签署')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const getStatusLabel = (s) => ({ 0: '待确认', 1: '待学校审核', 2: '已通过', 3: '已驳回' }[s])
const getStatusType = (s) => ({ 0: 'warning', 1: 'primary', 2: 'success', 3: 'danger' }[s])
const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : '-'

onMounted(() => fetchData())
</script>

<style scoped>
.text-gray {
  color: #909399;
  font-size: 12px;
}
</style>
