<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="工号/姓名" style="width: 180px" clearable />
      <el-select v-model="query.collegeId" placeholder="选择学院" clearable style="width: 180px">
        <el-option v-for="c in collegeList" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增</el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="teacherId" label="工号" width="120" />
      <el-table-column prop="teacherName" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="60" align="center">
        <template #default="{ row }">{{ row.gender === 'M' ? '男' : '女' }}</template>
      </el-table-column>
      <el-table-column prop="collegeName" label="学院" width="150" />
      <el-table-column prop="title" label="职称" width="100" />
      <el-table-column prop="education" label="学历" width="80" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
      <el-table-column label="操作" width="150" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑教师' : '新增教师'" width="600px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工号" prop="teacherId">
              <el-input v-model="form.teacherId" :disabled="isEdit" placeholder="请输入工号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="teacherName">
              <el-input v-model="form.teacherName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别">
              <el-radio-group v-model="form.gender">
                <el-radio value="M">男</el-radio>
                <el-radio value="F">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属学院" prop="collegeId">
              <el-select v-model="form.collegeId" placeholder="请选择学院" style="width: 100%">
                <el-option v-for="c in collegeList" :key="c.collegeId" :label="c.collegeName" :value="c.collegeId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职称">
              <el-select v-model="form.title" placeholder="请选择职称" style="width: 100%">
                <el-option label="教授" value="教授" />
                <el-option label="副教授" value="副教授" />
                <el-option label="讲师" value="讲师" />
                <el-option label="助教" value="助教" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历">
              <el-select v-model="form.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="博士" value="博士" />
                <el-option label="硕士" value="硕士" />
                <el-option label="学士" value="学士" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="电话">
              <el-input v-model="form.phone" placeholder="请输入电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="研究方向">
          <el-input v-model="form.researchArea" type="textarea" :rows="2" placeholder="请输入研究方向" />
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
import { ref, reactive, onMounted } from 'vue'
import { getTeacherPage, addTeacher, updateTeacher, deleteTeacher } from '@/api/teacher'
import { getCollegeList } from '@/api/college'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const collegeList = ref([])

const query = reactive({ page: 1, size: 10, keyword: '', collegeId: '' })
const form = reactive({
  teacherId: '', teacherName: '', gender: 'M', collegeId: '', title: '', education: '', phone: '', email: '', researchArea: ''
})
const rules = {
  teacherId: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  teacherName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  collegeId: [{ required: true, message: '请选择学院', trigger: 'change' }]
}

const loadColleges = async () => {
  const res = await getCollegeList()
  collegeList.value = res.data
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getTeacherPage(query)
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

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, { teacherId: '', teacherName: '', gender: 'M', collegeId: '', title: '', education: '', phone: '', email: '', researchArea: '' })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (isEdit.value) {
    await updateTeacher(form)
    ElMessage.success('修改成功')
  } else {
    await addTeacher(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该教师吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteTeacher(row.teacherId)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => {
  loadColleges()
  loadData()
})
</script>
