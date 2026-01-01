<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6" v-for="(stat, index) in filteredStats" :key="index">
        <div class="stat-card" :style="{ background: stat.bg }">
          <div class="stat-icon">
            <el-icon size="40"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card class="quick-entry">
      <template #header>
        <div class="card-header">
          <span>快捷入口</span>
          <el-tag size="small" effect="dark" :type="roleTag.type">{{ roleTag.label }}视图</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="4" v-for="item in filteredEntries" :key="item.path">
          <div class="entry-item" @click="$router.push(item.path)">
            <el-icon size="32" :color="item.color">
              <component :is="item.icon" />
            </el-icon>
            <span>{{ item.name }}</span>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header><span>当前教学安排</span></template>
          <div class="semester-info">
            <el-descriptions :column="1" border>
              <el-descriptions-item label="当前学期">{{ semesterName }}</el-descriptions-item>
              <el-descriptions-item label="教学周数">{{ totalWeeks }} 周</el-descriptions-item>
              <el-descriptions-item label="学期进度">
                <el-progress 
                  :percentage="progressPercentage" 
                  :status="progressPercentage > 100 ? 'exception' : ''"
                />
              </el-descriptions-item>
              <el-descriptions-item label="当前时段">
                {{ todayStr }} (第 {{ currentWeek }} 周)
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header><span>系统身份信息</span></template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="姓名">{{ userStore.userInfo?.realName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="账号/学工号">{{ userStore.userInfo?.username || '-' }}</el-descriptions-item>
            <el-descriptions-item label="角色">{{ roleTag.label }}</el-descriptions-item>
            <el-descriptions-item label="系统版本">V1.2.0 (Stable)</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getDashboardStats } from '@/api/statistics'

const router = useRouter()
const userStore = useUserStore()
const role = computed(() => userStore.userInfo?.role)

// --- 统计数据 ---
const statsData = ref({})
const loading = ref(false)

const loadStats = async () => {
  loading.value = true
  try {
    const res = await getDashboardStats()
    statsData.value = res.data || {}
  } catch (e) {
    console.error('加载统计数据失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadStats()
})

// --- 时间逻辑处理 ---
const today = new Date()
const todayStr = today.toLocaleDateString()

// 设定学期：9月1日开学 - 次年1月10日放假
const startYear = today.getMonth() < 8 ? today.getFullYear() - 1 : today.getFullYear()
const startDate = new Date(startYear, 8, 1) // 8月1日 (注意月份从0开始)
const endDate = new Date(startYear + 1, 0, 10) // 1月10日

// 计算周数
const currentWeek = computed(() => {
  if (today < startDate) return "未开学"
  if (today > endDate) return "已放假"
  const diffTime = Math.abs(today - startDate)
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24 * 7))
})

const totalWeeks = computed(() => {
  const diffTime = Math.abs(endDate - startDate)
  return Math.ceil(diffTime / (1000 * 60 * 60 * 24 * 7))
})

const progressPercentage = computed(() => {
  if (today < startDate) return 0
  const total = endDate - startDate
  const current = today - startDate
  return Math.min(100, Math.round((current / total) * 100))
})

const semesterName = computed(() => `${startYear}-${startYear + 1} 第一学期`)

