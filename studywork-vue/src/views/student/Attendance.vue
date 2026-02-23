<template>
  <div class="attendance-page">
    <el-row :gutter="20">
      <!-- 左侧：打卡面板 -->
      <el-col :xs="24" :sm="8">
        <el-card class="sign-card" shadow="hover">
          <div class="clock-display">
            <div class="time">{{ currentTime }}</div>
            <div class="date">{{ currentDate }}</div>
          </div>
          
          <div class="project-select">
            <el-select v-model="signForm.applyId" placeholder="请选择实习项目" style="width: 100%" no-data-text="暂无进行中的项目">
              <el-option 
                v-for="item in activeApplies" 
                :key="item.id" 
                :label="item.companyName" 
                :value="item.id" 
              />
            </el-select>
          </div>

          <div class="sign-btn-wrapper" v-if="activeApplies.length > 0">
            <el-button 
              type="primary" 
              circle 
              class="sign-btn" 
              :loading="signLoading"
              @click="handleSign"
            >
              <div>
                <el-icon size="30"><Location /></el-icon>
                <div class="btn-text">打卡</div>
              </div>
            </el-button>
          </div>

          <div v-else class="not-started-hint">
            <el-empty description="暂无可用的实习项目">
              <p style="font-size: 14px; color: #909399; margin-bottom: 15px">
                提示：申请通过后，需前往“我的周报”提交第一篇周报方可开启实习并进行考勤打卡。
              </p>
              <el-button type="primary" plain round @click="$router.push('/reports')">去写周报开启实习</el-button>
            </el-empty>
          </div>
          
          <div class="tips" v-if="activeApplies.length > 0">
            <p><el-icon><InfoFilled /></el-icon> 每日请按时打卡</p>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：记录列表 -->
      <el-col :xs="24" :sm="16">
        <el-card class="history-card" shadow="never">
          <template #header>打卡记录</template>
          <el-table :data="historyList" v-loading="loading" style="width: 100%" stripe>
            <el-table-column prop="attendanceDate" label="日期" width="120" />
            <el-table-column prop="attendanceTime" label="打卡时间" width="120">
               <template #default="{ row }">
                 <span style="font-weight: bold; color: #67C23A">{{ row.attendanceTime }}</span>
               </template>
            </el-table-column>
            <el-table-column label="实习项目" min-width="150" show-overflow-tooltip>
               <template #default="{ row }">
                 {{ getProjectName(row.internApplyId) }}
               </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag type="success">正常</el-tag>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-container" v-if="total > 0">
            <el-pagination
              background
              layout="prev, pager, next"
              :total="total"
              :page-size="queryParams.size"
              @current-change="handlePageChange"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { getApplyHistory } from '@/api/student'
import { signAttendance, getMyAttendance } from '@/api/attendance'
import { ElMessage } from 'element-plus'

const router = useRouter()
const currentTime = ref('')
const currentDate = ref('')
const timer = ref(null)

const activeApplies = ref([]) // 仅用于打卡选择 (status=3)
const allAppliesMap = ref({}) // 用于列表显示项目名 (所有状态)
const historyList = ref([])
const loading = ref(false)
const signLoading = ref(false)
const total = ref(0)

const queryParams = reactive({ page: 1, size: 10 })
const signForm = reactive({ applyId: null, address: '公司所在地' })

// 原生 JS 时间格式化
const updateTime = () => {
  const now = new Date()
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  const seconds = String(now.getSeconds()).padStart(2, '0')
  currentTime.value = `${hours}:${minutes}:${seconds}`
  
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const week = weekDays[now.getDay()]
  currentDate.value = `${year}年${month}月${day}日 ${week}`
}

// 初始化数据
const initData = async () => {
  try {
    // 1. 获取所有申请记录
    const applies = await getApplyHistory()
    const list = applies.records || applies || []
    
    // 构建 Map 供列表回显
    list.forEach(item => {
      allAppliesMap.value[item.id] = item.companyName
    })

    // 过滤出可打卡的项目 (status=3: 实习中)
    activeApplies.value = list.filter(a => a.status === 3) 
    
    if (activeApplies.value.length > 0) {
      signForm.applyId = activeApplies.value[0].id
    }
    
    // 2. 获取记录
    fetchHistory()
  } catch (error) {
    console.error(error)
  }
}

