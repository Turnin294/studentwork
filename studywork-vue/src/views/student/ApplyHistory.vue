<template>
  <div class="apply-history">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的申请记录</span>
          <div>
            <el-button type="success" icon="Plus" @click="openDialog()">自主申报实习</el-button>
            <el-button type="primary" size="small" @click="fetchHistory">刷新</el-button>
          </div>
        </div>
      </template>

      <!-- 顶部提示：引导开启实习 -->
      <el-alert
        v-if="hasPendingStart"
        title="您有已通过的申请尚未开启实习"
        type="warning"
        description="请前往“我的周报”提交第一篇周报，系统将自动为您切换至“实习中”状态并开启考勤功能。"
        show-icon
        closable
        style="margin-bottom: 20px"
      >
        <template #default>
          <el-button type="warning" link @click="$router.push('/reports')" style="margin-left: 10px; font-weight: bold">去写周报 >></el-button>
        </template>
      </el-alert>

      <el-table :data="historyList" v-loading="loading" style="width: 100%">
        <el-table-column prop="jobName" label="岗位名称" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            {{ row.jobName || row.positionName }}
          </template>
        </el-table-column>
        <el-table-column prop="companyName" label="实习企业" min-width="150" show-overflow-tooltip />
        <el-table-column prop="status" label="当前状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="viewDetail(row)">详情</el-button>
            
            <!-- 已通过但未开启实习 (Status=1) -->
            <el-button v-if="row.status === 1" link type="success" @click="$router.push('/reports')" style="font-weight: bold">
              开启实习
            </el-button>

            <!-- 实习中/已结束 (Status=3/4)，撰写/查看最终总结 -->
            <el-button v-if="row.status === 3 || row.status === 4" link type="success" @click="openSummaryDialog(row)" style="font-weight: bold">
              {{ row.status === 3 ? '撰写总结' : '查看总结' }}
            </el-button>

            <!-- 仅待审核状态可操作 -->
            <template v-if="row.status === 0">
              <el-button link type="warning" @click="openDialog(row)">编辑</el-button>
              <el-popconfirm title="确定撤销该申请吗？" @confirm="handleWithdraw(row.id)">
                <template #reference>
                  <el-button link type="danger">撤销</el-button>
                </template>
              </el-popconfirm>
            </template>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 申报/编辑弹窗 -->
    <el-dialog v-model="formDialogVisible" :title="form.id ? '修改申请' : '自主申报实习'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="实习单位" prop="companyName">
          <el-input v-model="form.companyName" placeholder="请输入公司全称" />
        </el-form-item>
        <el-form-item label="实习岗位" prop="positionName">
          <el-input v-model="form.positionName" placeholder="例如：Java开发实习生" />
        </el-form-item>
        <el-form-item label="实习时间" required>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
            @change="handleDateChange"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="企业联系人">
          <el-input v-model="form.contactPerson" placeholder="选填" />
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="form.contactPhone" placeholder="选填" />
        </el-form-item>
        <el-form-item label="申请理由" prop="applyReason">
          <el-input v-model="form.applyReason" type="textarea" :rows="3" placeholder="请简述申请理由..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 实习总结弹窗 -->
    <el-dialog v-model="summaryDialogVisible" title="实习总结" width="600px">
      <div v-loading="summaryLoading">
        <el-alert
          v-if="summaryForm.id"
          title="您已提交过实习总结，内容不可修改"
          type="success"
          show-icon
          :closable="false"
          style="margin-bottom: 20px"
        />
        <el-form :model="summaryForm" label-width="80px">
          <el-form-item label="总结正文" required>
            <el-input 
              v-model="summaryForm.content" 
              type="textarea" 
              :rows="8" 
              placeholder="请输入实习总结..." 
              :readonly="!!summaryForm.id"
            />
          </el-form-item>
          <el-form-item label="附件链接">
            <el-input 
              v-model="summaryForm.fileUrl" 
              placeholder="请输入附件网络链接（选填）" 
              :readonly="!!summaryForm.id"
            >
              <template #append v-if="summaryForm.fileUrl">
                <el-link :href="summaryForm.fileUrl" target="_blank" type="primary" :underline="false">前往</el-link>
              </template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="summaryDialogVisible = false">{{ summaryForm.id ? '关闭' : '取消' }}</el-button>
        <el-button v-if="!summaryForm.id" type="primary" :loading="submitLoading" @click="handleSummarySubmit">提交总结</el-button>
      </template>
    </el-dialog>

    <!-- 详情抽屉 -->
    <el-drawer v-model="drawerVisible" title="申请详情" size="450px">
      <div v-if="currentDetail" class="detail-container">
        <el-steps :active="getStepActive(currentDetail.status)" finish-status="success" direction="vertical" style="min-height: 400px; padding-bottom: 20px;">
          <el-step title="提交申请" :description="formatDateTime(currentDetail.createTime)" />
          
          <el-step title="导师审核" :description="currentDetail.status === 0 ? '等待审核' : (currentDetail.status === 2 ? '已驳回' : '已通过')" />
          
          <el-step title="开启实习" :description="currentDetail.status === 1 ? '请提交第一篇周报以开启实习' : (currentDetail.status >= 3 ? '已进入实习阶段' : '')" />
          
          <el-step title="实习评价">
            <template #description>
              <div v-if="currentDetail.status === 4" style="line-height: 1.8; margin-top: 5px;">
                <div>企业评分：{{ currentDetail.companyScore != null ? currentDetail.companyScore : '-' }} 分 <span v-if="currentDetail.companyComment">({{ currentDetail.companyComment }})</span></div>
                <div>导师评分：{{ currentDetail.score != null ? currentDetail.score : '-' }} 分 <span v-if="currentDetail.teacherComment">({{ currentDetail.teacherComment }})</span></div>
                <div>总结报告：{{ currentDetail.summaryScore != null ? currentDetail.summaryScore : '-' }} 分</div>
                
                <div v-if="currentDetail.companyScore != null && currentDetail.score != null && currentDetail.summaryScore != null" style="color: #f56c6c; font-weight: bold; margin-top: 5px;">
                  实习总分：{{ currentDetail.totalScore }} 分
                </div>
                <div v-else style="color: #e6a23c; margin-top: 5px; font-size: 13px;">
                  * 评分尚未完成，暂无法计算总分
                </div>
              </div>
              <div v-else-if="currentDetail.status === 3">
                等待期末评定
              </div>
            </template>
          </el-step>
        </el-steps>
        
        <el-divider />
        
        <div class="info-list">
          <h3>基本信息</h3>
          <p><strong>单位：</strong>{{ currentDetail.companyName }}</p>
          <p><strong>岗位：</strong>{{ currentDetail.jobName || currentDetail.positionName }}</p>
          <p><strong>时间：</strong>{{ formatDate(currentDetail.startTime) }} 至 {{ formatDate(currentDetail.endTime) }}</p>
          <p><strong>理由：</strong>{{ currentDetail.applyReason }}</p>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getApplyHistory, submitSelfApply, updateApply, withdrawApply, submitStudentSummary, getStudentSummaryDetail } from '@/api/student'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const historyList = ref([])
