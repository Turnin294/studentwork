<template>
  <div class="dashboard">
    <!-- 欢迎 Banner -->
    <div class="welcome-banner">
      <div class="glass-effect">
        <div class="user-profile">
          <el-avatar :size="72" :src="avatarUrl" class="avatar-shadow" />
          <div class="text-info">
            <h1>{{ getTimeState() }}，{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</h1>
            <p class="role-tag">
              <el-tag effect="dark" round :type="getRoleType(userStore.roleId)">
                {{ getRoleLabel(userStore.roleId) }}
              </el-tag> 
              <span class="motto"> | 愿你在这个世界里，光芒万丈。</span>
            </p>
          </div>
        </div>
        <div class="banner-decoration">
          <el-icon :size="120" color="rgba(255,255,255,0.2)"><Platform /></el-icon>
        </div>
      </div>
    </div>

    <!-- 教师端仪表盘统计 -->
    <div v-if="userStore.roleId == 3 && stats" class="stats-grid">
      <div class="stat-item gradient-orange">
        <div class="stat-icon"><el-icon><Timer /></el-icon></div>
        <div class="stat-info">
          <div class="num">{{ stats.pendingApplyCount }}</div>
          <div class="label">待审批</div>
        </div>
      </div>
      <div class="stat-item gradient-green">
        <div class="stat-icon"><el-icon><UserFilled /></el-icon></div>
        <div class="stat-info">
          <div class="num">{{ stats.interningCount }}</div>
          <div class="label">实习中</div>
        </div>
      </div>
      <div class="stat-item gradient-blue">
        <div class="stat-icon"><el-icon><Briefcase /></el-icon></div>
        <div class="stat-info">
          <div class="num">{{ stats.activeJobCount }}</div>
          <div class="label">招聘中</div>
        </div>
      </div>
      <div class="stat-item gradient-purple">
        <div class="stat-icon"><el-icon><DataLine /></el-icon></div>
        <div class="stat-info">
          <div class="num">{{ stats.totalApplyCount }}</div>
          <div class="label">总申请</div>
        </div>
      </div>
    </div>

    <!-- 图表展示区 (仅教师和企业可见) -->
    <el-row v-if="userStore.roleId == 3 || userStore.roleId == 4" :gutter="24" class="chart-row">
      <el-col :xs="24" :sm="12">
        <el-card class="modern-card chart-card">
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12">
        <el-card class="modern-card chart-card">
          <div ref="distChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="24" class="dashboard-row">
      <!-- 左侧：系统公告 -->
      <el-col :xs="24" :sm="16" :md="16">
        <el-card class="modern-card mb-mobile">
          <template #header>
            <div class="card-header">
              <span class="header-title"><el-icon class="mr-2"><BellFilled /></el-icon> 系统公告</span>
              <el-button v-if="userStore.roleId == 3" type="primary" bg text round @click="dialogVisible = true">
                <el-icon><Plus /></el-icon> 发布
              </el-button>
            </div>
          </template>
          
          <div v-loading="noticeLoading" class="notice-list">
            <el-empty v-if="noticeList.length === 0" description="暂无公告" />
            <div v-else v-for="item in noticeList" :key="item.id" class="notice-item">
              <div class="notice-main">
                <div class="notice-head">
                  <el-tag v-if="isNew(item.createTime)" size="small" effect="dark" type="danger" class="new-tag">NEW</el-tag>
                  <span class="notice-title">{{ item.title }}</span>
                </div>
                <div class="notice-body text-ellipsis-2">{{ item.content }}</div>
                <div class="notice-meta">
                  <span><el-icon><Clock /></el-icon> {{ formatDateTime(item.createTime) }}</span>
                  <el-button v-if="userStore.roleId == 3" link type="danger" size="small" @click="handleDelete(item.id)">删除</el-button>
                </div>
              </div>
            </div>
            
            <el-pagination
              v-if="total > 0"
              small
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="5"
              @current-change="handlePageChange"
              class="mt-4 justify-center"
            />
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：快捷入口 -->
      <el-col :xs="24" :sm="8" :md="8">
        <el-card class="modern-card">
          <template #header>
            <div class="card-header"><span class="header-title">快捷导航</span></div>
          </template>
          <div class="quick-actions">
            <!-- 学生入口 -->
            <template v-if="userStore.roleId == 2">
              <div class="action-btn" @click="$router.push('/jobs')">
                <div class="icon-wrapper bg-blue"><el-icon><Search /></el-icon></div>
                <span>找实习</span>
              </div>
              <div class="action-btn" @click="$router.push('/apply-history')">
                <div class="icon-wrapper bg-green"><el-icon><Checked /></el-icon></div>
                <span>查进度</span>
              </div>
              <div class="action-btn" @click="$router.push('/reports')">
                <div class="icon-wrapper bg-orange"><el-icon><Edit /></el-icon></div>
                <span>写周报</span>
              </div>
            </template>

            <!-- 教师入口 -->
            <template v-if="userStore.roleId == 3">
              <div class="action-btn" @click="$router.push('/audit')">
                <div class="icon-wrapper bg-red"><el-icon><Stamp /></el-icon></div>
                <span>去审批</span>
              </div>
              <div class="action-btn" @click="$router.push('/job-manage')">
                <div class="icon-wrapper bg-blue"><el-icon><Briefcase /></el-icon></div>
                <span>发岗位</span>
              </div>
              <div class="action-btn" @click="$router.push('/student-reports')">
                <div class="icon-wrapper bg-green"><el-icon><Document /></el-icon></div>
                <span>阅周报</span>
              </div>
            </template>

            <!-- 企业入口 -->
            <template v-if="userStore.roleId == 4">
              <div class="action-btn" @click="$router.push('/company-jobs')">
                <div class="icon-wrapper bg-blue"><el-icon><Briefcase /></el-icon></div>
                <span>岗位管理</span>
              </div>
              <div class="action-btn" @click="$router.push('/company-agreement')">
                <div class="icon-wrapper bg-green"><el-icon><DocumentChecked /></el-icon></div>
                <span>协议确认</span>
              </div>
              <div class="action-btn" @click="$router.push('/company-interns')">
                <div class="icon-wrapper bg-orange"><el-icon><UserFilled /></el-icon></div>
                <span>实习评价</span>
              </div>
            </template>
          </div>
        </el-card>

        <el-card class="modern-card mt-4 gradient-bg">
          <div class="sys-intro">
            <h3>高校实习管理系统</h3>
            <p>Make Internship Simple.</p>
            <div class="version">Version 1.0.0 Pro</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 发布公告弹窗 -->
    <el-dialog v-model="dialogVisible" title="发布新公告" width="500px" align-center>
      <el-form :model="form" ref="formRef" :rules="{ title: [{required:true}], content: [{required:true}] }">
        <el-form-item prop="title" label="标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item prop="content" label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublish">立即发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { useUserStore } from '@/store/user'
import { getNoticePage, addNotice, deleteNotice } from '@/api/common'
import { getTeacherDashboardStats, getTeacherDashboardCharts } from '@/api/teacher'
import { getCompanyDashboardCharts } from '@/api/company'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'

const userStore = useUserStore()
const noticeLoading = ref(false)
const noticeList = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, size: 5 })
const stats = ref(null)
const avatarUrl = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const trendChartRef = ref(null)
const distChartRef = ref(null)
let trendChart = null
let distChart = null

