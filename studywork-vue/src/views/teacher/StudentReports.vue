<template>
  <div class="student-reports">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>学生周报查阅</span>
          <div class="header-btns">
            <el-button type="danger" plain icon="Bell" @click="handleRemind">一键催缴</el-button>
            <el-button type="warning" plain icon="Download" @click="handleExport">导出数据</el-button>
            <el-button type="primary" link @click="fetchData">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="reportList" v-loading="loading" style="width: 100%">
        <el-table-column prop="studentName" label="学生" width="120" />
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column label="所属项目" min-width="200" show-overflow-tooltip>
           <template #default="{ row }">
             <span v-if="row.companyName && row.positionName">
               {{ row.companyName }} - {{ row.positionName }}
             </span>
             <span v-else>-</span>
           </template>
        </el-table-column>
        <el-table-column label="周期" width="200">
          <template #default="{ row }">
            {{ row.startDate }} ~ {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column label="附件" width="80" align="center">
          <template #default="{ row }">
             <el-icon v-if="row.fileUrl" color="#409EFF"><Paperclip /></el-icon>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="周报详情" width="700px">
      <div v-if="currentReport" class="report-detail">
        <h2 class="title">{{ currentReport.title }}</h2>
        <div class="meta">
          <span>学生：{{ currentReport.studentName }}</span>
          <span>周期：{{ currentReport.startDate }} ~ {{ currentReport.endDate }}</span>
        </div>
        
        <el-divider />
        
        <div class="content">
          {{ currentReport.content }}
        </div>

        <!-- 附件区域 -->
        <div class="attachment" v-if="currentReport.fileUrl">
          <el-divider content-position="left">附件</el-divider>
          <div class="file-box">
            <!-- 如果是图片，直接显示 -->
            <el-image 
              v-if="isImage(currentReport.fileUrl)" 
              :src="currentReport.fileUrl" 
              :preview-src-list="[currentReport.fileUrl]"
              fit="contain"
              style="max-height: 200px"
            />
            <!-- 其他文件显示下载链接 -->
            <div v-else>
              <el-icon><Document /></el-icon>
              <el-link :href="currentReport.fileUrl" target="_blank" type="primary" style="margin-left: 5px; font-size: 16px;">
                点击下载附件
              </el-link>
            </div>
          </div>
        </div>

      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getTeacherReports, exportTeacherReports, remindReports } from '@/api/report'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const reportList = ref([])
const detailVisible = ref(false)
const currentReport = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTeacherReports()
    reportList.value = res || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  try {
    const data = await exportTeacherReports()
    const blob = new Blob([data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = `学生周报列表_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(link.href)
  } catch (error) {
    console.error(error)
    ElMessage.error('导出失败')
  }
}

const handleRemind = () => {
  ElMessageBox.confirm('确定要通过站内信通知所有正在实习的学生提交周报吗？', '系统提示', {
    confirmButtonText: '一键催收',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await remindReports()
      ElMessage.success('催更通知已下发')
    } catch (error) {
      ElMessage.error('下发失败')
    }
  }).catch(() => {})
}

const viewDetail = (row) => {
  currentReport.value = row
  detailVisible.value = true
}

const isImage = (url) => {
  if (!url) return false
  const ext = url.substring(url.lastIndexOf('.') + 1).toLowerCase()
  return ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp'].includes(ext)
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-btns {
  display: flex;
  gap: 10px;
  align-items: center;
}
.report-detail .title {
  text-align: center;
  margin-bottom: 10px;
}
.report-detail .meta {
  text-align: center;
  color: #909399;
  font-size: 14px;
}
.report-detail .meta span {
  margin: 0 10px;
}
.report-detail .content {
  line-height: 1.8;
  white-space: pre-wrap;
  color: #303133;
  min-height: 100px;
}
.file-box {
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  text-align: center;
}
</style>