const drawerVisible = ref(false)
const formDialogVisible = ref(false)
const submitLoading = ref(false)
const currentDetail = ref(null)
const summaryDialogVisible = ref(false)
const summaryLoading = ref(false)

// 表单数据定义 (之前缺失的部分)
const formRef = ref(null)
const dateRange = ref([])
const form = reactive({
  id: undefined,
  companyName: '',
  positionName: '',
  startTime: '',
  endTime: '',
  contactPerson: '',
  contactPhone: '',
  applyReason: ''
})

const rules = {
  companyName: [{ required: true, message: '请输入单位名称', trigger: 'blur' }],
  positionName: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  applyReason: [{ required: true, message: '请输入申请理由', trigger: 'blur' }]
}

const summaryForm = reactive({
  id: null, // 非空代表已提交，用于回显判断
  applyId: null,
  content: '',
  fileUrl: ''
})

// 计算属性：是否存在待开启的实习
const hasPendingStart = computed(() => {
  return historyList.value.some(item => item.status === 1)
})

const fetchHistory = async () => {
  loading.value = true
  try {
    const res = await getApplyHistory()
    historyList.value = res.records || res || []
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  currentDetail.value = row
  drawerVisible.value = true
}

const openDialog = (row = null) => {
  formDialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.resetFields()
    if (row) {
      form.id = row.id
      form.companyName = row.companyName
      form.positionName = row.jobName || row.positionName
      form.contactPerson = row.contactPerson
      form.contactPhone = row.contactPhone
      form.applyReason = row.applyReason
      form.startTime = row.startTime
      form.endTime = row.endTime
      dateRange.value = row.startTime ? [row.startTime, row.endTime] : []
    } else {
      form.id = undefined
      form.companyName = ''
      form.positionName = ''
      form.contactPerson = ''
      form.contactPhone = ''
      form.applyReason = ''
      form.startTime = ''
      form.endTime = ''
      dateRange.value = []
    }
  })
}

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    form.startTime = val[0]; form.endTime = val[1]
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!form.startTime) {
        ElMessage.warning('请选择实习时间范围')
        return
      }
      submitLoading.value = true
      try {
        if (form.id) await updateApply(form.id, form)
        else await submitSelfApply(form)
        ElMessage.success('操作成功')
        formDialogVisible.value = false
        fetchHistory()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleWithdraw = async (id) => {
  try {
    await withdrawApply(id)
    ElMessage.success('撤销成功')
    fetchHistory()
  } catch (error) {
    console.error(error)
  }
}

const openSummaryDialog = async (row) => {
  summaryForm.applyId = row.id
  summaryForm.id = null
  summaryForm.content = ''
  summaryForm.fileUrl = ''
  
  summaryDialogVisible.value = true
  summaryLoading.value = true
  
  try {
    const res = await getStudentSummaryDetail(row.id)
    if (res && res.content) {
      // 存在已提交的总结，回显
      summaryForm.id = res.id
      summaryForm.content = res.content
      summaryForm.fileUrl = res.fileUrl || ''
    }
  } catch (error) {
    console.error('获取总结失败', error)
  } finally {
    summaryLoading.value = false
  }
}

const handleSummarySubmit = async () => {
  if (!summaryForm.content.trim()) {
    ElMessage.warning('请输入实习总结正文')
    return
  }
  
  submitLoading.value = true
  try {
    await submitStudentSummary({
      applyId: summaryForm.applyId,
      content: summaryForm.content,
      fileUrl: summaryForm.fileUrl || null
    })
    ElMessage.success('实习总结提交成功')
    summaryDialogVisible.value = false
    // 刷新列表以防后端把状态给升成了待打分之类的
    fetchHistory()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

const getStatusLabel = (s) => ({ 0: '待审核', 1: '审批通过', 2: '已驳回', 3: '实习中', 4: '已结束' }[s])
const getStatusType = (s) => ({ 0: 'info', 1: 'warning', 2: 'danger', 3: 'success', 4: '' }[s])

const getStepActive = (status) => {
  if (status === 0) return 1
  if (status === 1) return 2 
  if (status === 3) return 3
  if (status === 4) return 4
  return 1
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : '-'
const formatDate = (str) => str ? str.split('T')[0] : '-'

onMounted(() => fetchHistory())
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.detail-container { padding: 0 10px; }
.info-list p { margin: 10px 0; font-size: 14px; color: #606266; }
</style>