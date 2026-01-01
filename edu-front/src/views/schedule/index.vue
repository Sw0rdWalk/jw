<template>
  <div class="schedule-page">
    <el-card class="schedule-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <span class="title">我的日程安排</span>
            <el-button :icon="Refresh" circle size="small" @click="loadSchedule" />
          </div>
          <el-select v-model="semesterId" placeholder="选择学期" style="width: 220px" @change="loadSchedule">
            <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
          </el-select>
        </div>
      </template>

      <!-- 周切换导航 -->
      <div class="week-nav">
        <div class="nav-left">
          <el-button-group>
            <el-button :icon="ArrowLeft" size="small" @click="prevWeek" />
            <el-button :icon="ArrowRight" size="small" @click="nextWeek" />
          </el-button-group>
          <el-button size="small" @click="goToday" style="margin-left: 10px">今天</el-button>
        </div>
        <div class="week-date">{{ weekRangeText }}</div>
        <div class="view-tabs">
          <el-radio-group v-model="viewType" size="small">
            <el-radio-button value="week">周</el-radio-button>
          </el-radio-group>
        </div>
      </div>

      <!-- 课表网格 -->
      <div class="schedule-grid" v-loading="loading">
        <table class="calendar-table">
          <thead>
            <tr>
              <th class="time-header"></th>
              <th v-for="(day, idx) in weekDays" :key="idx" class="day-header" :class="{ 'is-today': isToday(day.date), 'is-vacation-header': !isDateInSemester(day.date) && role !== 'ADMIN' }">
                <div class="day-name">{{ day.name }}</div>
                <div class="day-date">
                  {{ day.dateStr }}
                  <span v-if="!isDateInSemester(day.date) && role !== 'ADMIN'" class="vacation-badge">假期</span>
                </div>
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="section in sectionTimes" :key="section.id">
              <td class="time-cell">
                <div class="section-label">第{{ section.id }}节</div>
                <div class="time-range">{{ section.time }}</div>
              </td>
              <td v-for="(day, idx) in weekDays" :key="idx" class="schedule-cell" :class="{ 'is-today': isToday(day.date) }">
                <template v-if="isDateInSemester(day.date) || role === 'ADMIN'">
                  <div 
                    v-for="item in getCellSchedule(day.weekday, section.id)" 
                    :key="item.id" 
                    class="course-block"
                    :style="{ 
                      backgroundColor: getColor(item.courseId),
                      height: `${(item.endSection - item.startSection + 1) * 60 - 8}px`
                    }"
                  >
                    <div class="course-title">{{ item.courseName }}</div>
                    <div class="course-detail" v-if="item.className">
                      <span>👥 {{ item.className }}</span>
                    </div>
                    <div class="course-detail">
                      <span>📍 {{ item.roomName || '待定' }}</span>
                    </div>
                    <div class="course-detail" v-if="role !== 'TEACHER'">
                      <span>👨‍🏫 {{ item.teacherName }}</span>
                    </div>
                    <div class="course-week">{{ item.weekText }}</div>
                  </div>
                </template>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 空状态 -->
      <el-empty v-if="!loading && scheduleData.length === 0" description="暂无课程安排" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getStudentSchedule, getTeacherSchedule } from '@/api/schedule'
