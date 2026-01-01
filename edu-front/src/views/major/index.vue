<template>
  <div class="page-container">
    <div class="search-bar">
      <el-select v-model="query.collegeId" placeholder="选择学院" clearable style="width: 180px">
        <el-option v-for="c in collegeList" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="专业编号/名称" style="width: 200px" clearable />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      
      <el-button v-if="isAdmin" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增专业
      </el-button>
    </div>

    <el-alert 
      v-if="isTeacher" 
      title="预览模式：您可以查看全校专业设置及学制要求，如需调整请联系教务处管理员。" 
      type="info" 
      show-icon 
      :closable="false" 
      style="margin-bottom: 15px" 
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="majorId" label="专业编号" width="120" />
      <el-table-column prop="majorName" label="专业名称" min-width="180" />
      <el-table-column prop="collegeName" label="所属学院" width="180" />
      <el-table-column prop="educationYear" label="学制(年)" width="100" align="center" />
      <el-table-column prop="degree" label="学位类型" width="120" />
      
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

    <el-dialog v-if="isAdmin" v-model="dialogVisible" :title="isEdit ? '编辑专业' : '新增专业'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="专业编号" prop="majorId">
          <el-input v-model="form.majorId" :disabled="isEdit" placeholder="请输入专业编号" />
        </el-form-item>
        <el-form-item label="专业名称" prop="majorName">
          <el-input v-model="form.majorName" placeholder="请输入专业名称" />
        </el-form-item>
        <el-form-item label="所属学院" prop="collegeId">
          <el-select v-model="form.collegeId" placeholder="请选择学院" style="width: 100%">
            <el-option v-for="c in collegeList" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
          </el-select>
        </el-form-item>
        <el-form-item label="学制" prop="educationYear">
          <el-input-number v-model="form.educationYear" :min="2" :max="8" />
        </el-form-item>
        <el-form-item label="学位类型" prop="degree">
          <el-select v-model="form.degree" placeholder="请选择学位" style="width: 100%">
            <el-option label="工学" value="工学" />
            <el-option label="理学" value="理学" />
            <el-option label="文学" value="文学" />
            <el-option label="管理学" value="管理学" />
            <el-option label="经济学" value="经济学" />
            <el-option label="法学" value="法学" />
            <el-option label="艺术学" value="艺术学" />
          </el-select>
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
import { getMajorPage, addMajor, updateMajor, deleteMajor } from '@/api/major'
import { getCollegeList } from '@/api/college'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const collegeList = ref([])

// 权限控制逻辑
const role = computed(() => userStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')

const query = reactive({ page: 1, size: 10, keyword: '', collegeId: '' })
const form = reactive({ majorId: '', majorName: '', collegeId: '', educationYear: 4, degree: '工学' })
const rules = {
  majorId: [{ required: true, message: '请输入专业编号', trigger: 'blur' }],
  majorName: [{ required: true, message: '请输入专业名称', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择学院', trigger: 'change' }]
}

const loadColleges = async () => {
  const res = await getCollegeList()
  collegeList.value = res.data
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMajorPage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  Object.assign(query, { keyword: '', collegeId: '', page: 1 })
  loadData()
}

// 行为拦截：非管理员不可调用
const handleAdd = () => {
  if (!isAdmin.value) return
  isEdit.value = false
  Object.assign(form, { majorId: '', majorName: '', collegeId: '', educationYear: 4, degree: '工学' })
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
    await updateMajor(form)
    ElMessage.success('修改成功')
  } else {
    await addMajor(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  if (!isAdmin.value) return
  ElMessageBox.confirm('确定要删除该专业吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteMajor(row.majorId)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => {
  loadColleges()
  loadData()
})
</script>