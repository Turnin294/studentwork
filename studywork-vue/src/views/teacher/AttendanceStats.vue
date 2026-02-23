<template>
  <div class="attendance-stats">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>学生考勤统计</span>
          <el-form :inline="true" :model="queryParams" class="search-form">
            <el-form-item>
              <el-input v-model="queryParams.studentName" placeholder="学生姓名" clearable @keyup.enter="handleSearch" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">搜索</el-button>
              <el-button type="warning" plain icon="Download" @click="handleExport">数据导出</el-button>
            </el-form-item>
          </el-form>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="attendanceDate" label="打卡日期" width="150" />
        <el-table-column prop="attendanceTime" label="打卡时间" width="120" />
        <el-table-column prop="companyName" label="实习单位" min-width="180" show-overflow-tooltip />
        <el-table-column prop="address" label="打卡地点" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          :page-size="queryParams.size"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getTeacherAttendanceList, exportAttendance } from '@/api/attendance'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({
  page: 1,
  size: 10,
  studentName: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTeacherAttendanceList(queryParams)
    tableData.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  try {
    const data = await exportAttendance()
    const blob = new Blob([data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = `考勤统计_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(link.href)
  } catch (error) {
    console.error(error)
    ElMessage.error('导出失败')
  }
}

const handleSearch = () => {
  queryParams.page = 1
  fetchData()
}

const handlePageChange = (val) => {
  queryParams.page = val
  fetchData()
}

onMounted(() => fetchData())
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.search-form {
  margin-bottom: -18px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