import { getSemesterList } from '@/api/semester'
import { useUserStore } from '@/stores/user'
import { Refresh, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'

const userStore = useUserStore()
const role = computed(() => userStore.userInfo?.role)

const loading = ref(false)
const semesters = ref([])
const semesterId = ref('')
const scheduleData = ref([])
const currentSemester = ref(null)
const viewType = ref('week')
const currentDate = ref(new Date())

// 节次时间对照
const sectionTimes = [
  { id: 1, time: '08:00-08:45' },
  { id: 2, time: '08:55-09:40' },
  { id: 3, time: '10:00-10:45' },
  { id: 4, time: '10:55-11:40' },
  { id: 5, time: '14:00-14:45' },
  { id: 6, time: '14:55-15:40' },
  { id: 7, time: '16:00-16:45' },
  { id: 8, time: '16:55-17:40' },
  { id: 9, time: '19:00-19:45' },
  { id: 10, time: '19:55-20:40' },
  { id: 11, time: '20:50-21:35' },
  { id: 12, time: '21:45-22:30' }
]

const dayNameMap = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

// 计算当前周的日期
const weekDays = computed(() => {
  const curr = new Date(currentDate.value)
  const day = curr.getDay()
  const diff = day === 0 ? -6 : 1 - day // 周一开始
  const monday = new Date(curr)
  monday.setDate(curr.getDate() + diff)
  
  const days = []
  for (let i = 0; i < 7; i++) {
    const d = new Date(monday)
    d.setDate(monday.getDate() + i)
    days.push({
      name: dayNameMap[d.getDay()],
      date: d,
      dateStr: `${d.getMonth() + 1}/${d.getDate()}`,
      weekday: d.getDay() === 0 ? 7 : d.getDay()
    })
  }
  return days
})

const weekRangeText = computed(() => {
  const days = weekDays.value
  if (days.length < 7) return ''
  const start = days[0].date
  const end = days[6].date
  return `${start.getFullYear()}年${start.getMonth() + 1}月${start.getDate()}日 - ${end.getMonth() + 1}月${end.getDate()}日`
})

const isToday = (date) => {
  const today = new Date()
  return date.getFullYear() === today.getFullYear() &&
         date.getMonth() === today.getMonth() &&
         date.getDate() === today.getDate()
}

const prevWeek = () => {
  currentDate.value = new Date(currentDate.value.setDate(currentDate.value.getDate() - 7))
}

const nextWeek = () => {
  currentDate.value = new Date(currentDate.value.setDate(currentDate.value.getDate() + 7))
}

const goToday = () => {
  currentDate.value = new Date()
}

// 颜色映射
const colorMap = {}
const colors = ['#5B9BD5', '#70AD47', '#FFC000', '#ED7D31', '#7030A0', '#00B0F0', '#FF6B6B', '#4ECDC4']
let colorIndex = 0

const getColor = (courseId) => {
  if (!colorMap[courseId]) {
    colorMap[courseId] = colors[colorIndex % colors.length]
    colorIndex++
  }
  return colorMap[courseId]
}

const getCellSchedule = (weekday, section) => {
  return scheduleData.value.filter(item => 
    item.dayOfWeek === weekday && 
    item.startSection === section
  )
}

// 解析日期（兼容字符串和数组格式）
const parseDate = (dateValue) => {
  if (!dateValue) return null
  // 如果是数组格式 [2025, 9, 1]
  if (Array.isArray(dateValue)) {
    return new Date(dateValue[0], dateValue[1] - 1, dateValue[2])
  }
  // 如果是字符串格式
  return new Date(dateValue)
}

// 判断指定日期是否在任何学期范围内
const isDateInSemester = (date) => {
  if (semesters.value.length === 0) return false
  const d = new Date(date)
  d.setHours(0, 0, 0, 0)
  
  return semesters.value.some(s => {
    const start = parseDate(s.startDate)
    const end = parseDate(s.endDate)
    if (!start || !end) return false
    return d >= start && d <= end
  })
}

// 判断当前显示的这一周是否全部都在假期中
const isWeekInVacation = computed(() => {
  return weekDays.value.every(day => !isDateInSemester(day.date))
})

const formatDate = (dateValue) => {
  const d = parseDate(dateValue)
  if (!d) return ''
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`
}

const loadSemesters = async () => {
  try {
    const res = await getSemesterList()
    semesters.value = res.data || []
    const current = semesters.value.find(s => s.isCurrent)
    if (current) {
      semesterId.value = current.semesterId
      currentSemester.value = current
    } else if (semesters.value.length > 0) {
      semesterId.value = semesters.value[0].semesterId
      currentSemester.value = semesters.value[0]
    }
    if (semesterId.value) {
      loadSchedule()
    }
  } catch (e) {
    console.error(e)
  }
}

const loadSchedule = async () => {
  if (!semesterId.value) return
  
  // 同步更新当前选中的学期对象
  currentSemester.value = semesters.value.find(s => s.semesterId === semesterId.value) || null
  
  loading.value = true
  try {
    let res
    if (role.value === 'STUDENT') {
      res = await getStudentSchedule(semesterId.value)
    } else if (role.value === 'TEACHER') {
      res = await getTeacherSchedule(semesterId.value)
    }
    scheduleData.value = res?.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadSemesters()
})
</script>

<style scoped>
/* Glassmorphism update */
.page-container {
  /* Inherits glass style from index.scss */
  background: var(--glass-bg, rgba(255, 255, 255, 0.45));
}

.control-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.week-nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  margin-bottom: 16px;
}

.week-date {
  font-size: 20px;
  font-weight: 700;
  color: #2c3e50;
  letter-spacing: 0.5px;
}

/* Schedule Table Styling */
.schedule-grid {
  overflow-x: auto;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05); /* Slight shadow for the whole grid */
  background: rgba(255,255,255,0.4);
}

.calendar-table {
  width: 100%;
  border-collapse: collapse; /* Ensure borders collapse for clean lines */
  border-spacing: 0;
  table-layout: fixed;
}

.calendar-table th, 
.calendar-table td {
  border: 1px solid rgba(0,0,0,0.1); /* Explicit border color */
  text-align: center;
  padding: 8px; /* Default padding */
}

/* Header Styling */
.time-header {
  width: 80px;
  background: rgba(236, 245, 255, 0.5);
}

.day-header {
  padding: 16px 8px;
  background: rgba(255,255,255,0.5);
  font-weight: 600;
  color: #444;
}

.day-header.is-today {
  background: rgba(236, 245, 255, 0.8);
  color: #409eff;
}

.day-name {
  font-size: 16px;
  margin-bottom: 6px;
  font-weight: 700;
}

.day-date {
  font-size: 14px;
  color: inherit;
  opacity: 0.9;
}

/* Time Clumn */
.time-cell {
  background: rgba(250, 250, 250, 0.5);
  vertical-align: middle;
  padding: 10px;
}

.section-label {
  font-weight: 700;
  font-size: 14px;
  margin-bottom: 4px;
}

.time-range {
  font-size: 12px;
  color: #888;
}

.schedule-cell {
  height: 100px;
  padding: 4px;
  vertical-align: top;
  position: relative;
  transition: background 0.3s;
}

.schedule-cell:hover {
  background: rgba(255,255,255,0.3);
}

.schedule-cell.is-today {
  background: rgba(236, 245, 255, 0.4);
}

/* Course Block Styling */
.course-block {
  padding: 8px 10px;
  border-radius: 8px;
  color: #fff;
  font-size: 12px;
  box-shadow: 0 4px 8px rgba(0,0,0,0.1);
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255,255,255,0.2);
  /* height is dynamic inline */
  display: flex;
  flex-direction: column;
  justify-content: center;
  margin-bottom: 4px;

  position: relative;
  overflow: visible; /* Allow glow to spill out */
  z-index: 1;

  /* Glow pseudo element */
  &::before {
    content: '';
    position: absolute;
    top: 5px; left: 5px; right: 5px; bottom: 5px;
    background: inherit; /* Magic: inherits the specific color of this block */
    filter: blur(12px);
    opacity: 0.4;
    z-index: -1;
    border-radius: inherit;
    transition: all 0.3s ease;
  }
}

.course-block:hover {
  transform: translateY(-4px) scale(1.05);
  box-shadow: 0 8px 16px rgba(0,0,0,0.1);
  z-index: 10;
  
  &::before {
    opacity: 0.7;
    filter: blur(16px);
    top: 0; left: 0; right: 0; bottom: -5px;
  }
}

.course-title {
  font-weight: 700;
  font-size: 13px;
  margin-bottom: 4px;
  white-space: normal;
  line-height: 1.3;
}

.course-detail {
  font-size: 11px;
  opacity: 0.95;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.course-week {
  font-size: 10px;
  opacity: 0.85;
  margin-top: 4px;
  display: block;
}

.vacation-alert {
  margin-bottom: 24px;
}

.vacation-badge {
  display: inline-block;
  padding: 2px 6px;
  background-color: #fcece8;
  color: #f56c6c;
  font-size: 10px;
  border-radius: 4px;
  margin-left: 6px;
  font-weight: 600;
}
</style>

