<template>
  <div class="log-container">
    <el-card class="modern-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">
            <el-icon class="mr-2"><List /></el-icon> 系统操作日志
          </span>
          <div class="header-actions">
            <el-button type="danger" plain size="small" @click="handleClear">
              <el-icon class="mr-1"><Delete /></el-icon> 清空日志
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams" size="default">
          <el-form-item label="操作人员">
            <el-input v-model="queryParams.operName" placeholder="请输入操作人员" clearable @keyup.enter="handleQuery" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="操作状态" clearable style="width: 120px">
              <el-option label="正常" :value="0" />
              <el-option label="异常" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleQuery">搜索</el-button>
            <el-button @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="logList" border stripe style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="title" label="模块标题" width="120" />
        <el-table-column prop="businessType" label="业务类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getBusinessTypeTag(scope.row.businessType)">
              {{ getBusinessTypeText(scope.row.businessType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestMethod" label="请求方式" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.requestMethod === 'GET' ? 'info' : 'warning'">
              {{ scope.row.requestMethod }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operName" label="操作人员" width="120" />
        <el-table-column prop="operIp" label="主机地址" width="130" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '正常' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operTime" label="操作时间" width="180" sortable />
        <el-table-column prop="costTime" label="耗时" width="100" align="center">
          <template #default="scope">
            <span :class="scope.row.costTime > 500 ? 'text-danger' : ''">{{ scope.row.costTime }}ms</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" fixed="right" width="100">
          <template #default="scope">
            <el-button link type="primary" @click="handleView(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.page"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 日志详情对话框 -->
    <el-dialog v-model="open" title="操作日志详情" width="700px" append-to-body>
      <el-form :model="form" label-width="100px" size="small">
        <el-row>
          <el-col :span="12">
            <el-form-item label="操作模块：">{{ form.title }} / {{ getBusinessTypeText(form.businessType) }}</el-form-item>
            <el-form-item label="登录信息：">{{ form.operName }} / {{ form.operIp }}</el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="请求地址：">{{ form.operUrl }}</el-form-item>
            <el-form-item label="请求方式：">{{ form.requestMethod }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="操作方法：">{{ form.method }}</el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="请求参数：">
              <pre class="json-box">{{ formatJson(form.operParam) }}</pre>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="返回参数：">
              <pre class="json-box">{{ formatJson(form.jsonResult) }}</pre>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作状态：">
              <el-tag :type="form.status === 0 ? 'success' : 'danger'">
                {{ form.status === 0 ? '正常' : '异常' }}
              </el-tag>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作时间：">{{ form.operTime }}</el-form-item>
          </el-col>
          <el-col :span="24" v-if="form.status === 1">
            <el-form-item label="异常信息：">{{ form.errorMsg }}</el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="open = false">关 闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getOperLogPage, clearOperLog } from '@/api/monitor'
import { ElMessageBox, ElMessage } from 'element-plus'

const loading = ref(true)
const logList = ref([])
const total = ref(0)
const open = ref(false)
const form = ref({})

const queryParams = reactive({
  page: 1,
  size: 10,
  operName: '',
  status: undefined
})

const getList = async () => {
  loading.value = true
  try {
    const res = await getOperLogPage(queryParams)
    logList.value = res.records
    total.value = res.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getList()
}

const resetQuery = () => {
  queryParams.operName = ''
  queryParams.status = undefined
  handleQuery()
}

const handleView = (row) => {
  form.value = row
  open.value = true
}

const handleClear = () => {
  ElMessageBox.confirm('是否确认清空所有操作日志数据?', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await clearOperLog()
      ElMessage.success('清空成功')
      getList()
    } catch (error) {}
  })
}

const getBusinessTypeText = (type) => {
  const map = { 0: '其它', 1: '新增', 2: '修改', 3: '删除', 4: '审批', 5: '导出' }
  return map[type] || '其它'
}

const getBusinessTypeTag = (type) => {
  const map = { 1: 'success', 2: 'warning', 3: 'danger', 4: 'primary', 5: 'info' }
  return map[type] || ''
}

const formatJson = (jsonStr) => {
  if (!jsonStr) return ''
  try {
    return JSON.stringify(JSON.parse(jsonStr), null, 2)
  } catch (e) {
    return jsonStr
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.log-container {
  padding: 5px;
}
.search-bar {
  margin-bottom: 20px;
  background: #f9fafb;
  padding: 15px 15px 0;
  border-radius: 8px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
.json-box {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  max-height: 200px;
  overflow-y: auto;
  font-family: monospace;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
}
.text-danger {
  color: #f56c6c;
  font-weight: bold;
}
.mr-1 { margin-right: 4px; }
.mr-2 { margin-right: 8px; }
</style>