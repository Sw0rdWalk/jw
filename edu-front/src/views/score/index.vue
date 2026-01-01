<template>
  <div class="page-container">
    <!-- 顶部搜索栏 (通用) -->
    <div class="search-bar">
      <el-select v-model="query.semesterId" placeholder="选择学期" clearable style="width: 150px">
        <el-option v-for="s in semesterList" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>

      <template v-if="viewMode === 'scoreList' || isStudent">
        <el-input v-if="!isStudent" v-model="query.stuKeyword" placeholder="学号/姓名" style="width: 150px" clearable />
        <!-- 在课程详情页，课程通常是固定的，或者是通过上级页面进来的，这里搜索可能是搜其他课程 -->
        <el-input v-if="viewMode === 'scoreList' && !currentCourse" v-model="query.courseKeyword" placeholder="课程编号/名称" style="width: 150px" clearable />
        
        <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
        <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
        
        <!-- 返回课程列表按钮 -->
        <el-button v-if="!isStudent && viewMode === 'scoreList'" @click="switchMode('courseList')">
           <el-icon><Back /></el-icon> 返回课程列表
        </el-button>
        
        <el-button v-if="!isStudent" type="success" @click="handleAdd" :disabled="currentCourse && !currentCourse.canImport">
          <el-icon><Plus /></el-icon>录入成绩
        </el-button>
      </template>
      
      <template v-else>
         <!-- 课程列表模式下的操作 -->
         <el-button type="primary" @click="loadTeacherCourses"><el-icon><Refresh /></el-icon>刷新课程状态</el-button>
      </template>
    </div>

    <el-alert 
      v-if="!isAdmin" 
      :title="pageTitle" 
      type="info" show-icon :closable="false" style="margin-bottom: 15px"
    />

    <!-- 视图 1: 课程卡片列表 (仅教师/管理员) -->
    <div v-if="!isStudent && viewMode === 'courseList'" class="course-dashboard">
       <el-empty v-if="teacherCourses.length === 0" description="本学期暂无授课记录" />
       <div v-else class="course-grid">
          <el-card v-for="c in teacherCourses" :key="c.course_id + c.semester_id" class="course-card" shadow="hover" @click="enterCourseDetail(c)">
             <template #header>
               <div class="card-header">
                 <span class="course-name">{{ c.course_name }}</span>
                 <el-tag :type="getStatusType(c.status)" size="small">{{ c.status }}</el-tag>
               </div>
             </template>
             <div class="card-content">
                <p>课程代码: {{ c.course_id }}</p>
                <p>学期: {{ c.semester_id }}</p>
                <div class="card-actions">
                   <el-button type="primary" text v-if="c.canImport">进入管理</el-button>
                   <el-button type="info" text v-else>查看详情</el-button>
                </div>
             </div>
          </el-card>
       </div>
    </div>

    <!-- 视图 2: 成绩列表 (学生 或 点击课程后) -->
    <el-table v-if="viewMode === 'scoreList'" :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="scoreId" label="ID" width="70" />
      <el-table-column v-if="!isStudent" prop="stuId" label="学号" width="130" />
      <el-table-column v-if="!isStudent" prop="stuName" label="学生姓名" width="100" />
      <el-table-column prop="courseName" label="课程名称" min-width="180" />
      <el-table-column prop="semesterName" label="学期" width="150" />
      
      <el-table-column prop="regularScore" label="平时(40%)" width="100" align="center" />
      <el-table-column prop="finalScore" label="期末(60%)" width="100" align="center" />
      <el-table-column prop="totalScore" label="总评" width="90" align="center">
        <template #default="{ row }">
          <b :class="getScoreClass(row.totalScore)">{{ row.totalScore ?? '-' }}</b>
        </template>
      </el-table-column>
      <el-table-column prop="gpa" label="绩点" width="70" align="center" />

      <el-table-column v-if="!isStudent" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)" :disabled="currentCourse && !currentCourse.canImport">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)" :disabled="currentCourse && !currentCourse.canImport">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="viewMode === 'scoreList'" class="pagination-container">
      <el-pagination 
        v-model:current-page="query.page" 
        v-model:page-size="query.size" 
        :total="total"
        :page-sizes="[10, 20, 50]" 
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData" @current-change="loadData" 
      />
    </div>

    <!-- 录入对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改成绩' : '成绩录入'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        
        <template v-if="!isEdit">
          <el-form-item label="所属学期" prop="semesterId">
             <el-input :value="form.semesterId" disabled />
          </el-form-item>

          <el-form-item label="选择课程" prop="courseId">
             <el-input :value="form.courseName" disabled />
          </el-form-item>

          <el-form-item label="选择学生" prop="stuId">
            <el-select v-model="form.stuId" filterable placeholder="选择学生" style="width: 100%">
              <el-option v-for="s in studentOptions" :key="s.stuId" :label="`${s.stuId} - ${s.stuName}`" :value="s.stuId" />
            </el-select>
          </el-form-item>
        </template>
        
        <template v-else>
          <el-form-item label="学生">
            <el-input :value="`${form.stuId} - ${form.stuName}`" disabled />
          </el-form-item>
          <el-form-item label="课程">
            <el-input :value="form.courseName" disabled />
          </el-form-item>
        </template>

        <el-divider content-position="center">分数录入</el-divider>

        <el-form-item label="平时成绩" prop="regularScore">
          <el-input-number v-model="form.regularScore" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="期末成绩" prop="finalScore">
          <el-input-number v-model="form.finalScore" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        
        <el-form-item label="总分预览">
          <el-tag type="warning" size="large">{{ computedTotalScore }} 分</el-tag>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { getScorePage, addScore, updateScore, deleteScore, getMyScorePage, getTeacherScorePage, getTeacherCourses } from '@/api/score'
