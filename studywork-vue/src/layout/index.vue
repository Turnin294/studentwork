<template>
  <el-container class="layout-container">
    <!-- PC端侧边栏 -->
    <el-aside width="240px" class="aside hidden-xs-only" v-if="!isMobile">
      <div class="logo">
        <el-icon class="logo-icon"><School /></el-icon>
        <span>实习管理系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        background-color="#ffffff"
        text-color="#4b5563"
        active-text-color="#4f46e5"
        class="custom-menu"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页仪表盘</span>
        </el-menu-item>
        
        <!-- 学生 -->
        <template v-if="userStore.roleId == 2">
          <el-menu-item index="/jobs">
            <el-icon><List /></el-icon><span>岗位大厅</span>
          </el-menu-item>
          <el-menu-item index="/apply-history">
            <el-icon><Clock /></el-icon><span>我的申请</span>
          </el-menu-item>
          <el-menu-item index="/reports">
            <el-icon><EditPen /></el-icon><span>我的周报</span>
          </el-menu-item>
          <el-menu-item index="/attendance">
            <el-icon><Location /></el-icon><span>实习考勤</span>
          </el-menu-item>
          <el-menu-item index="/my-leaves">
            <el-icon><CoffeeCup /></el-icon><span>请假申请</span>
          </el-menu-item>
          <el-menu-item index="/agreement">
            <el-icon><DocumentChecked /></el-icon><span>三方协议</span>
          </el-menu-item>
        </template>

        <!-- 教师 -->
        <template v-if="userStore.roleId == 3">
          <el-menu-item index="/audit">
            <el-icon><Checked /></el-icon><span>实习审批台</span>
          </el-menu-item>
          <el-menu-item index="/leave-audit">
            <el-icon><CoffeeCup /></el-icon><span>请假审批</span>
          </el-menu-item>
          <el-menu-item index="/agreement-audit">
            <el-icon><DocumentChecked /></el-icon><span>协议审核</span>
          </el-menu-item>
          <el-menu-item index="/job-manage">
            <el-icon><Briefcase /></el-icon><span>岗位管理</span>
          </el-menu-item>
          <el-menu-item index="/student-reports">
            <el-icon><DocumentCopy /></el-icon><span>周报查阅</span>
          </el-menu-item>
          <el-menu-item index="/attendance-stats">
            <el-icon><Location /></el-icon><span>考勤统计</span>
          </el-menu-item>
        </template>

        <!-- 企业 -->
        <template v-if="userStore.roleId == 4">
          <el-menu-item index="/company-jobs">
            <el-icon><Briefcase /></el-icon><span>岗位管理</span>
          </el-menu-item>
          <el-menu-item index="/company-agreement">
            <el-icon><DocumentChecked /></el-icon><span>协议确认</span>
          </el-menu-item>
          <el-menu-item index="/company-interns">
            <el-icon><UserFilled /></el-icon><span>实习评价</span>
          </el-menu-item>
        </template>

        <!-- 管理员 -->
        <template v-if="userStore.roleId == 1">
          <el-menu-item index="/user-manage">
            <el-icon><User /></el-icon><span>用户账号管理</span>
          </el-menu-item>
          <el-menu-item index="/score-weight">
            <el-icon><Setting /></el-icon><span>成绩权重配置</span>
          </el-menu-item>
          <el-menu-item index="/logs">
            <el-icon><List /></el-icon><span>操作日志监控</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <!-- 移动端侧边栏 -->
    <el-drawer
      v-model="drawerVisible"
      direction="ltr"
      :with-header="false"
      size="240px"
      class="mobile-drawer"
    >
      <div class="logo mobile-logo">
        <el-icon class="logo-icon"><School /></el-icon>
        <span>实习管理系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        background-color="#ffffff"
        text-color="#4b5563"
        active-text-color="#4f46e5"
        class="custom-menu"
        router
        @select="drawerVisible = false"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页仪表盘</span>
        </el-menu-item>
        
        <!-- 学生 -->
        <template v-if="userStore.roleId == 2">
          <el-menu-item index="/jobs">
            <el-icon><List /></el-icon><span>岗位大厅</span>
          </el-menu-item>
          <el-menu-item index="/apply-history">
            <el-icon><Clock /></el-icon><span>我的申请</span>
          </el-menu-item>
          <el-menu-item index="/reports">
            <el-icon><EditPen /></el-icon><span>我的周报</span>
          </el-menu-item>
          <el-menu-item index="/attendance">
            <el-icon><Location /></el-icon><span>实习考勤</span>
          </el-menu-item>
          <el-menu-item index="/my-leaves">
            <el-icon><CoffeeCup /></el-icon><span>请假申请</span>
          </el-menu-item>
          <el-menu-item index="/agreement">
            <el-icon><DocumentChecked /></el-icon><span>三方协议</span>
          </el-menu-item>
        </template>

        <!-- 教师 -->
        <template v-if="userStore.roleId == 3">
          <el-menu-item index="/audit">
            <el-icon><Checked /></el-icon><span>实习审批台</span>
          </el-menu-item>
          <el-menu-item index="/leave-audit">
            <el-icon><CoffeeCup /></el-icon><span>请假审批</span>
          </el-menu-item>
          <el-menu-item index="/agreement-audit">
            <el-icon><DocumentChecked /></el-icon><span>协议审核</span>
          </el-menu-item>
          <el-menu-item index="/job-manage">
            <el-icon><Briefcase /></el-icon><span>岗位管理</span>
          </el-menu-item>
          <el-menu-item index="/student-reports">
            <el-icon><DocumentCopy /></el-icon><span>周报查阅</span>
          </el-menu-item>
          <el-menu-item index="/attendance-stats">
            <el-icon><Location /></el-icon><span>考勤统计</span>
          </el-menu-item>
        </template>

        <!-- 企业 -->
        <template v-if="userStore.roleId == 4">
          <el-menu-item index="/company-jobs">
            <el-icon><Briefcase /></el-icon><span>岗位管理</span>
          </el-menu-item>
          <el-menu-item index="/company-agreement">
            <el-icon><DocumentChecked /></el-icon><span>协议确认</span>
          </el-menu-item>
          <el-menu-item index="/company-interns">
            <el-icon><UserFilled /></el-icon><span>实习评价</span>
          </el-menu-item>
        </template>

        <!-- 管理员 -->
        <template v-if="userStore.roleId == 1">
          <el-menu-item index="/user-manage">
            <el-icon><User /></el-icon><span>用户账号管理</span>
          </el-menu-item>
          <el-menu-item index="/score-weight">
            <el-icon><Setting /></el-icon><span>成绩权重配置</span>
          </el-menu-item>
          <el-menu-item index="/logs">
            <el-icon><List /></el-icon><span>操作日志监控</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-drawer>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <div class="hamburger" @click="drawerVisible = true" v-if="isMobile">
            <el-icon size="24"><Fold /></el-icon>
          </div>
          <div class="breadcrumb hidden-xs-only">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="mobile-title visible-xs-only" v-if="isMobile">
            {{ $route.meta.title }}
          </div>
        </div>

        <div class="header-right">
          <div class="msg-bell" @click="router.push('/messages')">
             <el-badge :value="userStore.unreadCount" :hidden="userStore.unreadCount === 0" class="item">
               <el-icon size="22" color="#6b7280"><Bell /></el-icon>
             </el-badge>
          </div>
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="user-info">
              <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <span class="username hidden-xs-only">{{ userStore.userInfo?.realName || '用户' }}</span>
              <el-icon color="#9ca3af"><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu class="user-dropdown">
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  HomeFilled, List, Clock, EditPen, Checked, Briefcase,
  DocumentCopy, User, School, Location, CoffeeCup, DocumentChecked, UserFilled,
  Fold, CaretBottom, Bell, Setting
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isMobile = ref(false)
const drawerVisible = ref(false)