const fetchCharts = async () => {
  if (userStore.roleId != 3 && userStore.roleId != 4) return
  
  try {
    const res = userStore.roleId == 3 ? await getTeacherDashboardCharts() : await getCompanyDashboardCharts()
    console.log('Dashboard Charts Response:', res)
    if (res) {
      await nextTick()
      initTrendChart(res.trendChart)
      initDistChart(res.distributionChart)
    }
  } catch (error) {
    console.error('获取图表失败', error)
  }
}

const initTrendChart = (data) => {
  if (!trendChartRef.value) return
  const xAxisData = data.xData || data.xdata
  const yAxisData = data.yData || data.ydata
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    title: { text: data.title, left: 'center', textStyle: { fontSize: 14, color: '#374151' } },
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: xAxisData, axisLine: { lineStyle: { color: '#e5e7eb' } } },
    yAxis: { type: 'value', splitLine: { lineStyle: { type: 'dashed' } } },
    series: [{
      data: yAxisData,
      type: 'line',
      smooth: true,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(99, 102, 241, 0.5)' },
          { offset: 1, color: 'rgba(99, 102, 241, 0)' }
        ])
      },
      itemStyle: { color: '#6366f1' }
    }]
  })
}

const initDistChart = (data) => {
  if (!distChartRef.value) return
  const xAxisData = data.xData || data.xdata
  const yAxisData = data.yData || data.ydata
  distChart = echarts.init(distChartRef.value)
  distChart.setOption({
    title: { text: data.title, left: 'center', textStyle: { fontSize: 14, color: '#374151' } },
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: xAxisData },
    series: [{
      data: yAxisData,
      type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#10b981' },
          { offset: 1, color: '#34d399' }
        ])
      }
    }]
  })
}

const fetchNotice = async () => {
  noticeLoading.value = true
  try {
    const res = await getNoticePage(queryParams)
    noticeList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    noticeLoading.value = false
  }
}

const fetchStats = async () => {
  if (userStore.roleId != 3) return
  try {
    const res = await getTeacherDashboardStats()
    stats.value = res
  } catch (error) {
    console.error(error)
  }
}

const handlePageChange = (val) => {
  queryParams.page = val
  fetchNotice()
}