import { getSemesterList } from '@/api/semester'
import { getClassUnitPage } from '@/api/classUnit'
import { getSelectionPage } from '@/api/selection' 
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

// 状态管理
const viewMode = ref('scoreList') // scoreList (default for student), courseList (default for teacher/admin)
const currentCourse = ref(null) // 当前选中的课程对象

// 联动数据源
const semesterList = ref([])
const studentOptions = ref([])
const teacherCourses = ref([])

// 权限判断
const role = computed(() => userStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')
const isStudent = computed(() => role.value === 'STUDENT')

const pageTitle = computed(() => {
    if (isStudent.value) return '我的成绩单'
    if (viewMode.value === 'courseList') return '课程成绩管理 - 课程列表'
    if (currentCourse.value) return `成绩详情 - ${currentCourse.value.course_name}`
    return '成绩管理'
})

const query = reactive({ page: 1, size: 10, stuKeyword: '', courseKeyword: '', semesterId: '' })
const form = reactive({ 
  scoreId: null, semesterId: '', courseId: '', courseName: '', 
  stuId: '', stuName: '', regularScore: 0, finalScore: 0 
})

const rules = {
  semesterId: [{ required: true, message: '请选择学期', trigger: 'change' }],
  courseId: [{ required: true, message: '请选择课程', trigger: 'change' }],
  stuId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  regularScore: [{ required: true, message: '请输入平时成绩', trigger: 'blur' }],
  finalScore: [{ required: true, message: '请输入期末成绩', trigger: 'blur' }]
}

const computedTotalScore = computed(() => {
  return ((form.regularScore || 0) * 0.4 + (form.finalScore || 0) * 0.6).toFixed(1)
})

const loadSemesters = async () => {
  const res = await getSemesterList()
  semesterList.value = res.data
  // 默认选中最新学期
  if (!query.semesterId && semesterList.value.length > 0) {
      // 可以在这里设置默认学期
  }
}

// 加载课程列表 (Admin/Teacher)
const loadTeacherCourses = async () => {
  if (!isTeacher.value && !isAdmin.value) return
  
  const res = await getTeacherCourses(query.semesterId)
  teacherCourses.value = res.data
}

// 切换视图模式
const switchMode = (mode) => {
    viewMode.value = mode
    if (mode === 'courseList') {
        currentCourse.value = null
        query.courseKeyword = ''
        loadTeacherCourses()
    } else {
        loadData()
    }
}

// 进入课程详情
const enterCourseDetail = (course) => {
    currentCourse.value = course
    query.courseKeyword = course.course_id // 设为查询条件
    query.semesterId = course.semester_id
    query.page = 1
    viewMode.value = 'scoreList'
    loadData()
}

// 监听学期变化
watch(() => query.semesterId, (newVal) => {
    if (viewMode.value === 'courseList') {
        loadTeacherCourses()
    } else {
        // 如果在详情页切学期，可能会导致数据不匹配，逻辑上应该退回列表或者清空当前课程
        if (currentCourse.value && currentCourse.value.semester_id !== newVal) {
             ElMessage.info('学期已切换，请重新选择课程')
             switchMode('courseList')
        } else {
             loadData()
        }
    }
})

const loadData = async () => {
  if (viewMode.value === 'courseList') {
      loadTeacherCourses()
      return
  }
  
  loading.value = true
  try {
    let res;
    if (isStudent.value) res = await getMyScorePage(query)
    else if (isTeacher.value) res = await getTeacherScorePage(query) 
    else res = await getScorePage(query)
    
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const handleAdd = async () => {
    if (!currentCourse.value) {
        ElMessage.warning('请先进入课程详情页')
        return
    }
    
    isEdit.value = false
    Object.assign(form, { 
        scoreId: null, 
        semesterId: currentCourse.value.semester_id, 
        courseId: currentCourse.value.course_id, 
        courseName: currentCourse.value.course_name,
        stuId: '', stuName: '', 
        regularScore: 0, finalScore: 0 
    })
    
    // 加载该课程下的学生
    await loadStudentOptions(currentCourse.value.course_id, currentCourse.value.semester_id)
    dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, {
    scoreId: row.scoreId,
    selectionId: row.selectionId,
    stuId: row.stuId,
    stuName: row.stuName,
    courseId: row.courseId,
    courseName: row.courseName,
    regularScore: row.regularScore || row.usualScore,
    finalScore: row.finalScore,
    remark: row.remark
  })
  dialogVisible.value = true
}

// 加载学生选项
const loadStudentOptions = async (cId, semId) => {
  studentOptions.value = []
  if (!cId) return
  const unitRes = await getClassUnitPage({ courseId: cId, semesterId: semId, page: 1, size: 100 })
  if (!unitRes.data.records || unitRes.data.records.length === 0) return

  const unitIds = unitRes.data.records.map(unit => unit.unitId)
  const selectionPromises = unitIds.map(unitId => getSelectionPage({ unitId, page: 1, size: 1000 }))
  const selectionResults = await Promise.all(selectionPromises)
  
  const studentMap = new Map()
  selectionResults.forEach(res => {
    res.data.records.forEach(item => {
      // 排除已录入的学生? 一般录入界面可能不需要显示已录入的，或者显示但置灰。这里暂时全显示。
      // 为方便，可以只显示未录入的，但这需要比对 tableData。
      // 简单起见，显示所有选课学生。
      if (item.stuId && item.stuName) {
        studentMap.set(item.stuId, { stuId: item.stuId, stuName: item.stuName })
      }
    })
  })
  studentOptions.value = Array.from(studentMap.values())
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    const submitData = {
      scoreId: form.scoreId,
      selectionId: form.selectionId,
      stuId: form.stuId,
      courseId: form.courseId, // 如果是编辑，这些字段可能不需要，但带上无妨
      semesterId: form.semesterId,
      regularScore: form.regularScore,
      finalScore: form.finalScore,
      remark: form.remark
    }
    
    if (isEdit.value) {
      await updateScore(submitData)
      ElMessage.success('修改成功')
    } else {
      await addScore(submitData)
      ElMessage.success('录入成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定删除该成绩吗？', '警告', { type: 'warning' }).then(async () => {
    await deleteScore(row.scoreId)
    ElMessage.success('删除成功')
    loadData()
  })
}

const getStatusType = (status) => {
    if (status === '考试结束待导入' || status === '可以导入') return 'success'
    if (status === '未开始考试') return 'info'
    return 'warning'
}

const getScoreClass = (s) => s < 60 ? 'score-fail' : (s >= 90 ? 'score-excellent' : 'score-pass')

const resetQuery = () => {
  query.stuKeyword = ''; query.courseKeyword = ''; query.semesterId = '';
  if (!isStudent.value) switchMode('courseList')
  else loadData()
}

onMounted(() => {
  loadSemesters()
  
  if (isStudent.value) {
      viewMode.value = 'scoreList'
      loadData()
  } else {
      viewMode.value = 'courseList'
      loadTeacherCourses()
  }
})
</script>

<style scoped>
/* Inherits global page-container and search-bar styles from index.scss */

.score-excellent { color: #67c23a; font-weight: bold; }
.score-pass { color: #409eff; }
.score-fail { color: #f56c6c; font-weight: bold; }

.pagination-container { 
  margin-top: 20px; 
  display: flex; 
  justify-content: flex-end; 
}

.course-dashboard { 
  margin-top: 20px; 
}

.course-grid { 
  display: grid; 
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); 
  gap: 24px; 
}

.course-card { 
  cursor: pointer; 
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.5); /* Local override for more transparency if needed */
}

/* Hover effect is already defined globally for el-card but we can enhance it */
.course-card:hover { 
  transform: translateY(-8px); 
  background: rgba(255, 255, 255, 0.7);
  box-shadow: 0 12px 24px rgba(0,0,0,0.1); 
}

.card-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(0,0,0,0.05);
  margin-bottom: 12px;
}

.course-name { 
  font-weight: 700; 
  font-size: 18px; 
  color: #2c3e50;
}

.card-content { 
  color: #505c6f; 
  font-size: 14px; 
  line-height: 1.6;
}

.card-content p { 
  margin: 6px 0; 
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-actions { 
  margin-top: 15px; 
  border-top: 1px solid rgba(0,0,0,0.05); 
  padding-top: 12px; 
  display: flex; 
  justify-content: flex-end; 
}
</style>