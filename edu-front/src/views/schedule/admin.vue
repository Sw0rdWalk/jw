<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>课表管理</span>
          <el-button type="primary" @click="openAddDialog"><el-icon><Plus /></el-icon> 添加排课</el-button>
        </div>
      </template>

      <!-- 筛选条件 -->
      <el-form :inline="true" class="filter-form">
        <el-form-item label="学期">
          <el-select v-model="filter.semesterId" placeholder="选择学期" style="width: 180px" @change="loadSchedule">
            <el-option v-for="s in semesters" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
          </el-select>
        </el-form-item>
        <el-form-item label="学院">
          <el-select v-model="filter.collegeId" placeholder="全部学院" clearable style="width: 150px" @change="onCollegeChange">
            <el-option v-for="c in colleges" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="filter.majorId" placeholder="全部专业" clearable style="width: 150px" @change="onMajorChange" :disabled="!filter.collegeId">
            <el-option v-for="m in filteredMajors" :key="m.majorId" :label="m.majorName" :value="m.majorId" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="filter.classId" placeholder="全部班级" clearable style="width: 150px" @change="loadClassSchedule" :disabled="!filter.majorId">
            <el-option v-for="c in filteredClasses" :key="c.classId" :label="c.className" :value="c.classId" />
          </el-select>
        </el-form-item>
      </el-form>

      <!-- 课表列表 -->
      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="dayOfWeekText" label="星期" width="80" align="center" />
        <el-table-column prop="sectionText" label="节次" width="100" align="center" />
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        <el-table-column prop="className" label="班级" width="120" />
        <el-table-column prop="teacherName" label="教师" width="100" />
        <el-table-column prop="roomName" label="教室" width="120" />
        <el-table-column prop="weekText" label="周次" width="100" align="center" />
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑排课' : '添加排课'" width="550px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程" prop="courseId">
          <el-select v-model="form.courseId" placeholder="选择课程" style="width: 100%" filterable @change="onFormCourseChange">
            <el-option v-for="c in courseList" :key="c.courseId" :label="c.courseName" :value="c.courseId" />
          </el-select>
        </el-form-item>
        <el-form-item label="教师" prop="teacherId">
          <el-select v-model="form.teacherId" placeholder="选择教师" style="width: 100%" filterable :disabled="!form.courseId">
            <el-option v-for="t in filteredFormTeachers" :key="t.teacherId" :label="t.teacherName" :value="t.teacherId" />
          </el-select>
        </el-form-item>
        <!-- classId removed: class is now derived from class_unit (教学班) -->
        <el-form-item label="星期" prop="dayOfWeek">
          <el-select v-model="form.dayOfWeek" placeholder="选择星期" style="width: 100%">
            <el-option v-for="d in 7" :key="d" :label="dayNames[d]" :value="d" />
          </el-select>
        </el-form-item>
        <el-form-item label="节次" required>
          <el-col :span="11">
            <el-form-item prop="startSection">
              <el-select v-model="form.startSection" placeholder="开始节次">
                <el-option v-for="s in 12" :key="s" :label="`第${s}节`" :value="s" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="2" style="text-align: center">至</el-col>
          <el-col :span="11">
            <el-form-item prop="endSection">
              <el-select v-model="form.endSection" placeholder="结束节次">
                <el-option v-for="s in 12" :key="s" :label="`第${s}节`" :value="s" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-form-item>
        <el-form-item label="教室" prop="roomId">
          <el-select v-model="form.roomId" placeholder="选择教室" style="width: 100%" filterable>
            <el-option v-for="r in classrooms" :key="r.roomId" :label="r.roomName" :value="r.roomId" />
          </el-select>
        </el-form-item>
        <el-form-item label="周次" required>
          <el-col :span="11">
            <el-input-number v-model="form.weekStart" :min="1" :max="20" style="width: 100%" />
          </el-col>
          <el-col :span="2" style="text-align: center">至</el-col>
          <el-col :span="11">
            <el-input-number v-model="form.weekEnd" :min="1" :max="20" style="width: 100%" />
          </el-col>
        </el-form-item>
        <el-form-item label="周类型">
          <el-radio-group v-model="form.weekType">
            <el-radio value="ALL">全部</el-radio>
            <el-radio value="ODD">单周</el-radio>
            <el-radio value="EVEN">双周</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getAllSchedules, getClassSchedule, addSchedule, updateSchedule, deleteSchedule } from '@/api/schedule'
import { getSemesterList } from '@/api/semester'
import { getCollegeList } from '@/api/college'
import { getMajorList } from '@/api/major'
import { getClassList } from '@/api/class'
import { getClassroomList } from '@/api/classroom'
import { getCourseList } from '@/api/course'
import { getTeacherList } from '@/api/teacher'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

