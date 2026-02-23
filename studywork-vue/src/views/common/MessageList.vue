<template>
  <div class="message-list">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>消息中心</span>
          <el-button type="primary" link @click="fetchData">刷新</el-button>
        </div>
      </template>

      <div v-loading="loading" class="list-container">
        <el-empty v-if="msgList.length === 0" description="暂无消息" />
        
        <div 
          v-for="item in msgList" 
          :key="item.id" 
          class="msg-item" 
          :class="{ 'unread': item.isRead === 0 }"
          @click="handleRead(item)"
        >
          <div class="msg-icon">
            <el-icon size="24" :color="item.isRead === 0 ? '#F56C6C' : '#909399'">
              <BellFilled v-if="item.isRead === 0" />
              <Bell v-else />
            </el-icon>
          </div>
          <div class="msg-content">
            <div class="msg-title">
              <span>{{ item.title }}</span>
              <span class="msg-time">{{ formatDateTime(item.createTime) }}</span>
            </div>
            <div class="msg-body">{{ item.content }}</div>
          </div>
        </div>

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
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyMessages, readMessage } from '@/api/message'
import { useUserStore } from '@/store/user'

const loading = ref(false)
const msgList = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, size: 10 })
const userStore = useUserStore() // 用于触发未读数更新（如果有的话）

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyMessages(queryParams)
    msgList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handlePageChange = (val) => {
  queryParams.page = val
  fetchData()
}

const handleRead = async (item) => {
  if (item.isRead === 1) return
  try {
    await readMessage(item.id)
    item.isRead = 1 // 本地更新状态
    userStore.fetchUnreadInfo() // 全局更新红点
  } catch (error) {
    console.error(error)
  }
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : ''

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.msg-item {
  display: flex;
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background-color 0.2s;
}
.msg-item:hover {
  background-color: #f5f7fa;
}
.msg-item.unread {
  background-color: #fdf6ec;
}
.msg-icon {
  margin-right: 15px;
  display: flex;
  align-items: center;
}
.msg-content {
  flex: 1;
}
.msg-title {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}
.msg-time {
  font-size: 12px;
  color: #909399;
  font-weight: normal;
}
.msg-body {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
