<template>
  <div class="job-management">
    <el-card shadow="never">
      <!-- 搜索 & 操作栏 -->
      <div class="header-actions">
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item>
            <el-input v-model="queryParams.keyword" placeholder="搜索岗位或公司..." clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item>
            <el-select v-model="queryParams.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="招聘中" :value="1" />
              <el-option label="已停止" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </el-form-item>
        </el-form>
        <el-button type="success" icon="Plus" @click="openDialog()">发布岗位</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="jobName" label="岗位名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="companyName" label="公司名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="totalCount" label="名额" width="80" align="center" />
        <el-table-column prop="appliedCount" label="已投" width="80" align="center" />
        <el-table-column prop="deadline" label="截止日期" width="120" sortable />
        <el-table-column prop="createTime" label="发布时间" width="160">
           <template #default="{ row }">
             {{ formatDateTime(row.createTime) }}
           </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '招聘中' : '已停止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除该岗位吗？" @confirm="handleDelete(row)">
               <template #reference>
                 <el-button link type="danger">删除</el-button>
               </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑岗位' : '发布新岗位'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="公司名称" prop="companyName">
          <el-input
            v-model="form.companyName"
            placeholder="请输入公司名称"
            :disabled="isTeacherEditing"
          />
        </el-form-item>
        <el-form-item label="岗位名称" prop="jobName">
          <el-input v-model="form.jobName" placeholder="例如：Java开发实习生" />
        </el-form-item>
        <el-form-item label="招聘名额" prop="totalCount">
          <el-input-number v-model="form.totalCount" :min="1" />
        </el-form-item>
        <el-form-item label="截止日期" prop="deadline">
          <el-date-picker
            v-model="form.deadline"
            type="date"
            placeholder="选择日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="form.id">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">招聘中</el-radio>
            <el-radio :label="0">停止招聘</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="简介要求" prop="intro">
          <el-input
            v-model="form.intro"
            type="textarea"
            :rows="4"
            placeholder="请输入岗位职责和任职要求..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { getJobPage, addJob, updateJob, removeJob } from '@/api/job-manage'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({
  page: 1,
  size: 10,
  keyword: '',
  status: null
})

// 表单相关
const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const originalCompanyName = ref('')
const form = reactive({
  id: undefined,
  companyName: '',
  jobName: '',
  totalCount: 5,
  deadline: '',
  status: 1,
  intro: ''
})
const isTeacherEditing = computed(() => userStore.roleId == 3 && !!form.id)

const rules = {
  companyName: [{ required: true, message: '请输入公司名称', trigger: 'blur' }],
  jobName: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  totalCount: [{ required: true, message: '请输入名额', trigger: 'blur' }],
  deadline: [{ required: true, message: '请选择截止日期', trigger: 'change' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getJobPage(queryParams)
    tableData.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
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

const openDialog = (row = null) => {
  dialogVisible.value = true
  nextTick(() => {
    if (formRef.value) formRef.value.resetFields()
    if (row) {
      // Edit
      Object.assign(form, row)
      originalCompanyName.value = row.companyName || ''
    } else {
      // Add
      originalCompanyName.value = ''
      form.id = undefined
      form.companyName = ''
      form.jobName = ''
      form.totalCount = 5
      form.deadline = ''
      form.status = 1
      form.intro = ''
    }
  })
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        if (form.id) {
          const submitData = {
            ...form,
            companyName: isTeacherEditing.value ? originalCompanyName.value : form.companyName
          }
          await updateJob(form.id, submitData)
          ElMessage.success('修改成功')
        } else {
          await addJob(form)
          ElMessage.success('发布成功')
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

const handleDelete = async (row) => {
  try {
    await removeJob(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const formatDateTime = (str) => str ? str.substring(0, 10) : '-'

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}
.search-form {
  margin-bottom: 0;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