const semesters = ref([])
const colleges = ref([])
const majors = ref([])
const classes = ref([])
const classrooms = ref([])
const courseList = ref([])
const formTeachers = ref([])
const tableData = ref([])

const dayNames = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']

const filter = reactive({
  semesterId: '',
  collegeId: '',
  majorId: '',
  classId: ''
})

const form = reactive({
  id: null,
  courseId: '',
  teacherId: '',
  // classId removed - now uses unitId from class_unit
  dayOfWeek: null,
  startSection: null,
  endSection: null,
  roomId: '',
  weekStart: 1,
  weekEnd: 18,
  weekType: 'ALL',
  semesterId: ''
})

const rules = {
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  teacherId: [{ required: true, message: '请选择教师', trigger: 'change' }],
  // classId rule removed
  dayOfWeek: [{ required: true, message: '请选择星期', trigger: 'change' }],
  startSection: [{ required: true, message: '请选择开始节次', trigger: 'change' }],
  endSection: [{ required: true, message: '请选择结束节次', trigger: 'change' }],
  roomId: [{ required: true, message: '请选择教室', trigger: 'change' }]
}

const filteredMajors = computed(() => majors.value.filter(m => m.collegeId === filter.collegeId))
const filteredClasses = computed(() => classes.value.filter(c => c.majorId === filter.majorId))
const filteredFormTeachers = ref([])

const initData = async () => {
  const [semRes, colRes, majRes, clsRes, roomRes, courRes, teachRes] = await Promise.all([
    getSemesterList(),
    getCollegeList(),
    getMajorList(),
    getClassList(),
    getClassroomList(),
    getCourseList(),
    getTeacherList()
  ])
  semesters.value = semRes.data || []
  colleges.value = colRes.data || []
  majors.value = majRes.data || []
  classes.value = clsRes.data || []
  classrooms.value = roomRes.data || []
  courseList.value = courRes.data || []
  formTeachers.value = teachRes.data || []
  
  const current = semesters.value.find(s => s.isCurrent)
  if (current) filter.semesterId = current.semesterId
  else if (semesters.value.length > 0) filter.semesterId = semesters.value[0].semesterId
  
  if (filter.semesterId) loadSchedule()
}

const onCollegeChange = () => { filter.majorId = ''; filter.classId = '' }
const onMajorChange = () => { filter.classId = '' }

const onFormCourseChange = async (courseId) => {
  form.teacherId = ''
  if (!courseId) {
    filteredFormTeachers.value = []
    return
  }
  const res = await getTeacherList(null, courseId)
  filteredFormTeachers.value = res.data || []
}

const loadSchedule = async () => {
  if (!filter.semesterId) return
  loading.value = true
  try {
    const res = await getAllSchedules(filter.semesterId)
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const loadClassSchedule = async () => {
  if (!filter.classId || !filter.semesterId) {
    loadSchedule()
    return
  }
  loading.value = true
  try {
    const res = await getClassSchedule(filter.classId, filter.semesterId)
    tableData.value = res.data || []
  } finally {
    loading.value = false
  }
}

const openAddDialog = () => {
  isEdit.value = false
  Object.assign(form, { 
    id: null, courseId: '', teacherId: '', classId: '', 
    dayOfWeek: null, startSection: null, endSection: null, 
    roomId: '', weekStart: 1, weekEnd: 18, weekType: 'ALL',
    semesterId: filter.semesterId
  })
  filteredFormTeachers.value = []
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  isEdit.value = true
  // 首先同步学期 ID 确保后台创建正确的单元
  const editData = { ...row, semesterId: filter.semesterId }
  Object.assign(form, editData)
  
  // 触发一次教师列表加载
  if (row.courseId) {
    const res = await getTeacherList(null, row.courseId)
    filteredFormTeachers.value = res.data || []
  }
  
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  
  if (form.startSection > form.endSection) {
    ElMessage.error('开始节次不能大于结束节次')
    return
  }
  
  submitting.value = true
  try {
    const data = { ...form, semesterId: filter.semesterId }
    if (isEdit.value) {
      await updateSchedule(data)
      ElMessage.success('更新成功')
    } else {
      await addSchedule(data)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadSchedule()
  } catch (e) {
    // 冲突错误信息会显示在 ElMessage 中
  } finally {
    submitting.value = false
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除这条排课记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteSchedule(row.id)
    ElMessage.success('已删除')
    loadSchedule()
  }).catch(() => {})
}

onMounted(() => {
  initData()
})
</script>

<style scoped>
.page-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-form { margin-bottom: 15px; }
</style>
