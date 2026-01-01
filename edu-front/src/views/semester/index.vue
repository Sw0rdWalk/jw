<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="学期名称" style="width: 200px" clearable />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      
      <el-button v-if="isAdmin" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增学期
      </el-button>
    </div>

    <el-alert 
      v-if="isTeacher" 
      title="只读模式：您正在查看系统校历安排。当前学期将直接影响您的授课课表及成绩录入范围。" 
      type="info" 
      show-icon 
      :closable="false" 
      style="margin-bottom: 15px" 
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="semesterId" label="学期ID" width="100" />
      <el-table-column prop="semesterName" label="学期名称" min-width="200" />
      <el-table-column prop="startDate" label="开始日期" width="120" />
      <el-table-column prop="endDate" label="结束日期" width="120" />
      <el-table-column prop="weekCount" label="教学周数" width="100" align="center" />
      <el-table-column prop="isCurrent" label="当前学期" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.isCurrent === 1 ? 'success' : 'info'">
            {{ row.isCurrent === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column v-if="isAdmin" label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="warning" link @click="setCurrent(row)" v-if="row.isCurrent !== 1">设为当前</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
        :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-if="isAdmin" v-model="dialogVisible" :title="isEdit ? '编辑学期' : '新增学期'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学期名称" prop="semesterName">
          <el-input v-model="form.semesterName" placeholder="如: 2024-2025学年第一学期" />
        </el-form-item>
        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" placeholder="选择开始日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" placeholder="选择结束日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="教学周数" prop="weekCount">
          <el-input-number v-model="form.weekCount" :min="10" :max="25" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getSemesterPage, addSemester, updateSemester, deleteSemester, setCurrentSemester } from '@/api/semester'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

// 权限计算
const role = computed(() => userStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')

const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ semesterId: '', semesterName: '', startDate: '', endDate: '', weekCount: 18 })
const rules = {
  semesterName: [{ required: true, message: '请输入学期名称', trigger: 'blur' }],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  weekCount: [{ required: true, message: '请输入教学周数', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getSemesterPage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  query.keyword = ''
  query.page = 1
  loadData()
}

// 行为保护：方法内部再次判断 isAdmin
const handleAdd = () => {
  if (!isAdmin.value) return
  isEdit.value = false
  Object.assign(form, { semesterId: '', semesterName: '', startDate: '', endDate: '', weekCount: 18 })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  if (!isAdmin.value) return
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!isAdmin.value) return
  await formRef.value.validate()
  if (isEdit.value) {
    await updateSemester(form)
    ElMessage.success('修改成功')
  } else {
    await addSemester(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const setCurrent = async (row) => {
  if (!isAdmin.value) return
  try {
    await setCurrentSemester(row.semesterId)
    ElMessage.success('设置成功')
    loadData()
  } catch (error) {
    ElMessage.error('设置失败')
  }
}

const handleDelete = (row) => {
  if (!isAdmin.value) return
  ElMessageBox.confirm('确定要删除该学期吗？这可能会影响历史选课和成绩数据。', '警告', { 
    type: 'error',
    confirmButtonText: '确定删除',
    cancelButtonText: '取消'
  })
    .then(async () => {
      await deleteSemester(row.semesterId)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => loadData())
</script>