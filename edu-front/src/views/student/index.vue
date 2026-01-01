<template>
  <div class="page-container">
    <div style="background: #fef0f0; color: #f56c6c; padding: 10px; margin-bottom: 15px; border: 1px solid #fbc4c4; border-radius: 4px; font-size: 14px;">
      <el-icon><InfoFilled /></el-icon>
      <strong> 调试看板：</strong> 
      浏览器缓存角色为：<el-tag size="small" type="danger">{{ currentRole || '无' }}</el-tag>
    </div>

    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="学号/姓名" style="width: 180px" clearable />
      <el-select v-model="query.classId" placeholder="选择班级" clearable style="width: 180px">
        <el-option v-for="c in classList" :key="c.classId" :label="c.className" :value="c.classId" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="在读" :value="1" />
        <el-option label="休学" :value="2" />
        <el-option label="退学" :value="3" />
        <el-option label="毕业" :value="4" />
      </el-select>
      <el-button type="primary" @click="handleSearch"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      <el-button type="success" @click="handleAdd"><el-icon><Plus /></el-icon>新增学生</el-button>
    </div>

    <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
      <el-table-column prop="stuId" label="学号" width="130" sortable />
      <el-table-column prop="stuName" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" align="center">
        <template #default="{ row }">
          <el-tag :type="row.gender === 'M' ? '' : 'danger'" size="small">
            {{ row.gender === 'M' ? '男' : '女' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="className" label="班级" width="150" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status]?.type" effect="light">
            {{ statusMap[row.status]?.label }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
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
        @size-change="loadData" 
        @current-change="loadData" 
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑学生信息' : '录入新学生'" width="650px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="padding: 20px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="学号" prop="stuId">
              <el-input v-model="form.stuId" :disabled="isEdit" placeholder="请输入学号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="stuName">
              <el-input v-model="form.stuName" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio value="M">男</el-radio>
                <el-radio value="F">女</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="班级" prop="classId">
              <el-select v-model="form.classId" placeholder="请选择班级" style="width: 100%">
                <el-option v-for="c in classList" :key="c.classId" :label="c.className" :value="c.classId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="电话" prop="phone">
              <el-input v-model="form.phone" placeholder="手机号码" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" placeholder="Email" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="身份证" prop="idCard">
              <el-input v-model="form.idCard" placeholder="18位身份证号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="在读" :value="1" />
                <el-option label="休学" :value="2" />
                <el-option label="退学" :value="3" />
                <el-option label="毕业" :value="4" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="家庭住址" prop="address">
          <el-input v-model="form.address" type="textarea" placeholder="详细地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { getStudentPage, addStudent, updateStudent, deleteStudent } from '@/api/student'
import { getClassList } from '@/api/class'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, InfoFilled } from '@element-plus/icons-vue'

// 基础变量
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const classList = ref([])

// 状态映射
const statusMap = {
  1: { label: '在读', type: 'success' },
  2: { label: '休学', type: 'warning' },
  3: { label: '退学', type: 'danger' },
  4: { label: '毕业', type: 'info' }
}

// 获取缓存角色（计算属性）
const currentRole = computed(() => localStorage.getItem('role'))

// 查询对象
const query = reactive({ page: 1, size: 10, keyword: '', classId: '', status: '' })

// 表单对象
const form = reactive({
  stuId: '', stuName: '', gender: 'M', classId: '', 
  phone: '', email: '', idCard: '', address: '', status: 1
})

// 表单校验
const rules = {
  stuId: [{ required: true, message: '请输入学号', trigger: 'blur' }],
  stuName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  classId: [{ required: true, message: '请选择班级', trigger: 'change' }],
  email: [{ type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }]
}

// 加载基础数据（班级列表）
const loadClasses = async () => {
  try {
    const res = await getClassList()
    classList.value = res.data || []
  } catch (e) {
    console.error("加载班级失败", e)
  }
}

// 加载学生列表
const loadData = async () => {
  loading.value = true
  try {
    const res = await getStudentPage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (e) {
    console.error("加载数据失败", e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  loadData()
}

const resetQuery = () => {
  query.keyword = ''
  query.classId = ''
  query.status = ''
  query.page = 1
  loadData()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  // 重置表单数据
  Object.assign(form, { 
    stuId: '', stuName: '', gender: 'M', classId: '', 
    phone: '', email: '', idCard: '', address: '', status: 1 
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  
  loading.value = true
  try {
    if (isEdit.value) {
      await updateStudent(form)
      ElMessage.success('更新成功')
    } else {
      await addStudent(form)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } finally {
    loading.value = false
  }
}

// 删除
const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要彻底删除学生 [${row.stuName}] 的信息吗？`, '安全警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await deleteStudent(row.stuId)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadClasses()
  loadData()
})
</script>

<style scoped>
.page-container {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  min-height: calc(100vh - 140px);
}
.search-bar {
  margin-bottom: 20px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
:deep(.el-table__header) {
  background-color: #f5f7fa;
}
</style>