const fetchHistory = async () => {
  loading.value = true
  try {
    const res = await getMyAttendance(queryParams)
    historyList.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

// 逆地理编码 (使用高德地图 Web 服务 API)
// 注意：实际项目中 Key 应存放在环境变量或后端配置中
const AMAP_KEY = 'YOUR_AMAP_KEY_HERE' // 替换为有效的高德 Key (Web服务类型)

const getAddressFromCoords = async (lng, lat) => {
  try {
    // 这里使用 fetch 直接调用高德接口 (需解决跨域或使用 JSONP，或者由后端代理)
    // 为演示方便，这里模拟一个地址，或者请配置后端转发
    // 实际开发中，推荐前端使用 AMap JS API 的 Geocoder 插件，或者由后端根据经纬度解析
    
    // 方案 A: 简易模拟 (如果没 Key)
    // return `自动定位地点 (${lng.toFixed(4)}, ${lat.toFixed(4)})`

    // 方案 B: 尝试调用高德 API (若有 Key 且配置了安全域名)
    // const url = `https://restapi.amap.com/v3/geocode/regeo?output=json&location=${lng},${lat}&key=${AMAP_KEY}&radius=1000&extensions=all`
    // const res = await fetch(url).then(r => r.json())
    // if (res.status === '1' && res.regeocode) {
    //   return res.regeocode.formatted_address
    // }
    
    return `未知地点 (${lng.toFixed(6)}, ${lat.toFixed(6)})`
  } catch (e) {
    return `定位失败地点 (${lng.toFixed(6)}, ${lat.toFixed(6)})`
  }
}

const handleSign = async () => {
  if (!signForm.applyId) {
    ElMessage.warning('请先选择实习项目')
    return
  }

  signLoading.value = true
  
  if (!navigator.geolocation) {
    ElMessage.error('您的浏览器不支持地理位置功能')
    signLoading.value = false
    return
  }

  navigator.geolocation.getCurrentPosition(
    async (position) => {
      try {
        const { latitude, longitude } = position.coords
        
        // 解析地址 (前端解析或传给后端解析均可，此处按要求前端解析)
        // 由于没有真实的高德Key，暂时使用模拟格式，请在 getAddressFromCoords 中填入真实 Key
        // 或者最好的方式：后端接收经纬度后，由后端调用地图API解析并入库
        const addressText = await getAddressFromCoords(longitude, latitude)
        
        await signAttendance({
          address: addressText, 
          longitude: longitude,
          latitude: latitude
        })
        
        ElMessage.success('打卡成功')
        fetchHistory()
      } catch (error) {
        console.error(error)
      } finally {
        signLoading.value = false
      }
    },
    (error) => {
      console.error('获取定位失败', error)
      let msg = '获取定位失败'
      switch(error.code) {
        case error.PERMISSION_DENIED: msg = '您拒绝了定位请求'; break;
        case error.POSITION_UNAVAILABLE: msg = '位置信息不可用'; break;
        case error.TIMEOUT: msg = '请求定位超时'; break;
      }
      ElMessage.error(msg)
      signLoading.value = false
    },
    {
      enableHighAccuracy: true,
      timeout: 5000,
      maximumAge: 0
    }
  )
}

const handlePageChange = (val) => {
  queryParams.page = val
  fetchHistory()
}

const getProjectName = (id) => {
  return allAppliesMap.value[id] || '未知项目'
}

onMounted(() => {
  updateTime()
  timer.value = setInterval(updateTime, 1000)
  initData()
})

onUnmounted(() => {
  if (timer.value) clearInterval(timer.value)
})
</script>

<style scoped>
.attendance-page {
  padding: 20px;
}
.sign-card {
  text-align: center;
  padding: 20px;
  background: linear-gradient(180deg, #ffffff 0%, #f9fafb 100%);
  min-height: 400px; /* 保持高度 */
}
.clock-display {
  margin-bottom: 30px;
}
.clock-display .time {
  font-size: 40px;
  font-weight: bold;
  color: #303133;
  font-family: monospace;
}
.clock-display .date {
  color: #909399;
  margin-top: 5px;
}
.project-select {
  margin-bottom: 30px;
}
.sign-btn {
  width: 140px;
  height: 140px;
  font-size: 18px;
  box-shadow: 0 10px 20px rgba(64, 158, 255, 0.3);
  transition: all 0.3s;
}
.sign-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 15px 30px rgba(64, 158, 255, 0.4);
}
.btn-text {
  margin-top: 5px;
  font-weight: bold;
}
.tips {
  margin-top: 30px;
  color: #909399;
  font-size: 13px;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
.not-started-hint {
  padding: 20px 0;
}
</style>