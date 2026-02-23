<template>
  <div class="audit-workbench">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>实习审批台</span>
          <el-button type="success" icon="Download" @click="handleExport">导出 Excel</el-button>
        </div>
      </template>

      <!-- 筛选栏 -->
      <div class="filter-container">
        <el-radio-group v-model="filterStatus" @change="handleFilter">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button :label="0">待审核</el-radio-button>
          <el-radio-button :label="1">已通过</el-radio-button>
          <el-radio-button :label="2">已驳回</el-radio-button>
          <el-radio-button :label="3">实习中</el-radio-button>
          <el-radio-button :label="4">已结束</el-radio-button>
        </el-radio-group>
        <el-button type="primary" link style="margin-left: 20px" @click="fetchData">刷新</el-button>
      </div>

      <el-table :data="filteredList" v-loading="loading" style="width: 100%; margin-top: 20px">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="positionName" label="岗位名称" min-width="150" />
        <el-table-column prop="companyName" label="公司" min-width="150" />
        
        <el-table-column label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="实习总成绩" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.totalScore" style="font-weight:bold; color:#f56c6c">{{ row.totalScore }}分</span>
            <span v-else>-</span>
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <!-- 待审核状态显示通过/驳回 -->
            <div v-if="row.status === 0">
              <el-popconfirm title="确认通过该申请吗？" @confirm="handleAudit(row, 1)">
                <template #reference>
                  <el-button type="success" size="small">通过</el-button>
                </template>
              </el-popconfirm>
              
              <el-popconfirm title="确认驳回该申请吗？" @confirm="handleAudit(row, 2)">
                <template #reference>
                  <el-button type="danger" size="small">驳回</el-button>
                </template>
              </el-popconfirm>
            </div>

            <!-- 实习中/已结束状态显示评分 -->
            <div v-else-if="row.status === 1 || row.status === 3 || row.status === 4">
               <el-button type="primary" size="small" icon="Edit" @click="openEvaluate(row)">
                 {{ row.totalScore ? '修改评分' : '实习评分' }}
               </el-button>
            </div>
            
            <span v-else class="text-gray">已处理</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 评分弹窗 -->
    <el-dialog v-model="evalDialogVisible" title="实习评价" width="500px">
      <div v-if="currentApply" style="margin-bottom: 20px">
        <p>正在评价：<strong>{{ currentApply.studentName }}</strong> 的实习表现</p>
        <p>岗位：{{ currentApply.positionName }}</p>
      </div>

      <!-- 学生实习总结展示区 -->
      <div v-loading="summaryLoading" style="margin-bottom: 20px; border: 1px solid #ebeef5; padding: 10px; border-radius: 4px;">
        <div style="font-weight:bold; margin-bottom: 10px;">实习总结：</div>
        <template v-if="studentSummary">
          <div style="white-space: pre-wrap; line-height: 1.6; color: #606266; font-size: 14px; max-height: 150px; overflow-y: auto;">{{ studentSummary.content }}</div>
          <div v-if="studentSummary.fileUrl" style="margin-top: 10px;">
            <el-link :href="studentSummary.fileUrl" target="_blank" type="primary" icon="Link">查看总结附件</el-link>
          </div>
        </template>
        <template v-else>
          <el-alert title="该学生尚未提交实习总结，无法进行评分" type="warning" :closable="false" show-icon />
        </template>
      </div>

      <el-form :model="evalForm" ref="evalFormRef" label-width="80px" :disabled="!studentSummary">
        <el-form-item label="实习分数" required>
          <el-slider v-model="evalForm.score" show-input :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="总结分数" required>
          <el-slider v-model="evalForm.summaryScore" show-input :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="导师评语">
          <el-input 
            v-model="evalForm.teacherComment" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入对该学生的实习评价..." 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evalDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluate" :disabled="!studentSummary">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, nextTick } from 'vue'
import { getAuditList, auditApply, exportApply, evaluateApply, getTeacherSummaryDetail } from '@/api/teacher'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const rawList = ref([])
const filterStatus = ref('') 

// 评分相关
const evalDialogVisible = ref(false)
const currentApply = ref(null)
const studentSummary = ref(null)
const summaryLoading = ref(false)
const evalForm = reactive({
  id: null,
  score: 80,
  summaryScore: 80,
  teacherComment: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAuditList()
    rawList.value = res || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const filteredList = computed(() => {
  if (filterStatus.value === '') {
    return rawList.value
  }
  return rawList.value.filter(item => item.status === filterStatus.value)
})

const handleFilter = () => {}

const handleAudit = async (row, status) => {
  try {
    await auditApply({ id: row.id, status })
    ElMessage.success(status === 1 ? '已通过' : '已驳回')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const handleExport = async () => {
  try {
    const blob = await exportApply()
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = `实习申请表_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(link.href)
  } catch (error) {
    ElMessage.error('导出失败')
  }
}

const openEvaluate = async (row) => {
  currentApply.value = row
  studentSummary.value = null
  summaryLoading.value = true
  evalDialogVisible.value = true
  
  try {
    const res = await getTeacherSummaryDetail(row.id)
    studentSummary.value = res // Backend returns null if no summary
  } catch (error) {
    console.error('获取实习总结失败', error)
  } finally {
    summaryLoading.value = false
  }

  nextTick(() => {
    evalForm.id = row.id
    evalForm.score = row.score || 80
    evalForm.summaryScore = row.summaryScore || 80
    evalForm.teacherComment = row.teacherComment || ''
  })
}

const submitEvaluate = async () => {
  try {
    await evaluateApply(evalForm)
    ElMessage.success('评价提交成功')
    evalDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : '-'

const getStatusLabel = (status) => {
  const map = { 0: '待审核', 1: '审批通过', 2: '已驳回', 3: '实习中', 4: '已结束' }
  return map[status] || '未知'
}
const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger', 3: 'warning', 4: '' }
  return map[status] || ''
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
.filter-container {
  margin-bottom: 10px;
}
.text-gray {
  color: #909399;
  font-size: 12px;
}
</style>