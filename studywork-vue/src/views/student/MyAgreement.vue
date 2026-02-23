<template>
  <div class="my-agreement">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>三方协议管理</span>
          <el-tag v-if="currentAgreement" :type="getStatusType(currentAgreement.status)">
            {{ getStatusLabel(currentAgreement.status) }}
          </el-tag>
        </div>
      </template>

      <!-- 状态逻辑修正：
           显示上传: 没有记录 OR 状态为3(驳回)
           显示预览: 状态为0(待确认), 1(审核中), 2(通过) 
      -->
      <div v-if="!currentAgreement || currentAgreement.status === 3" class="upload-section">
        <el-alert
          v-if="currentAgreement && currentAgreement.status === 3"
          title="协议被驳回"
          type="error"
          :description="'驳回原因: ' + currentAgreement.remark"
          show-icon
          style="margin-bottom: 20px"
        />
        
        <div class="upload-box">
          <el-upload
            class="upload-drag"
            drag
            action="#"
            :http-request="customUpload"
            :show-file-list="false"
          >
            <el-icon class="el-icon--upload"><upload-filled /></el-icon>
            <div class="el-upload__text">
              拖拽文件到此处或 <em>点击上传</em>
            </div>
            <template #tip>
              <div class="el-upload__tip">
                支持 PDF/JPG/PNG 格式，大小不超过 5MB
              </div>
            </template>
          </el-upload>
        </div>
      </div>

      <!-- 查看状态 -->
      <div v-else class="view-section">
        <div class="file-preview">
          <el-icon :size="48" color="#409EFF"><DocumentChecked /></el-icon>
          <p class="filename">三方协议文件已提交</p>
          <el-link :href="currentAgreement.fileUrl" target="_blank" type="primary">
            点击查看/下载协议
          </el-link>
        </div>
        
        <el-steps :active="getStepActive(currentAgreement.status)" finish-status="success" align-center style="margin-top: 40px">
          <el-step title="提交协议" :description="formatDateTime(currentAgreement.createTime)" />
          <!-- 状态0也视为等待流程中 -->
          <el-step title="流程审核" :description="getStatusLabel(currentAgreement.status)" />
          <el-step title="签约完成" />
        </el-steps>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAgreementList, submitAgreement } from '@/api/agreement'
import { uploadFile } from '@/api/common'
import { ElMessage } from 'element-plus'

const currentAgreement = ref(null)

const fetchData = async () => {
  try {
    const res = await getAgreementList()
    // 假设每个人只有一个生效的协议，取最新的
    if (res && res.length > 0) {
      currentAgreement.value = res[0]
    }
  } catch (error) {
    console.error(error)
  }
}

const customUpload = async (options) => {
  const { file } = options
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    const url = await uploadFile(formData)
    await submitAgreement({ fileUrl: url })
    ElMessage.success('协议提交成功')
    fetchData()
  } catch (error) {
    console.error(error)
    ElMessage.error('上传失败')
  }
}

const getStatusLabel = (s) => ({ 0: '待企业/导师确认', 1: '待学校审核', 2: '已通过', 3: '已驳回' }[s] || '未提交')
const getStatusType = (s) => ({ 1: 'warning', 2: 'success', 3: 'danger' }[s] || 'info')
const getStepActive = (s) => (s === 2 ? 3 : s === 3 ? 1 : 2)
const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : ''

onMounted(() => fetchData())
</script>

<style scoped>
.upload-section {
  padding: 40px 0;
  text-align: center;
}
.upload-drag {
  max-width: 500px;
  margin: 0 auto;
}
.view-section {
  padding: 40px;
}
.file-preview {
  text-align: center;
  background: #f9fafb;
  padding: 30px;
  border-radius: 8px;
  width: 300px;
  margin: 0 auto;
}
.filename {
  margin: 10px 0;
  font-weight: 500;
}
</style>
