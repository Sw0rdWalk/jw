
<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="学院编号/名称" style="width: 200px" clearable />
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      
      <el-button v-if="isAdmin" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增
      </el-button>
    </div>

    <el-alert 
      v-if="isTeacher" 
      title="当前为教师预览模式：您可以查看全校学院信息，但无权进行增删改操作。" 
      type="info" 
      show-icon 
      :closable="false" 
      style="margin-bottom: 15px" 
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="collegeId" label="学院编号" width="120" />
      <el-table-column prop="collegeName" label="学院名称" min-width="200" />
      <el-table-column prop="description" label="学院简介" min-width="300" show-overflow-tooltip />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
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

    <el-dialog v-if="isAdmin" v-model="dialogVisible" :title="isEdit ? '编辑学院' : '新增学院'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="学院编号" prop="collegeId">
          <el-input v-model="form.collegeId" :disabled="isEdit" placeholder="请输入学院编号" />
        </el-form-item>
        <el-form-item label="学院名称" prop="collegeName">
          <el-input v-model="form.collegeName" placeholder="请输入学院名称" />
        </el-form-item>
        <el-form-item label="学院简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入学院简介" />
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
import { getCollegePage, addCollege, updateCollege, deleteCollege } from '@/api/college'
import { useUserStore } from '@/stores/user' // 1. 引入 store
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore() // 2. 获取用户信息
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

// 3. 计算角色权限
const role = computed(() => userStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')

const query = reactive({ page: 1, size: 10, keyword: '' })
const form = reactive({ collegeId: '', collegeName: '', description: '' })
const rules = {
  collegeId: [{ required: true, message: '请输入学院编号', trigger: 'blur' }],
  collegeName: [{ required: true, message: '请输入学院名称', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getCollegePage(query)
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

// 4. 保护方法：防止教师通过控制台等手段非法调用
const handleAdd = () => {
  if (!isAdmin.value) return 
  isEdit.value = false
  Object.assign(form, { collegeId: '', collegeName: '', description: '' })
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
    await updateCollege(form)
    ElMessage.success('修改成功')
  } else {
    await addCollege(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  if (!isAdmin.value) return
  ElMessageBox.confirm('确定要删除该学院吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteCollege(row.collegeId)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => loadData())
</script>