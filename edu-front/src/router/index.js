import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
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
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'college',
        name: 'College',
        component: () => import('@/views/college/index.vue'),
        meta: { title: '学院管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'major',
        name: 'Major',
        component: () => import('@/views/major/index.vue'),
        meta: { title: '专业管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'semester',
        name: 'Semester',
        component: () => import('@/views/semester/index.vue'),
        meta: { title: '学期管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'classroom',
        name: 'Classroom',
        component: () => import('@/views/classroom/index.vue'),
        meta: { title: '教室管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'teacher',
        name: 'Teacher',
        component: () => import('@/views/teacher/index.vue'),
        meta: { title: '教师管理', roles: ['ADMIN'] }
      },
      {
        path: 'student',
        name: 'Student',
        // 【注意】如果你的文件在 views/person/student/index.vue，这里要改成 '@/views/person/student/index.vue'
        component: () => import('@/views/student/index.vue'),
        meta: { title: '学生管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'class',
        name: 'Class',
        component: () => import('@/views/class/index.vue'),
        meta: { title: '班级管理', roles: ['ADMIN', 'TEACHER'] }
      },
      {
        path: 'course',
        name: 'Course',
        component: () => import('@/views/course/index.vue'),
        meta: { title: '课程管理', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'selection',
        name: 'Selection',
        component: () => import('@/views/selection/index.vue'),
        meta: { title: '选课管理', roles: ['ADMIN', 'STUDENT', 'TEACHER'] }
      },
      {
        path: 'leave',
        name: 'Leave',
        component: () => import('@/views/leave/index.vue'),
        meta: { title: '我的请假', roles: ['STUDENT', 'TEACHER'] }
      },
      {
        path: 'leave-review',
        name: 'LeaveReview',
        component: () => import('@/views/leave/review.vue'),
        meta: { title: '请假审批', roles: ['ADMIN'] }
      },
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('@/views/schedule/index.vue'),
        meta: { title: '我的课表', roles: ['STUDENT', 'TEACHER'] }
      },
      {
        path: 'schedule-admin',
        name: 'ScheduleAdmin',
        component: () => import('@/views/schedule/admin.vue'),
        meta: { title: '课表管理', roles: ['ADMIN'] }
      },
      {
        path: 'score',
        name: 'Score',
        component: () => import('@/views/score/index.vue'),
        meta: { title: '成绩管理', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人资料', roles: ['ADMIN', 'TEACHER', 'STUDENT'] }
      },
      {
        path: 'exam-admin',
        name: 'ExamAdmin',
        component: () => import('@/views/exam/admin.vue'),
        meta: { title: '考试计划管理', roles: ['ADMIN'] }
      },
      {
        path: 'exam-schedule',
        name: 'ExamSchedule',
        component: () => import('@/views/exam/schedule.vue'),
        meta: { title: '我的考程', roles: ['STUDENT', 'TEACHER'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 教务管理系统` : '教务管理系统'

  const userStore = useUserStore()
  const token = userStore.token || localStorage.getItem('token') // 双重检查
  // 核心修正：确保 role 能拿到
  const userRole = userStore.userInfo?.role || localStorage.getItem('role')

  if (to.path === '/login') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    // 如果页面定义了 roles，且当前用户角色不在其中
    if (to.meta.roles && userRole && !to.meta.roles.includes(userRole)) {
      ElMessage.error(`您的角色(${userRole})无权访问该页面`)
      next('/dashboard')
    } else {
      next()
    }
  }
})

export default router