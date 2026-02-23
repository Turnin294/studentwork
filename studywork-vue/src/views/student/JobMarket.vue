<template>
  <div class="job-market">
    <!-- 顶部搜索栏 -->
    <el-card class="search-bar" shadow="never">
      <el-form :inline="true" :model="queryParams" @submit.prevent>
        <el-form-item>
          <el-input
            v-model="queryParams.keyword"
            placeholder="搜索岗位名称..."
            prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" :loading="loading">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 岗位列表 -->
    <div class="job-list" v-loading="loading">
      <el-empty v-if="!loading && jobList.length === 0" description="暂无招聘岗位" />
      
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="job in jobList" :key="job.id" class="job-col">
          <el-card class="job-card" shadow="hover">
            <div class="job-header">
              <h3 class="job-title" :title="job.jobName">{{ job.jobName }}</h3>
            </div>
            
            <div class="job-company">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ job.companyName }}</span>
            </div>

            <div class="job-tags">
              <el-tag size="small" effect="plain" class="tag" v-if="job.totalCount">招 {{ job.totalCount }} 人</el-tag>
              <el-tag size="small" effect="plain" type="warning" class="tag" v-if="job.deadline">截止: {{ formatDate(job.deadline) }}</el-tag>
            </div>

            <div class="job-desc" :title="job.intro">
              {{ job.intro || '暂无详细描述...' }}
            </div>

            <div class="job-footer">
              <span class="pub-time">{{ formatDate(job.createTime) }}</span>
              <el-button type="primary" size="small" round @click="openApplyDialog(job)">立即投递</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 分页 -->
      <div class="pagination-container" v-if="total > 0">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="queryParams.size"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 申请弹窗 -->
    <el-dialog v-model="dialogVisible" title="申请岗位" width="500px">
      <div v-if="currentJob">
        <p style="margin-bottom: 20px">您正在申请：<strong>{{ currentJob.jobName }}</strong> - {{ currentJob.companyName }}</p>
        
        <el-form :model="applyForm" label-width="100px">
          <el-form-item label="计划时间">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD HH:mm:ss"
              @change="handleDateChange"
            />
          </el-form-item>
          <el-form-item label="企业联系人">
            <el-input v-model="applyForm.contactPerson" placeholder="选填" />
          </el-form-item>
           <el-form-item label="联系电话">
            <el-input v-model="applyForm.contactPhone" placeholder="选填" />
          </el-form-item>
          <el-form-item label="申请理由" required>
            <el-input
              v-model="applyForm.applyReason"
              type="textarea"
              :rows="3"
              placeholder="请输入申请理由..."
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleApply">确认投递</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getJobList, applyJob } from '@/api/student'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const jobList = ref([])
const total = ref(0)
const queryParams = reactive({
  keyword: '',
  page: 1,
  size: 12
})

// 弹窗相关
const dialogVisible = ref(false)
const submitLoading = ref(false)
const currentJob = ref(null)
const dateRange = ref([])
const applyForm = reactive({
  jobId: null,
  startTime: null,
  endTime: null,
  contactPerson: '',
  contactPhone: '',
  applyReason: ''
})

// 获取数据
const fetchJobs = async () => {
  loading.value = true
  try {
    const res = await getJobList(queryParams)
    // 兼容后端 Page 结构: records, total
    jobList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.page = 1
  fetchJobs()
}

const handlePageChange = (page) => {
  queryParams.page = page
  fetchJobs()
}

const openApplyDialog = (job) => {
  currentJob.value = job
  // 重置表单
  applyForm.jobId = job.id
  applyForm.applyReason = ''
  applyForm.contactPerson = ''
  applyForm.contactPhone = ''
  applyForm.startTime = null
  applyForm.endTime = null
  dateRange.value = []
  
  dialogVisible.value = true
}

const handleDateChange = (val) => {
  if (val && val.length === 2) {
    // value-format 已设为完整格式，直接使用即可
    applyForm.startTime = val[0]
    applyForm.endTime = val[1]
  } else {
    applyForm.startTime = null
    applyForm.endTime = null
  }
}

const handleApply = async () => {
  if (!applyForm.applyReason) {
    ElMessage.warning('请填写申请理由')
    return
  }
  
  submitLoading.value = true
  try {
    await applyJob(applyForm)
    ElMessage.success(`成功投递：${currentJob.value.jobName}`)
    dialogVisible.value = false
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return dateStr.split('T')[0] // 简单处理 YYYY-MM-DD
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.search-bar {
  margin-bottom: 20px;
}
.job-col {
  margin-bottom: 20px;
}
.job-card {
  height: 100%;
  display: flex;
  flex-direction: column;
  transition: transform 0.2s;
}
.job-card:hover {
  transform: translateY(-5px);
}
.job-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.job-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}
.job-company {
  color: #606266;
  font-size: 14px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 5px;
}
.job-tags {
  margin-bottom: 15px;
}
.tag {
  margin-right: 5px;
}
.job-desc {
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  height: 40px; 
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  margin-bottom: 15px;
}
.job-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto; 
  border-top: 1px solid #ebeef5;
  padding-top: 10px;
}
.pub-time {
  font-size: 12px;
  color: #c0c4cc;
}
.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>