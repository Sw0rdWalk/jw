<template>
  <div class="page-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>我的考程日程</span>
          <el-button :icon="Refresh" circle @click="loadData" />
        </div>
      </template>

      <div v-if="examList.length === 0" class="empty-state">
        <el-empty description="暂无近期考试安排" />
      </div>

      <div v-else class="exam-timeline">
        <el-timeline>
          <el-timeline-item
            v-for="(exam, index) in examList"
            :key="index"
            :timestamp="exam.examDate + ' ' + exam.startTime"
            :type="getTimelineItemType(exam.examDate)"
            placement="top"
          >
            <el-card class="exam-card">
              <div class="exam-header">
                <div>
                  <div class="plan-name">{{ exam.planName }}</div>
                  <span class="course-name">{{ exam.courseName }}</span>
                </div>
                <el-tag :type="exam.examType === '闭卷' ? 'danger' : 'success'">{{ exam.examType }}</el-tag>
              </div>
              
              <div class="exam-details">
                <div class="detail-item">
                  <el-icon><Location /></el-icon>
                  <span>考场地点：<b>{{ exam.roomId }}</b></span>
                </div>
                <div class="detail-item">
                  <el-icon><Timer /></el-icon>
                  <span>考试时间：{{ exam.startTime }} ~ {{ exam.endTime }}</span>
                </div>
                
                <!-- 学生特有信息 -->
                <template v-if="role === 'STUDENT'">
                  <div class="detail-item mini-highlight">
                    <el-icon><User /></el-icon>
                    <span>我的座位：<b class="seat-badge">{{ exam.seatNumber }} 号</b></span>
                  </div>
                  <div class="detail-item">
                    <el-icon><Document /></el-icon>
                    <span>准考证号：{{ exam.ticketNumber }}</span>
                  </div>
                </template>

                <!-- 教师特有信息 -->
                <template v-else-if="role === 'TEACHER'">
                  <div class="detail-item highlight">
                    <el-icon><Coordinate /></el-icon>
                    <span v-if="exam.roleType === 'INVIGILATOR'">监考身份：<b>{{ exam.isChief ? '主考/巡考' : '普通监考' }}</b></span>
                    <span v-else>关联角色：<el-tag size="small" type="warning">授课教师</el-tag></span>
                  </div>
                </template>
              </div>

              <div class="exam-footer">
                <span class="exam-tip">请提前 15 分钟进入考场，并携带有效证件。</span>
              </div>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { Refresh, Location, Timer, User, Document, Coordinate } from '@element-plus/icons-vue'
import { getMyExams } from '@/api/exam'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const userStore = useUserStore()
const role = computed(() => userStore.userInfo?.role || localStorage.getItem('role'))
const examList = ref([])
const loading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyExams()
    examList.value = res.data
  } finally {
    loading.value = false
  }
}

const getTimelineItemType = (date) => {
  const today = dayjs().format('YYYY-MM-DD')
  if (date === today) return 'primary'
  if (dayjs(date).isBefore(today)) return 'info'
  return 'success'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container { padding: 20px; max-width: 900px; margin: 0 auto; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.empty-state { padding: 40px 0; }

.exam-card {
  border-left: 4px solid #409eff;
}

.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  .course-name { font-size: 18px; font-weight: bold; color: #303133; }
}

.exam-details {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  .detail-item {
    display: flex;
    align-items: center;
    gap: 8px;
    color: #606266;
    font-size: 14px;
    i { color: #909399; }
  }
}

.mini-highlight {
  background: #fdf6ec;
  padding: 4px 8px;
  border-radius: 4px;
  .seat-badge { color: #e6a23c; font-size: 16px; }
}

.highlight {
  color: #67c23a !important;
  b { color: #67c23a; }
}

.exam-footer {
  margin-top: 15px;
  padding-top: 10px;
  border-top: 1px dashed #ebeef5;
  .exam-tip { font-size: 12px; color: #909399; font-style: italic; }
}
.plan-name {
  font-size: 12px;
  color: #c0c4cc;
  margin-bottom: 4px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

@media (max-width: 768px) {
  .exam-details { grid-template-columns: 1fr; }
}
</style>
