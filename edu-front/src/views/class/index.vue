<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="query.majorId" placeholder="选择专业" clearable style="width: 180px">
        <el-option v-for="m in majorList" :key="m.majorId" :label="m.majorName" :value="m.majorId" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="班级名称" style="width: 200px" clearable />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      
      <el-button v-if="isAdmin" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增班级
      </el-button>
    </div>

    <el-alert 
      v-if="isTeacher" 
      title="预览模式：您可以查看全校行政班级分布。如需导学、管理班级成员，请前往“学生管理”或查看“选课结果”。" 
      type="info" 
      show-icon 
      :closable="false" 
      style="margin-bottom: 15px" 
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="classId" label="班级编号" width="150" />
      <el-table-column prop="className" label="班级名称" min-width="180" />
      <el-table-column prop="majorName" label="所属专业" width="180" />
      <el-table-column prop="grade" label="年级" width="100" align="center" />
      <el-table-column prop="studentCount" label="学生人数" width="100" align="center">
        <template #default="{ row }">
          <el-tag effect="plain">{{ row.studentCount }} 人</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="counselor" label="辅导员" width="120" />
      
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size" :total="total"
        :page-sizes="[10, 20, 50]" layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData" @current-change="loadData" />
    </div>

    <el-dialog v-if="isAdmin" v-model="dialogVisible" :title="isEdit ? '编辑班级' : '新增班级'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="班级编号" prop="classId">
          <el-input v-model="form.classId" :disabled="isEdit" placeholder="请输入班级编号" />
        </el-form-item>
        <el-form-item label="班级名称" prop="className">
          <el-input v-model="form.className" placeholder="请输入班级名称" />
        </el-form-item>
        <el-form-item label="所属专业" prop="majorId">
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="m in majorList" :key="m.majorId" :label="m.majorName" :value="m.majorId" />
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-input-number v-model="form.grade" :min="2020" :max="2030" style="width: 100%" />
        </el-form-item>
        <el-form-item label="辅导员">
          <el-input v-model="form.counselor" placeholder="请输入辅导员姓名" />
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
import { getClassPage, addClass, updateClass, deleteClass } from '@/api/class'
import { getMajorList } from '@/api/major'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const majorList = ref([])

// 权限判断
const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN')
const isTeacher = computed(() => userStore.userInfo?.role === 'TEACHER')

const query = reactive({ page: 1, size: 10, keyword: '', majorId: '' })
const form = reactive({ classId: '', className: '', majorId: '', grade: 2024, counselor: '' })
const rules = {
  classId: [{ required: true, message: '请输入班级编号', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级名称', trigger: 'blur' }],
  majorId: [{ required: true, message: '请选择专业', trigger: 'change' }],
  grade: [{ required: true, message: '请输入年级', trigger: 'blur' }]
}

const loadMajors = async () => {
  const res = await getMajorList()
  majorList.value = res.data
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getClassPage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  Object.assign(query, { keyword: '', majorId: '', page: 1 })
  loadData()
}

const handleAdd = () => {
  if (!isAdmin.value) return
  isEdit.value = false
  Object.assign(form, { classId: '', className: '', majorId: '', grade: new Date().getFullYear(), counselor: '' })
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
    await updateClass(form)
    ElMessage.success('修改成功')
  } else {
    await addClass(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  if (!isAdmin.value) return
  ElMessageBox.confirm(`确定删除班级 ${row.className} 吗？请确保该班级下已无关联学生。`, '风险提示', { 
    type: 'warning',
    confirmButtonClass: 'el-button--danger'
  })
    .then(async () => {
      await deleteClass(row.classId)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => {
  loadMajors()
  loadData()
})
</script>