const checkScreen = () => {
  isMobile.value = window.innerWidth < 768
  if (!isMobile.value) drawerVisible.value = false
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}

onMounted(() => {
  checkScreen()
  window.addEventListener('resize', checkScreen)
  if(userStore.token) userStore.fetchUnreadInfo()
})

onUnmounted(() => {
  window.removeEventListener('resize', checkScreen)
})
</script>

<style scoped>
@media (max-width: 767px) { .hidden-xs-only { display: none !important; } }
@media (min-width: 768px) { .visible-xs-only { display: none !important; } }

.layout-container { height: 100vh; }
.aside { background-color: #fff; border-right: 1px solid #e5e7eb; display: flex; flex-direction: column; z-index: 10; box-shadow: 2px 0 8px rgba(0,0,0,0.02); }
.logo { height: 64px; display: flex; align-items: center; justify-content: center; gap: 10px; font-size: 18px; font-weight: 700; color: #4f46e5; border-bottom: 1px solid #f3f4f6; }
.mobile-logo { border-bottom: 1px solid #e5e7eb; }
.logo-icon { font-size: 24px; }
.custom-menu { border-right: none; padding: 10px; }
.header { height: 64px; background-color: #fff; border-bottom: 1px solid #e5e7eb; display: flex; align-items: center; justify-content: space-between; padding: 0 16px; box-shadow: 0 1px 2px 0 rgba(0, 0, 0, 0.05); z-index: 5; }
.header-left { display: flex; align-items: center; gap: 15px; }
.hamburger { cursor: pointer; padding: 5px; }
.mobile-title { font-size: 16px; font-weight: 600; color: #374151; }
.header-right { display: flex; align-items: center; gap: 16px; }
.msg-bell { cursor: pointer; display: flex; align-items: center; padding: 8px; border-radius: 50%; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 5px; }
.username { font-size: 14px; font-weight: 500; color: #374151; }
.main { background-color: #f9fafb; padding: 16px; }
.fade-transform-enter-active, .fade-transform-leave-active { transition: all 0.3s; }
.fade-transform-enter-from { opacity: 0; transform: translateX(-20px); }
.fade-transform-leave-to { opacity: 0; transform: translateX(20px); }
</style>