// --- 统计卡片过滤 ---
const filteredStats = computed(() => {
  const data = statsData.value
  if (role.value === 'STUDENT') {
    return [
      { label: '已选课程', value: `${data.courseCount || 0} 门`, icon: 'Reading', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: '当前学分', value: data.totalCredits || 0, icon: 'Ticket', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '平均绩点', value: data.averageGpa || 0, icon: 'TrendCharts', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
      { label: '待考科目', value: `${data.pendingExams || 0} 门`, icon: 'Bell', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' }
    ]
  } else if (role.value === 'TEACHER') {
    return [
      { label: '授课班级', value: `${data.classUnitCount || 0} 个`, icon: 'Grid', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '授课学生', value: `${data.studentCount || 0} 人`, icon: 'User', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { label: '本周课时', value: `${data.weeklyHours || 0} 节`, icon: 'Timer', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: '录入进度', value: `${data.scoreProgress || 0}%`, icon: 'EditPen', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
    ]
  } else {
    return [
      { label: '全校学生', value: data.studentCount?.toLocaleString() || '0', icon: 'User', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '在职教师', value: data.teacherCount?.toLocaleString() || '0', icon: 'Avatar', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { label: '开课总数', value: data.courseCount?.toLocaleString() || '0', icon: 'Reading', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: '活跃学院', value: data.collegeCount?.toLocaleString() || '0', icon: 'School', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
    ]
  }
})

// --- 快捷入口过滤 ---
const filteredEntries = computed(() => {
  const allEntries = [
    { name: '个人资料', path: '/profile', icon: 'Postcard', color: '#667eea', roles: ['STUDENT', 'TEACHER'] },
    { name: '学生管理', path: '/student', icon: 'User', color: '#667eea', roles: ['ADMIN'] },
    { name: '教师管理', path: '/teacher', icon: 'Avatar', color: '#f5576c', roles: ['ADMIN'] },
    { name: '课程管理', path: '/course', icon: 'Reading', color: '#4facfe', roles: ['ADMIN', 'TEACHER', 'STUDENT'] },
    { name: '成绩录入', path: '/score', icon: 'EditPen', color: '#43e97b', roles: ['TEACHER'] },
    { name: '成绩查询', path: '/score', icon: 'DataLine', color: '#43e97b', roles: ['STUDENT', 'ADMIN'] },
    { name: '在线选课', path: '/selection', icon: 'DocumentChecked', color: '#fa709a', roles: ['STUDENT'] },
    { name: '选课审核', path: '/selection', icon: 'List', color: '#fa709a', roles: ['ADMIN'] },
    { name: '我的请假', path: '/leave', icon: 'Calendar', color: '#E6A23C', roles: ['STUDENT', 'TEACHER'] },
    { name: '请假审批', path: '/leave-review', icon: 'Finished', color: '#E6A23C', roles: ['ADMIN'] },
    { name: '我的课表', path: '/schedule', icon: 'Grid', color: '#00CED1', roles: ['STUDENT', 'TEACHER'] },
    { name: '课表管理', path: '/schedule-admin', icon: 'SetUp', color: '#00CED1', roles: ['ADMIN'] }
  ]
  return allEntries.filter(e => e.roles.includes(role.value))
})

const roleTag = computed(() => {
  const map = { ADMIN: { label: '管理员', type: 'danger' }, TEACHER: { label: '教师', type: 'success' }, STUDENT: { label: '学生', type: '' } }
  return map[role.value] || { label: '访客', type: 'info' }
})
</script>

<style lang="scss" scoped>
.dashboard {
  /* Inherits glass variables if needed, though layout handles main bg */
  
  .stat-cards { 
    margin-bottom: 24px; 
  }
  
  .stat-card {
    padding: 32px; /* Enlarge padding */
    min-height: 140px; /* Force minimum height */
    border-radius: 20px; 
    color: #fff; 
    display: flex; 
    align-items: center; 
    justify-content: flex-start; /* Ensure content starts from left */
    gap: 24px;
    box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1); 
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    border: 1px solid rgba(255, 255, 255, 0.15);
    position: relative; /* Needed for absolute pseudo */
    z-index: 1; /* Ensure content is above glow */
    
    /* Glow effect using pseudo-element */
    &::before {
      content: '';
      position: absolute;
      top: 10px;
      left: 10px;
      right: 10px;
      bottom: -10px; /* Push glow down */
      background: inherit; /* Inherit the exact gradient from the parent! */
      filter: blur(20px);
      opacity: 0.4;
      z-index: -1;
      transition: all 0.3s ease;
      border-radius: 20px;
    }

    &:hover { 
      transform: translateY(-8px) scale(1.02); 
      /* box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2); Remove black shadow in favor of colored glow */
      
      &::before {
        opacity: 0.7; /* Stronger glow on hover */
        filter: blur(25px);
        bottom: -15px; /* Extend glow further down */
      }
    }
    
    .stat-icon { 
      background: rgba(255, 255, 255, 0.2); 
      padding: 18px; /* Larger icon area */
      border-radius: 16px;
      backdrop-filter: blur(5px);
      display: flex;
      align-items: center;
      justify-content: center;
      
      /* Target internal icon size if generic component doesn't scale effortlessly, 
         but el-icon size prop usually handles it. 
         We can scale the container slightly too. */
       min-width: 64px;
       min-height: 64px;
    }
    
    .stat-info { 
      display: flex;
      flex-direction: column;
      justify-content: center;
      
      .stat-value { 
        font-size: 40px; /* Larger font */
        font-weight: 800; 
        line-height: 1.1;
        text-shadow: 0 2px 4px rgba(0,0,0,0.1);
        letter-spacing: -0.5px;
      } 
      .stat-label { 
        font-size: 16px; 
        opacity: 0.9; 
        margin-top: 6px;
        letter-spacing: 0.5px;
        font-weight: 500;
      } 
    }
  }

  .quick-entry {
    /* Using global el-card override but adding specific padding */
    .el-card__body { padding: 30px; }
    
    .card-header { 
      display: flex; 
      justify-content: space-between; 
      align-items: center; 
      font-weight: 700; 
      font-size: 18px;
    }
    
    .entry-item {
      display: flex; 
      flex-direction: column; 
      align-items: center; 
      gap: 16px; 
      padding: 24px 12px; 
      cursor: pointer;
      border-radius: 12px; 
      transition: all 0.3s;
      
      &:hover { 
        background: rgba(236, 245, 255, 0.6); 
        transform: translateY(-5px); 
      }
      
      span { 
        font-size: 15px; 
        color: var(--text-secondary, #555); 
        font-weight: 500; 
      }
    }
  }
}
</style>