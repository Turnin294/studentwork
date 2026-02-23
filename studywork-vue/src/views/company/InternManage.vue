<template>
  <div class="intern-manage">
    <el-card shadow="never">
      <template #header>实习生管理</template>
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="studentName" label="学生姓名" width="120" />
        <el-table-column prop="positionName" label="岗位名称" min-width="150" />
        <el-table-column label="实习周期" width="200">
           <template #default="{ row }">
            {{ formatDate(row.startTime) }} ~ {{ formatDate(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="企业评分" width="100" align="center">
          <template #default="{ row }">
            <span v-if="row.companyScore" style="font-weight:bold; color:#f56c6c">{{ row.companyScore }}分</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <!-- 状态 3:实习中 4:已结束 -->
            <div v-if="row.status === 3 || row.status === 4">
               <el-button type="primary" size="small" icon="Edit" @click="openEvaluate(row)">
                 {{ row.companyScore ? '修改评价' : '实习评价' }}
               </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 评分弹窗 -->
    <el-dialog v-model="evalDialogVisible" title="企业实习评价" width="500px">
      <div v-if="currentApply" style="margin-bottom: 20px">
        <p>正在评价：<strong>{{ currentApply.studentName }}</strong></p>
      </div>
      <el-form :model="evalForm" label-width="80px">
        <el-form-item label="评分" required>
          <el-slider v-model="evalForm.score" show-input :min="0" :max="100" />
        </el-form-item>
        <el-form-item label="企业评语">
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
        <el-button type="primary" @click="submitEvaluate">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getAuditList } from '@/api/teacher' // 复用列表接口
import { companyEvaluate } from '@/api/company'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const evalDialogVisible = ref(false)
const currentApply = ref(null)
const evalForm = reactive({
  id: null,
  score: 90,
  teacherComment: '' // 复用DTO字段名，后端会映射到 company_comment
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAuditList()
    // 假设后端返回的数据包含所有申请，前端过滤出通过审核的
    // 或者后端已经过滤了。这里只展示 status >= 3 的（实习中/结束）
    // 为了保险，前端不过滤，全部展示，操作列控制按钮
    tableData.value = res || []
  } finally {
    loading.value = false
  }
}

const openEvaluate = (row) => {
  currentApply.value = row
  evalDialogVisible.value = true
  nextTick(() => {
    evalForm.id = row.id
    evalForm.score = row.companyScore || 90
    evalForm.teacherComment = row.companyComment || ''
  })
}

const submitEvaluate = async () => {
  try {
    await companyEvaluate(evalForm)
    ElMessage.success('评价提交成功')
    evalDialogVisible.value = false
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const formatDate = (str) => str ? str.substring(0, 10) : '-'
const getStatusLabel = (s) => ({ 3: '实习中', 4: '已结束' }[s] || '其他')
const getStatusType = (s) => ({ 3: 'success', 4: 'info' }[s] || 'info')

onMounted(() => fetchData())
</script>
