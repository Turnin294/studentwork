<template>
  <div class="user-management">
    <el-card shadow="never">
      <div class="header-actions">
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item>
            <el-input v-model="queryParams.keyword" placeholder="搜索用户名或姓名..." clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
          </el-form-item>
        </el-form>
        <div class="header-btns">
          <el-upload
            class="upload-demo"
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleImport"
            accept=".xlsx,.xls"
          >
            <el-button type="info" plain icon="Upload">批量导入</el-button>
          </el-upload>
          <el-button type="warning" plain icon="Download" @click="handleExport">数据导出</el-button>
          <el-button type="success" icon="Plus" @click="openDialog()">新增用户</el-button>
        </div>
      </div>

      <el-table :data="tableData" v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="真实姓名" min-width="120" />
        <el-table-column prop="mobile" label="手机号" min-width="120" />
        <el-table-column prop="roleId" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.roleId)">{{ getRoleLabel(row.roleId) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定重置密码为 123456 吗？" @confirm="handleReset(row.id)">
               <template #reference>
                 <el-button link type="warning">重置密码</el-button>
               </template>
            </el-popconfirm>
            <el-popconfirm title="确定删除该用户吗？" @confirm="handleDelete(row.id)">
               <template #reference>
                 <el-button link type="danger">删除</el-button>
               </template>
            </el-popconfirm>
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

    <!-- 弹窗 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑用户' : '新增用户'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="手机号" prop="mobile">
          <el-input v-model="form.mobile" />
        </el-form-item>
        <el-form-item label="角色" prop="roleId">
          <el-select v-model="form.roleId" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" :value="1" />
            <el-option label="学生" :value="2" />
            <el-option label="校内导师" :value="3" />
            <el-option label="企业导师" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!form.id">
          <el-input v-model="form.password" placeholder="默认密码..." show-password />
        </el-form-item>

        <!-- 学生和老师共同的组织架构字段 -->
        <template v-if="form.roleId === 2 || form.roleId === 3">
          <el-divider content-position="left">{{ form.roleId === 2 ? '学籍信息' : '所属单位' }}</el-divider>
          <el-form-item label="学院名称" prop="collegeName">
            <el-select v-model="form.collegeName" placeholder="请选择或输入学院" filterable allow-create style="width: 100%">
              <el-option label="计算机工程学院" value="计算机工程学院" />
              <el-option label="经济管理学院" value="经济管理学院" />
              <el-option label="机电工程学院" value="机电工程学院" />
            </el-select>
          </el-form-item>
        </template>
        
        <!-- 仅学生角色显示的专业和班级 -->
        <template v-if="form.roleId === 2">
          <el-form-item label="专业名称" prop="majorName">
            <el-input v-model="form.majorName" placeholder="例如：软件工程" />
          </el-form-item>
          <el-form-item label="班级名称" prop="className">
            <el-input v-model="form.className" placeholder="例如：计科2101班" />
          </el-form-item>
        </template>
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
import { ref, reactive, onMounted, nextTick } from 'vue'
import { getUserPage, addUser, updateUser, removeUser, resetPassword, exportUsers, importUsers } from '@/api/admin'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, size: 10, keyword: '' })

const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const form = reactive({
  id: undefined,
  username: '',
  realName: '',
  mobile: '',
  roleId: 2,
  password: '',
  collegeName: '',
  majorName: '',
  className: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  roleId: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

// 导出功能
const handleExport = async () => {
  try {
    const data = await exportUsers()
    const blob = new Blob([data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const link = document.createElement('a')
    link.href = window.URL.createObjectURL(blob)
    link.download = `用户列表_${new Date().getTime()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(link.href)
  } catch (error) {
    console.error(error)
    ElMessage.error('导出失败')
  }
}

// 导入功能
const handleImport = async (file) => {
  const formData = new FormData()
  formData.append('file', file.raw)
  try {
    loading.value = true
    await importUsers(formData)
    ElMessage.success('导入成功')
    fetchData()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getUserPage(queryParams)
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
      Object.assign(form, row)
      form.password = '' // 编辑时不回显密码
    } else {
      form.id = undefined
      form.username = ''
      form.realName = ''
      form.mobile = ''
      form.roleId = 2
      form.password = '123456' // 默认初始密码
      form.collegeName = ''
      form.majorName = ''
      form.className = ''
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
          await updateUser(form.id, form)
          ElMessage.success('修改成功')
        } else {
          await addUser(form)
          ElMessage.success('新增成功')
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
    await removeUser(id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.error(error)
  }
}

const handleReset = async (id) => {
  try {
    await resetPassword(id)
    ElMessage.success('密码已重置')
  } catch (error) {
    console.error(error)
  }
}

const getRoleLabel = (id) => {
  const map = { 1: '管理员', 2: '学生', 3: '校内导师', 4: '企业导师' }
  return map[id] || '未知'
}

const getRoleType = (id) => {
  const map = { 1: 'danger', 2: 'primary', 3: 'success', 4: 'warning' }
  return map[id] || 'info'
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : '-'

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  align-items: center;
}
.header-btns {
  display: flex;
  gap: 10px;
  align-items: center;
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
