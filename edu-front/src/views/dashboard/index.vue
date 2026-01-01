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
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const role = computed(() => userStore.userInfo?.role)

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

// --- 模拟数据 (生产环境应从 API 获取) ---
const mockData = {
  courseCount: 8,
  averageGpa: 3.85
}

// --- 统计卡片过滤 ---
const filteredStats = computed(() => {
  if (role.value === 'STUDENT') {
    return [
      { label: '已选课程', value: `${mockData.courseCount} 门`, icon: 'Reading', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: '当前学分', value: (mockData.courseCount * 2.5).toFixed(1), icon: 'Ticket', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '平均绩点', value: mockData.averageGpa, icon: 'TrendCharts', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
      { label: '待考科目', value: Math.floor(mockData.courseCount * 0.4) + ' 门', icon: 'Bell', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' }
    ]
  } else if (role.value === 'TEACHER') {
    return [
      { label: '授课班级', value: '3 个', icon: 'Grid', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '授课学生', value: '142 人', icon: 'User', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { label: '本周课时', value: '8 节', icon: 'Timer', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: '录入进度', value: '85%', icon: 'EditPen', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
    ]
  } else {
    return [
      { label: '全校学生', value: '2,840', icon: 'User', bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
      { label: '在职教师', value: '215', icon: 'Avatar', bg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { label: '开课总数', value: '452', icon: 'Reading', bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { label: '活跃学院', value: '12', icon: 'School', bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' }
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
    { name: '选课审核', path: '/selection', icon: 'List', color: '#fa709a', roles: ['ADMIN'] }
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
  padding: 20px;
  background-color: #f8f9fa;
  .stat-cards { margin-bottom: 25px; }
  .stat-card {
    padding: 25px; border-radius: 12px; color: #fff; display: flex; align-items: center; gap: 20px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08); transition: transform 0.3s;
    &:hover { transform: translateY(-5px); }
    .stat-icon { background: rgba(255, 255, 255, 0.25); padding: 12px; border-radius: 10px; }
    .stat-info { .stat-value { font-size: 28px; font-weight: 800; } .stat-label { font-size: 14px; opacity: 0.9; } }
  }
  .quick-entry {
    border-radius: 12px;
    .card-header { display: flex; justify-content: space-between; align-items: center; font-weight: bold; }
    .entry-item {
      display: flex; flex-direction: column; align-items: center; gap: 12px; padding: 20px 10px; cursor: pointer;
      border-radius: 10px; transition: all 0.3s;
      &:hover { background: #f0f7ff; transform: scale(1.05); }
      span { font-size: 14px; color: #555; font-weight: 500; }
    }
  }
}
</style>