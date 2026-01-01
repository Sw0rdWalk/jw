<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-if="isAdmin" v-model="query.stuKeyword" placeholder="学号/姓名" style="width: 180px" clearable />
      <el-input v-model="query.courseKeyword" placeholder="课程名称/教师" style="width: 180px" clearable />
      
      <el-select v-model="query.semesterId" placeholder="选择学期" clearable style="width: 180px">
        <el-option v-for="s in semesterList" :key="s.semesterId" :label="s.semesterName" :value="s.semesterId" />
      </el-select>

      <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>查询</el-button>
      
      <el-button v-if="isAdmin" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>后台强行加课
      </el-button>
    </div>

    <el-alert 
      v-if="isStudent" 
      title="选课须知：红色标签表示名额紧张；已选课程如需退选，请在选课截止日期前操作。" 
      type="warning" 
      show-icon 
      :closable="false" 
      style="margin-bottom: 15px" 
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column v-if="!isStudent" prop="stuId" label="学号" width="130" />
      <el-table-column v-if="!isStudent" prop="stuName" label="学生姓名" width="100" />
      
      <el-table-column prop="courseName" label="课程名称" min-width="180" />
      <el-table-column prop="teacherName" label="授课教师" width="100" />
      
      <el-table-column v-if="isStudent" label="选课余量" width="160" align="center">
        <template #default="{ row }">
          <el-progress 
            :percentage="Math.floor((row.used / row.capacity) * 100)" 
            :status="row.remain <= 0 ? 'exception' : (row.remain <= 5 ? 'warning' : 'success')"
            :stroke-width="10"
          />
          <div style="font-size: 12px; margin-top: 5px">
            已选 {{ row.used }} / 总计 {{ row.capacity }} (余 {{ row.remain }})
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="semesterName" label="学期" width="150" />
      
      <el-table-column prop="selectTime" label="选课时间" width="180">
        <template #default="{ row }">
          {{ row.selectTime || '尚未选修' }}
        </template>
      </el-table-column>

      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <template v-if="isAdmin">
            <el-button type="danger" link @click="handleDelete(row)">强制退选</el-button>
          </template>
          
          <template v-else-if="isStudent">
            <el-button 
              v-if="!row.isPicked" 
              type="primary" 
              size="small"
              :disabled="row.remain <= 0" 
              @click="handlePick(row)"
            >
              {{ row.remain <= 0 ? '名额已满' : '立即选课' }}
            </el-button>
            <el-button 
              v-else 
              type="danger" 
              link 
              @click="handleDelete(row)"
            >
              申请退课
            </el-button>
          </template>
          
          <span v-else-if="isTeacher" style="color: #909399; font-size: 12px">
            <el-icon><View /></el-icon> 只读视图
          </span>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination 
        v-model:current-page="query.page" 
        v-model:page-size="query.size" 
        :total="total"
        layout="total, prev, pager, next" 
        @current-change="loadData" 
      />
    </div>

    <el-dialog v-model="dialogVisible" title="管理员手动录入选课" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学生学号" prop="stuId">
          <el-select v-model="form.stuId" filterable remote :remote-method="searchStudents" placeholder="输入学号或姓名搜索">
            <el-option v-for="s in studentList" :key="s.stuId" :label="`${s.stuName} (${s.stuId})`" :value="s.stuId" />
          </el-select>
        </el-form-item>
        <el-form-item label="教学班级" prop="unitId">
          <el-select v-model="form.unitId" placeholder="请选择课程班级" style="width: 100%">
            <el-option v-for="u in unitList" :key="u.unitId" :label="`${u.courseName} - ${u.teacherName}`" :value="u.unitId" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确认补录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useUserStore } from '@/stores/user'
// API 引用 (确保后端接口按此定义)
import { getSelectionPage, addSelection, deleteSelection, getAvailableCourses, pickCourse } from '@/api/selection'
import { getSemesterList } from '@/api/semester'
import { getStudentPage } from '@/api/student'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()

// 下拉列表数据
const semesterList = ref([])
const studentList = ref([]) // 用于管理员补录
const unitList = ref([])    // 用于管理员补录

const role = computed(() => userStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')
const isStudent = computed(() => role.value === 'STUDENT')

const query = reactive({ page: 1, size: 10, stuKeyword: '', courseKeyword: '', semesterId: '' })
const form = reactive({ stuId: '', unitId: '' })

const rules = {
  stuId: [{ required: true, message: '请选择学生', trigger: 'change' }],
  unitId: [{ required: true, message: '请选择教学班', trigger: 'change' }]
}

// 加载主体数据
const loadData = async () => {
  loading.value = true
  try {
    let res;
    if (isStudent.value) {
      // 学生：调“可选课程”接口，后端应处理：返回当前学期所有可选课，并标记该生是否已选
      res = await getAvailableCourses(query)
    } else {
      // 教师/管理：调“选课记录”接口
      const params = { ...query }
      if (isTeacher.value) params.teacherId = userStore.userInfo.username
      res = await getSelectionPage(params)
    }
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

// 学生：执行选课
const handlePick = async (row) => {
  try {
    // 只传递unitId，不要传递row里可能存在的无效selectionId
    await pickCourse({ unitId: row.unitId })
    ElMessage.success({ message: `选课成功！已加入《${row.courseName}》`, type: 'success' })
    loadData() // 刷新列表，更新余量
  } catch (e) {
    // 错误处理通常在 axios 拦截器已处理，此处可根据特定业务码自定义
  }
}

// 学生/管理员：退选逻辑
const handleDelete = async (row) => {
  const title = isStudent.value ? '确认退选' : '强行退课'
  const content = isStudent.value 
    ? `您确定要退选《${row.courseName}》吗？退选后名额将立即释放。` 
    : `确定要强制删除学生 [${row.stuName}] 的课程 [${row.courseName}] 吗？`

  try {
    await ElMessageBox.confirm(content, title, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 学生视图：row是ClassUnitVO，有unitId但没有selectionId
    // 管理员/教师：row是CourseSelectionVO，有selectionId
    let selectionId = row.selectionId
    
    if (!selectionId && isStudent.value && row.unitId) {
      // 学生需要先查找自己在这个unitId下的selectionId
      const res = await getSelectionPage({ unitId: row.unitId, page: 1, size: 1 })
      if (res.data.records && res.data.records.length > 0) {
        selectionId = res.data.records[0].selectionId
      }
    }
    
    if (!selectionId) {
      ElMessage.error('未找到选课记录，无法退选')
      return
    }
    
    await deleteSelection(selectionId)
    ElMessage.success('已退选')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 管理员专用：补录搜索
const searchStudents = async (val) => {
  if (!val) return
  const res = await getStudentPage({ keyword: val, page: 1, size: 20 })
  studentList.value = res.data.records
}

const handleAdd = async () => {
  dialogVisible.value = true
  // 顺便加载课程班级列表供选择
  const res = await getAvailableCourses({ page: 1, size: 100 })
  unitList.value = res.data.records
}

const handleSubmit = async () => {
  await formRef.value.validate()
  await addSelection(form)
  ElMessage.success('后台补录成功')
  dialogVisible.value = false
  loadData()
}

const handleSearch = () => {
  query.page = 1
  loadData()
}

onMounted(() => {
  getSemesterList().then(res => semesterList.value = res.data)
  loadData()
})
</script>

<style scoped>
.pagination-container { margin-top: 20px; display: flex; justify-content: flex-end; }
:deep(.el-progress-bar__outer) { background-color: #ebeef5; }
</style>