const handlePublish = async () => {
  if(!form.title || !form.content) return
  try {
    await addNotice(form)
    ElMessage.success('发布成功')
    dialogVisible.value = false
    form.title = ''
    form.content = ''
    fetchNotice()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = async (id) => {
  try {
    await deleteNotice(id)
    ElMessage.success('删除成功')
    fetchNotice()
  } catch (error) {
    console.error(error)
  }
}

// Utils
const getTimeState = () => {
  const hours = new Date().getHours()
  if (hours <= 12) return '早上好'
  if (hours <= 18) return '下午好'
  return '晚上好'
}

const getRoleLabel = (id) => {
  return { 1: '管理员', 2: '学生', 3: '老师' }[id] || '用户'
}
const getRoleType = (id) => {
  return { 1: 'danger', 2: 'success', 3: 'warning' }[id] || 'info'
}

const isNew = (time) => {
  if (!time) return false
  const diff = new Date().getTime() - new Date(time).getTime()
  return diff < 3 * 24 * 60 * 60 * 1000 
}

const formatDateTime = (str) => str ? str.replace('T', ' ').substring(0, 16) : ''

const isMobile = ref(false)
const checkScreen = () => {
  isMobile.value = window.innerWidth < 768
}

onMounted(() => {
  checkScreen()
  window.addEventListener('resize', handleResize)
  fetchNotice()
  fetchStats()
  fetchCharts()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

const handleResize = () => {
  checkScreen()
  trendChart?.resize()
  distChart?.resize()
}
</script>

<style scoped>
/* Banner Area */
.welcome-banner {
  background: linear-gradient(135deg, #6366f1 0%, #a855f7 100%);
  border-radius: 16px;
  color: white;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 10px 20px -5px rgba(99, 102, 241, 0.4);
}
.glass-effect {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  padding: 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.user-profile {
  display: flex;
  align-items: center;
  gap: 24px;
  z-index: 1;
}
.avatar-shadow {
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  border: 3px solid rgba(255,255,255,0.3);
}
.text-info h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
.role-tag {
  margin-top: 8px;
  opacity: 0.9;
}
.motto {
  font-size: 13px;
  opacity: 0.8;
  margin-left: 8px;
}
.banner-decoration {
  position: absolute;
  right: -20px;
  top: -20px;
  transform: rotate(15deg);
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr); /* 手机端一行两个 */
  }
  .stat-card {
    padding: 15px;
  }
  .stat-value {
    font-size: 20px;
  }
  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
  .welcome-banner {
    border-radius: 8px;
  }
  .glass-effect {
    padding: 20px;
  }
  .avatar-shadow {
    width: 48px;
    height: 48px;
  }
  .text-info h1 {
    font-size: 18px;
  }
  .motto {
    display: none; /* 手机端隐藏格言防止换行 */
  }
  .mb-mobile {
    margin-bottom: 20px;
  }
  .dashboard-row {
    margin-top: 20px; /* 调整间距 */
  }
}
@media (max-width: 480px) {
  .stats-grid {
    grid-template-columns: 1fr; /* 小屏手机一行一个 */
  }
}
.stat-item {
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: transform 0.2s;
  cursor: default;
}
.stat-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}
.stat-info {
  text-align: right;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1;
}
.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 5px;
}

/* Chart Styles */
.chart-row {
  margin-bottom: 24px;
}
.chart-card {
  padding: 10px;
}
.chart-container {
  height: 300px;
  width: 100%;
}

/* Gradients */
.gradient-orange .stat-icon { background: linear-gradient(135deg, #f59e0b, #d97706); }
.gradient-green .stat-icon { background: linear-gradient(135deg, #10b981, #059669); }
.gradient-blue .stat-icon { background: linear-gradient(135deg, #3b82f6, #2563eb); }
.gradient-purple .stat-icon { background: linear-gradient(135deg, #8b5cf6, #7c3aed); }

/* Notice List */
.notice-item {
  padding: 16px 0;
  border-bottom: 1px solid #f3f4f6;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-head {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.new-tag {
  margin-right: 8px;
  height: 20px;
  padding: 0 6px;
}
.notice-title {
  font-weight: 600;
  color: #374151;
  font-size: 15px;
}
.notice-body {
  color: #6b7280;
  font-size: 14px;
  line-height: 1.5;
  margin-bottom: 8px;
}
.notice-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #9ca3af;
}

/* Quick Actions */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 15px;
}
.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 15px 10px;
  border-radius: 12px;
  cursor: pointer;
  transition: background-color 0.2s;
}
.action-btn:hover {
  background-color: #f9fafb;
}
.icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  margin-bottom: 8px;
  color: white;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
}
.bg-blue { background: #3b82f6; }
.bg-green { background: #10b981; }
.bg-orange { background: #f59e0b; }
.bg-red { background: #ef4444; }

.action-btn span {
  font-size: 13px;
  font-weight: 500;
  color: #4b5563;
}

/* Misc */
.mt-4 { margin-top: 16px; }
.mr-2 { margin-right: 8px; }
.header-title { font-weight: 600; font-size: 16px; display: flex; align-items: center; }
.gradient-bg {
  background: linear-gradient(135deg, #1f2937 0%, #111827 100%);
  color: white;
}
.sys-intro h3 { margin: 0 0 5px 0; }
.sys-intro p { margin: 0; opacity: 0.7; font-size: 13px; }
.version { margin-top: 15px; font-size: 12px; opacity: 0.5; text-align: right; }
</style>