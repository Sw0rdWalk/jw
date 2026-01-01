<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-if="!isStudent" v-model="query.stuKeyword" placeholder="学号/姓名" style="width: 180px" clearable />
      <el-input v-model="query.courseKeyword" placeholder="课程编号/名称" style="width: 180px" clearable />
      
      <el-select v-model="query.semesterId" placeholder="选择学期" clearable style="width: 150px">
        <el-option v-for="s in semesterList" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>

      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>查询</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      
      <el-button v-if="!isStudent" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>录入成绩
      </el-button>
    </div>

    <el-alert 
      v-if="!isAdmin" 
      :title="isStudent ? '我的成绩单' : '授课成绩管理（仅本人授课课程）'" 
      type="info" show-icon :closable="false" style="margin-bottom: 15px"
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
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
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination 
        v-model:current-page="query.page" 
        v-model:page-size="query.size" 
        :total="total"
        :page-sizes="[10, 20, 50]" 
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData" @current-change="loadData" 
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改成绩' : '成绩录入'" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        
        <template v-if="!isEdit">
          <el-form-item label="所属学期" prop="semesterId">
            <el-select v-model="form.semesterId" placeholder="请选择学期" @change="onSemesterChange" style="width: 100%">
              <el-option v-for="s in semesterList" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
            </el-select>
          </el-form-item>

          <el-form-item label="选择课程" prop="courseId">
            <el-select v-model="form.courseId" :disabled="!form.semesterId" placeholder="请选择课程" @change="onCourseChange" style="width: 100%">
              <el-option v-for="c in courseOptions" :key="c.courseId" :label="c.courseName" :value="c.courseId" />
            </el-select>
          </el-form-item>

          <el-form-item label="选择学生" prop="stuId">
            <el-select v-model="form.stuId" :disabled="!form.courseId" filterable placeholder="选择学生" style="width: 100%">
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
import { ref, reactive, onMounted, computed } from 'vue'
import { getScorePage, addScore, updateScore, deleteScore, getMyScorePage, getTeacherScorePage } from '@/api/score'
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

// 联动数据源
const semesterList = ref([])
const courseOptions = ref([])
const studentOptions = ref([])

// 权限判断
const role = computed(() => userStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')
const isStudent = computed(() => role.value === 'STUDENT')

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

// 自动计算总分预览 (40% + 60%)
const computedTotalScore = computed(() => {
  return ((form.regularScore || 0) * 0.4 + (form.finalScore || 0) * 0.6).toFixed(1)
})

// 加载学期列表
const loadSemesters = async () => {
  const res = await getSemesterList()
  semesterList.value = res.data
}

// 联动逻辑 1：学期 -> 课程
const onSemesterChange = async (semId) => {
  form.courseId = ''
  form.stuId = ''
  studentOptions.value = []
  if (!semId) return
  // 通过教学班接口获取指定学期的课程
  const res = await getClassUnitPage({ semesterId: semId, page: 1, size: 1000 })
  // 去重：提取唯一的课程ID和名称
  const uniqueCourses = new Map()
  res.data.records.forEach(unit => {
    if (unit.courseId && unit.courseName) {
      uniqueCourses.set(unit.courseId, { courseId: unit.courseId, courseName: unit.courseName })
    }
  })
  courseOptions.value = Array.from(uniqueCourses.values())
}

// 联动逻辑 2：课程 -> 学生 (从选课记录中拉取)
const onCourseChange = async (cId) => {
  form.stuId = ''
  if (!cId) return
  // 先获取该课程在当前学期的教学班
  const unitRes = await getClassUnitPage({ courseId: cId, semesterId: form.semesterId, page: 1, size: 100 })
  if (!unitRes.data.records || unitRes.data.records.length === 0) {
    studentOptions.value = []
    return
  }
  // 获取所有教学班的unitId
  const unitIds = unitRes.data.records.map(unit => unit.unitId)
  // 查询这些教学班的选课记录
  const selectionPromises = unitIds.map(unitId => getSelectionPage({ unitId, page: 1, size: 1000 }))
  const selectionResults = await Promise.all(selectionPromises)
  // 合并并去重学生列表
  const studentMap = new Map()
  selectionResults.forEach(res => {
    res.data.records.forEach(item => {
      if (item.stuId && item.stuName) {
        studentMap.set(item.stuId, { stuId: item.stuId, stuName: item.stuName })
      }
    })
  })
  studentOptions.value = Array.from(studentMap.values())
}

const loadData = async () => {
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

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { 
    scoreId: null, semesterId: '', courseId: '', stuId: '', 
    regularScore: 0, finalScore: 0 
  })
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

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    // 构建提交数据
    const submitData = {
      scoreId: form.scoreId,
      selectionId: form.selectionId, // 编辑时已有
      stuId: form.stuId, // 新增时需要，用于查找selectionId
      courseId: form.courseId, // 新增时需要
      semesterId: form.semesterId, // 新增时需要
      regularScore: form.regularScore,
      finalScore: form.finalScore,
      remark: form.remark
    }
    
    if (isEdit.value) {
      await updateScore(submitData)
      ElMessage.success('修改成功')
    } else {
      // 新增时后端会自动根据stuId、courseId、semesterId查找selectionId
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

const getScoreClass = (s) => s < 60 ? 'score-fail' : (s >= 90 ? 'score-excellent' : 'score-pass')

const resetQuery = () => {
  query.stuKeyword = ''; query.courseKeyword = ''; query.semesterId = '';
  loadData()
}

onMounted(() => {
  loadSemesters()
  loadData()
})
</script>

<style scoped>
.page-container { padding: 20px; }
.search-bar { margin-bottom: 20px; display: flex; gap: 10px; flex-wrap: wrap; }
.score-excellent { color: #67c23a; }
.score-pass { color: #409eff; }
.score-fail { color: #f56c6c; }
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
</style>