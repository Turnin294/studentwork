import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'jobs',
        name: 'JobMarket',
        component: () => import('@/views/student/JobMarket.vue'),
        meta: { title: '岗位大厅', icon: 'List' }
      },
      {
        path: 'apply-history',
        name: 'ApplyHistory',
        component: () => import('@/views/student/ApplyHistory.vue'),
        meta: { title: '我的申请', icon: 'Clock' }
      },
      {
        path: 'reports',
        name: 'WeeklyReport',
        component: () => import('@/views/student/WeeklyReport.vue'),
        meta: { title: '我的周报', icon: 'EditPen' }
      },
      {
        path: 'audit',
        name: 'AuditWorkbench',
        component: () => import('@/views/teacher/AuditWorkbench.vue'),
        meta: { title: '审批台', icon: 'Checked' }
      },
      {
        path: 'job-manage',
        name: 'JobManagement',
        component: () => import('@/views/teacher/JobManagement.vue'),
        meta: { title: '岗位管理', icon: 'Briefcase' }
      },
      {
        path: 'student-reports',
        name: 'StudentReports',
        component: () => import('@/views/teacher/StudentReports.vue'),
        meta: { title: '周报查阅', icon: 'DocumentCopy' }
      },
      {
        path: 'user-manage',
        name: 'UserManagement',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'logs',
        name: 'LogManagement',
        component: () => import('@/views/admin/LogManagement.vue'),
        meta: { title: '操作日志', icon: 'List' }
      },
      {
        path: 'score-weight',
        name: 'ScoreWeightConfig',
        component: () => import('@/views/admin/ScoreWeightConfig.vue'),
        meta: { title: '权重配置', icon: 'Setting' }
      },
      {
        path: 'messages',
        name: 'MessageList',
        component: () => import('@/views/common/MessageList.vue'),
        meta: { title: '消息中心', icon: 'Bell' }
      },
      {
        path: 'profile',
        name: 'UserProfile',
        component: () => import('@/views/profile/UserProfile.vue'),
        meta: { title: '个人中心', icon: 'User' }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('@/views/student/Attendance.vue'),
        meta: { title: '实习考勤', icon: 'Location' }
      },
      {
        path: 'my-leaves',
        name: 'MyLeaves',
        component: () => import('@/views/student/MyLeaves.vue'),
        meta: { title: '请假申请', icon: 'CoffeeCup' }
      },
      {
        path: 'leave-audit',
        name: 'LeaveAudit',
        component: () => import('@/views/teacher/LeaveAudit.vue'),
        meta: { title: '请假审批', icon: 'CoffeeCup' }
      },
      {
        path: 'agreement',
        name: 'MyAgreement',
        component: () => import('@/views/student/MyAgreement.vue'),
        meta: { title: '三方协议', icon: 'DocumentChecked' }
      },
      {
        path: 'agreement-audit',
        name: 'AgreementAudit',
        component: () => import('@/views/teacher/AgreementAudit.vue'),
        meta: { title: '协议审核', icon: 'DocumentChecked' }
      },
      {
        path: 'attendance-stats',
        name: 'AttendanceStats',
        component: () => import('@/views/teacher/AttendanceStats.vue'),
        meta: { title: '考勤统计', icon: 'Location' }
      },
      // 企业端路由
      {
        path: 'company-jobs',
        name: 'CompanyJobs',
        component: () => import('@/views/teacher/JobManagement.vue'), // 复用岗位管理
        meta: { title: '岗位管理', icon: 'Briefcase' }
      },
      {
        path: 'company-agreement',
        name: 'CompanyAgreement',
        component: () => import('@/views/company/AgreementConfirm.vue'),
        meta: { title: '协议确认', icon: 'DocumentChecked' }
      },
      {
        path: 'company-interns',
        name: 'CompanyInterns',
        component: () => import('@/views/company/InternManage.vue'),
        meta: { title: '实习生管理', icon: 'UserFilled' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (!token) {
      next('/login')
    } else {
      next()
    }
  }
})

export default router
