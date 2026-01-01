<template>
  <div class="page-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>考试计划管理</span>
          <el-button type="primary" @click="handleAddPlan"><el-icon><Plus /></el-icon> 新增考试计划</el-button>
        </div>
      </template>

      <div class="filter-bar">
        <el-select v-model="query.semesterId" placeholder="选择学期" clearable @change="handleSearch" style="width: 200px">
          <el-option v-for="s in semesterList" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
        </el-select>
        <el-button @click="handleSearch" type="primary" :icon="Search">搜索</el-button>
      </div>

      <el-table :data="planList" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="planName" label="计划名称" min-width="200" />
        <el-table-column prop="semesterId" label="所属学期" width="150" />
        <el-table-column label="起止日期" width="220">
          <template #default="{ row }">
            {{ row.startDate }} ~ {{ row.endDate }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link @click="openTaskManager(row)">编排科目</el-button>
            <el-button type="primary" link @click="handleEditPlan(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDeletePlan(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 考试计划对话框 -->
    <el-dialog v-model="planDialog.visible" :title="planDialog.isEdit ? '编辑考试计划' : '新增考试计划'" width="500px">
      <el-form :model="planForm" label-width="100px" :rules="planRules" ref="planFormRef">
        <el-form-item label="计划名称" prop="planName">
          <el-input v-model="planForm.planName" placeholder="如：2025-2026学期期末考试" />
        </el-form-item>
        <el-form-item label="所属学期" prop="semesterId">
          <el-select v-model="planForm.semesterId" placeholder="选择学期" style="width: 100%">
            <el-option v-for="s in semesterList" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试周期" prop="dateRange">
          <el-date-picker
            v-model="planForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="planForm.status" style="width: 100%">
            <el-option label="草稿" :value="1" />
            <el-option label="已发布" :value="2" />
            <el-option label="考试中" :value="3" />
            <el-option label="已结束" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="planForm.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="planDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submitPlan">提交</el-button>
      </template>
    </el-dialog>

    <!-- 考试任务（科目编排）抽屉 -->
    <el-drawer v-model="taskDrawer.visible" title="考试科目编排" size="60%">
      <div style="padding: 20px">
        <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
          <span>考试计划：<b>{{ taskDrawer.planName }}</b></span>
          <el-button type="warning" @click="handleInitTasks" :loading="taskDrawer.initLoading">
            <el-icon><Refresh /></el-icon> 智能同步本学期科目
          </el-button>
        </div>

        <el-table :data="taskList" border stripe>
          <el-table-column prop="courseId" label="课程代码" width="120" />
          <el-table-column prop="courseName" label="课程名称" min-width="150" />
          <el-table-column prop="examType" label="考试形式" width="100" />
          <el-table-column prop="duration" label="时长(分)" width="100" />
          <el-table-column label="状态" width="120" align="center">
            <template #default="{ row }">
              <el-tag :type="row.status === 2 ? 'success' : 'info'">
                {{ row.status === 2 ? '已排考' : '待编排' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleEditTask(row)">设置</el-button>
              <el-button type="success" link @click="openArrangementManager(row)">排考</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>

    <!-- 排考安排对话框 -->
    <el-dialog v-model="arrangeDialog.visible" :title="'排考管理 - ' + arrangeDialog.courseName" width="1000px">
      <div style="margin-bottom: 20px; display: flex; justify-content: space-between;">
        <el-button type="primary" @click="showAddArrangement"><el-icon><Plus /></el-icon> 添加考场</el-button>
        <el-button type="warning" @click="handleDistribute" :loading="arrangeDialog.distributeLoading">
          <el-icon><User /></el-icon> 自动分配学生座次
        </el-button>
      </div>
      
      <el-table :data="arrangementList" border>
        <el-table-column prop="roomId" label="教室" width="100" />

        <el-table-column prop="examDate" label="日期" width="120" />
        <el-table-column label="时间" width="150">
          <template #default="{ row }">
            {{ row.startTime }} - {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column label="座位分配" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.currentCount > 0 ? 'success' : 'info'">{{ row.currentCount }} / {{ row.capacity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="180">
          <template #default="{ row }">
            <el-button type="warning" link @click="openInvigilatorManager(row)">监考</el-button>
            <el-button type="danger" link @click="handleDeleteArrangement(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 监考管理对话框 (嵌套) -->
    <el-dialog v-model="invigDialog.visible" title="监考老师安排" width="600px" append-to-body>
      <div style="margin-bottom: 15px">
        <el-cascader
          v-model="invigForm.teacherIds"
          :options="teacherOptions"
          :props="{ multiple: true }"
          placeholder="按 学院 -> 老师 选择监考老师"
          style="width: 100%"
          collapse-tags
          clearable
        />
        <div style="margin-top: 10px; display: flex; justify-content: flex-end">
          <el-button type="primary" @click="submitInvigilators" :loading="invigDialog.submitLoading">保存监考安排</el-button>
        </div>
      </div>
      <el-table :data="invigilatorList" border size="small">
        <el-table-column prop="teacherId" label="工号" width="100" />
        <el-table-column label="姓名" width="120">
            <template #default="{ row }">
                <b>{{ getTeacherName(row.teacherId) }}</b>
            </template>
        </el-table-column>
        <el-table-column label="学院" min-width="120">
            <template #default="{ row }">
                {{ getTeacherCollege(row.teacherId) }}
            </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
            <template #default="{ row }">
                <el-button type="danger" link @click="handleDeleteInvigilator(row)">移除</el-button>
            </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 添加考场对话框 -->
    <el-dialog v-model="addArrangeDialog.visible" title="添加考场安排" width="500px" append-to-body>
      <el-form :model="arrangeForm" label-width="100px" :rules="arrangeRules" ref="arrangeFormRef">
        <el-form-item label="选择教室" prop="roomId">
          <el-select v-model="arrangeForm.roomId" placeholder="请选择教室" style="width: 100%">
            <el-option v-for="r in roomList" :key="r.roomId" :label="r.roomId + ' (' + r.capacity + '座)'" :value="r.roomId" />
          </el-select>
        </el-form-item>

        <el-form-item label="考试日期" prop="examDate">
          <el-date-picker v-model="arrangeForm.examDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="考试时间" prop="timeRange">
          <el-time-picker
            v-model="arrangeForm.timeRange"
            is-range
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="考场容量" prop="capacity">
          <el-input-number v-model="arrangeForm.capacity" :min="1" :max="200" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addArrangeDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submitArrangement">确定</el-button>
      </template>
    </el-dialog>

    <!-- 考试任务编辑对话框 -->
    <el-dialog v-model="taskDialog.visible" title="设置考试属性" width="400px">
      <el-form :model="taskForm" label-width="100px">
        <el-form-item label="课程">
          <el-input :value="taskForm.courseName" disabled />
        </el-form-item>
        <el-form-item label="考试形式">
          <el-select v-model="taskForm.examType" style="width: 100%">
            <el-option label="闭卷" value="闭卷" />
            <el-option label="开卷" value="开卷" />
            <el-option label="上机" value="上机" />
            <el-option label="面试" value="面试" />
          </el-select>
        </el-form-item>
        <el-form-item label="时长(分钟)">
          <el-input-number v-model="taskForm.duration" :min="30" :max="300" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总分">
          <el-input-number v-model="taskForm.totalScore" :precision="1" :step="0.5" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="taskDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="submitTask">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search, Refresh, User } from '@element-plus/icons-vue'
import { 
  getExamPlanPage, addExamPlan, updateExamPlan, deleteExamPlan, 
  initExamTasks, getExamTaskList, updateExamTask,
  getArrangements, addArrangement, deleteArrangement, distributeStudents,
  getInvigilators, addInvigilator, deleteInvigilator
} from '@/api/exam'
import { getSemesterList } from '@/api/semester'
import { getClassroomList } from '@/api/classroom'
import { getClassList } from '@/api/class'
import { getTeacherList } from '@/api/teacher'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const planList = ref([])
const total = ref(0)
const semesterList = ref([])
const query = reactive({ page: 1, size: 10, semesterId: '' })

const statusMap = {
  1: { label: '草稿', type: 'info' },
  2: { label: '已发布', type: 'primary' },
  3: { label: '考试中', type: 'warning' },
  4: { label: '已结束', type: 'success' }
}

const planDialog = reactive({ visible: false, isEdit: false })
const planForm = reactive({ planId: null, planName: '', semesterId: '', dateRange: [], status: 1, remark: '' })
const planFormRef = ref(null)

const planRules = {
  planName: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  semesterId: [{ required: true, message: '请选择学期', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择起止日期', trigger: 'change' }]
}

const taskDrawer = reactive({ visible: false, planId: null, planName: '', initLoading: false })
const taskList = ref([])

const taskDialog = reactive({ visible: false })
const taskForm = reactive({ taskId: null, courseName: '', examType: '闭卷', duration: 120, totalScore: 100.0 })

const arrangeDialog = reactive({ visible: false, taskId: null, courseName: '', distributeLoading: false })
const arrangementList = ref([])

const addArrangeDialog = reactive({ visible: false })
const arrangeForm = reactive({ taskId: null, roomId: '', targetClassId: '', targetClassId2: '', examDate: '', timeRange: [], capacity: 30 })
const arrangeFormRef = ref(null)
const roomList = ref([])
const classList = ref([])

const invigDialog = reactive({ visible: false, arrangementId: null, submitLoading: false })
const invigForm = reactive({ teacherIds: [] })
const invigilatorList = ref([])
const teacherOptions = ref([]) 
const allTeachers = ref([])

const arrangeRules = {
  roomId: [{ required: true, message: '请选择教室', trigger: 'change' }],
  targetClassId: [], // Optional now
  examDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
  timeRange: [{ required: true, message: '请选择时间范围', trigger: 'change' }]
}

onMounted(() => {
  getSemesterList().then(res => { semesterList.value = res.data })
  getClassroomList().then(res => { roomList.value = res.data })
  getClassList().then(res => { classList.value = res.data })
  getTeacherList().then(res => { 
    allTeachers.value = res.data
    const group = {}
    res.data.forEach(t => {
      const college = t.collegeName || '其他学院'
      if (!group[college]) group[college] = { label: '🏫 ' + college, value: college, children: [] }
      group[college].children.push({ label: t.teacherName + ' (' + t.teacherId + ')', value: t.teacherId })
    })
    teacherOptions.value = Object.values(group)
  })
  loadData()
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getExamPlanPage(query)
    planList.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  loadData()
}

const handleAddPlan = () => {
  planDialog.isEdit = false
  Object.assign(planForm, { planId: null, planName: '', semesterId: '', dateRange: [], status: 1, remark: '' })
  planDialog.visible = true
}

const handleEditPlan = (row) => {
  planDialog.isEdit = true
  Object.assign(planForm, {
    planId: row.planId,
    planName: row.planName,
    semesterId: row.semesterId,
    dateRange: [row.startDate, row.endDate],
    status: row.status,
    remark: row.remark
  })
  planDialog.visible = true
}

const submitPlan = async () => {
  if (!planFormRef.value) return
  await planFormRef.value.validate()
  const data = {
    ...planForm,
    startDate: planForm.dateRange[0],
    endDate: planForm.dateRange[1]
  }
  if (planDialog.isEdit) await updateExamPlan(data)
  else await addExamPlan(data)
  ElMessage.success('保存成功')
  planDialog.visible = false
  loadData()
}

const handleDeletePlan = (row) => {
  ElMessageBox.confirm(`确定删除计划【${row.planName}】吗？`, '警示', { type: 'warning' }).then(async () => {
    await deleteExamPlan(row.planId)
    ElMessage.success('删除成功')
    loadData()
  })
}

const openTaskManager = async (row) => {
  taskDrawer.planId = row.planId
  taskDrawer.planName = row.planName
  taskDrawer.visible = true
  loadTasks()
}

const loadTasks = async () => {
  const res = await getExamTaskList(taskDrawer.planId)
  taskList.value = res.data
}

const openArrangementManager = (task) => {
  arrangeDialog.taskId = task.taskId
  arrangeDialog.courseName = task.courseName
  arrangeDialog.visible = true
  loadArrangements()
}

const loadArrangements = async () => {
  const res = await getArrangements(arrangeDialog.taskId)
  arrangementList.value = res.data
}

const showAddArrangement = () => {
  const defaultCapacity = 30
  Object.assign(arrangeForm, { taskId: arrangeDialog.taskId, roomId: '', targetClassId: '', targetClassId2: '', examDate: '', timeRange: [], capacity: defaultCapacity })
  addArrangeDialog.visible = true
}

const submitArrangement = async () => {
  if (!arrangeFormRef.value) return
  await arrangeFormRef.value.validate()
  const data = {
    taskId: arrangeForm.taskId,
    roomId: arrangeForm.roomId,
    targetClassId: arrangeForm.targetClassId,
    targetClassId2: arrangeForm.targetClassId2,
    examDate: arrangeForm.examDate,
    startTime: arrangeForm.timeRange[0],
    endTime: arrangeForm.timeRange[1],
    capacity: arrangeForm.capacity
  }
  await addArrangement(data)
  ElMessage.success('添加成功')
  addArrangeDialog.visible = false
  loadArrangements()
  loadTasks()
}

const handleDeleteArrangement = (row) => {
  ElMessageBox.confirm('确定删除该考场安排吗？', '提示', { type: 'warning' }).then(async () => {
    await deleteArrangement(row.arrangementId)
    ElMessage.success('已删除')
    loadArrangements()
    loadTasks()
  })
}

const handleDistribute = async () => {
  arrangeDialog.distributeLoading = true
  try {
    await distributeStudents(arrangeDialog.taskId)
    ElMessage.success('座次分配成功！')
    loadArrangements()
  } finally {
    arrangeDialog.distributeLoading = false
  }
}

const handleInitTasks = async () => {
  taskDrawer.initLoading = true
  try {
    await initExamTasks(taskDrawer.planId)
    ElMessage.success('已根据本学期课程初始化考试任务')
    loadTasks()
  } finally {
    taskDrawer.initLoading = false
  }
}

const handleEditTask = (task) => {
  Object.assign(taskForm, {
    taskId: task.taskId,
    courseName: task.courseName,
    examType: task.examType,
    duration: task.duration,
    totalScore: task.totalScore
  })
  taskDialog.visible = true
}

const submitTask = async () => {
  await updateExamTask(taskForm)
  ElMessage.success('设置已保存')
  taskDialog.visible = false
  loadTasks()
}

const openInvigilatorManager = (row) => {
  invigDialog.arrangementId = row.arrangementId
  invigDialog.visible = true
  invigForm.teacherIds = []
  loadInvigilators()
}

const loadInvigilators = async () => {
    const res = await getInvigilators(invigDialog.arrangementId)
    invigilatorList.value = res.data
}

const getTeacherName = (id) => {
    return allTeachers.value.find(t => t.teacherId === id)?.teacherName || id
}

const getTeacherCollege = (id) => {
    return allTeachers.value.find(t => t.teacherId === id)?.collegeName || '-'
}

const getClassName = (id) => {
    if (!id) return '-'
    return classList.value.find(c => c.classId === id)?.className || id
}

const submitInvigilators = async () => {
    if (invigForm.teacherIds.length === 0) return
    invigDialog.submitLoading = true
    try {
        for (const ids of invigForm.teacherIds) {
            const teacherId = ids[ids.length - 1]
            // 避免重复添加
            if (invigilatorList.value.find(item => item.teacherId === teacherId)) continue
            
            await addInvigilator({
                arrangementId: invigDialog.arrangementId,
                teacherId: teacherId,
                isChief: 0
            })
        }
        ElMessage.success('监考安排已更新')
        invigForm.teacherIds = []
        loadInvigilators()
    } finally {
        invigDialog.submitLoading = false
    }
}

const handleDeleteInvigilator = async (row) => {
    await deleteInvigilator(row.invigilatorId)
    ElMessage.success('已移除')
    loadInvigilators()
}
</script>

<style scoped>
/* Inheriting global page-container and glass styles */

.card-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  font-weight: 700;
  font-size: 18px;
}

.filter-bar { 
  margin-bottom: 24px; 
  display: flex; 
  gap: 12px; 
  align-items: center;
  /* Can add a subtle glass backing to filter bar if desired, 
     but standard inputs on the page container usually look fine. 
     Let's keep it simple. */
}

/* Enhancing Table within Card */
:deep(.el-table) {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.pagination { 
  margin-top: 24px; 
  display: flex; 
  justify-content: flex-end; 
}
</style>
