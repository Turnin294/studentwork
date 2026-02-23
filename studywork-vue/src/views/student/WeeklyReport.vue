<template>
  <div class="weekly-report">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的周报</span>
          <div class="header-btns">
            <el-button type="warning" plain icon="Download" @click="handleExport">导出数据</el-button>
            <el-button type="primary" icon="Plus" @click="openDialog()">写周报</el-button>
          </div>
        </div>
      </template>

      <el-table :data="reportList" v-loading="loading" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
        <el-table-column label="周日期范围" width="220">
          <template #default="{ row }">
            {{ row.startDate }} 至 {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="附件" width="100" align="center">
          <template #default="{ row }">
            <el-link v-if="row.fileUrl" type="primary" :href="row.fileUrl" target="_blank" :underline="false">
              <el-icon><Paperclip /></el-icon>
            </el-link>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除这篇周报吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 提交/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '修改周报' : '提交周报'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="实习项目" prop="applyId">
          <el-select v-model="form.applyId" placeholder="请选择关联的实习项目" style="width: 100%" :disabled="!!form.id">
            <el-option 
              v-for="item in activeApplies" 
              :key="item.id" 
              :label="`${item.companyName} - ${item.jobName || item.positionName}`" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="周报标题" prop="title">
          <el-input v-model="form.title" placeholder="例如：第1周实习周报" />
        </el-form-item>
        <el-form-item label="周日期范围" required>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="周报内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="10"
            placeholder="请详细描述本周的工作内容、遇到的问题及解决方法..."
          />
        </el-form-item>
        
        <el-form-item label="附件上传">
          <el-upload
            action="#" 
            :http-request="customUpload"
            :show-file-list="false"
            :limit="1"
          >
            <el-button type="primary" plain size="small" :loading="uploadLoading">点击上传文件</el-button>
            <template #tip>
              <div class="el-upload__tip" v-if="form.fileUrl">
                已上传：
                <el-link type="success" :href="form.fileUrl" target="_blank">{{ getFileName(form.fileUrl) }}</el-link>
                <el-icon class="del-icon" @click.stop="form.fileUrl = ''" style="cursor:pointer; margin-left:5px; vertical-align:middle"><Close /></el-icon>
              </div>
            </template>
          </el-upload>
        </el-form-item>

      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getMyReports, submitReport, updateReport, deleteReport, exportMyReports } from '@/api/report'
import { getApplyHistory } from '@/api/student'
import { uploadFile } from '@/api/common'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const reportList = ref([])
const activeApplies = ref([]) 

const dialogVisible = ref(false)
const submitLoading = ref(false)
const uploadLoading = ref(false)
const formRef = ref(null)
const dateRange = ref([])

const form = reactive({
  id: undefined,
  applyId: null,
  title: '',
  content: '',
  fileUrl: '',
  startDate: '',
  endDate: ''
})

// 导出功能
const handleExport = async () => {
  try {
    const data = await exportMyReports()
    const blob = new Blob([data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = `我的周报_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(link.href)
  } catch (error) {
    console.error(error)
    ElMessage.error('导出失败')
  }
}

const rules = {
  applyId: [{ required: true, message: '请选择实习项目', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入周报内容', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyReports()
    reportList.value = res || []
    
    // 获取申请记录 (1:审批通过, 3:实习中)
    const applies = await getApplyHistory()
    activeApplies.value = (applies.records || applies || []).filter(a => a.status === 1 || a.status === 3)
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  dialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.resetFields()
    if (row) {
      Object.assign(form, row)
      dateRange.value = [row.startDate, row.endDate]
    } else {
      form.id = undefined
      form.applyId = activeApplies.value.length > 0 ? activeApplies.value[0].id : null
      form.title = ''
      form.content = ''
      form.fileUrl = ''
      form.startDate = ''
      form.endDate = ''
      dateRange.value = []
    }
  })
}

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    form.startDate = val[0]
    form.endDate = val[1]
  } else {
    form.startDate = ''
    form.endDate = ''
  }
}

const customUpload = async (options) => {
  const { file } = options
  const formData = new FormData()
  formData.append('file', file)
  
  uploadLoading.value = true
  try {
    const res = await uploadFile(formData)
    // 后端直接返回 String URL (假设)
    form.fileUrl = res
    ElMessage.success('上传成功')
  } catch (error) {
    console.error(error)
    ElMessage.error('上传失败')
  } finally {
    uploadLoading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!form.startDate) {
        ElMessage.warning('请选择日期范围')
        return
      }
      submitLoading.value = true
      try {
        if (form.id) {
          await updateReport(form.id, form)
          ElMessage.success('修改成功')
        } else {
          await submitReport(form)
          ElMessage.success('提交成功')
        }
        dialogVisible.value = false
        fetchData()
      } catch (error) {
        console.error(error)
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleDelete = async (id) => {
  try {
    await deleteReport(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : '-'

const getFileName = (url) => {
  if (!url) return ''
  return url.substring(url.lastIndexOf('/') + 1)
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
.del-icon:hover {
  color: #f56c6c;
}
</style>