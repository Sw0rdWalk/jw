<template>
  <div class="page-container">
    <div class="search-bar">
      <el-input v-model="query.keyword" placeholder="教室编号/名称" style="width: 200px" clearable />
      <el-select v-model="query.roomType" placeholder="教室类型" clearable style="width: 150px">
        <el-option label="普通教室" value="普通教室" />
        <el-option label="多媒体教室" value="多媒体教室" />
        <el-option label="实验室" value="实验室" />
        <el-option label="机房" value="机房" />
        <el-option label="阶梯教室" value="阶梯教室" />
      </el-select>
      <el-button type="primary" @click="loadData"><el-icon><Search /></el-icon>搜索</el-button>
      <el-button @click="resetQuery"><el-icon><Refresh /></el-icon>重置</el-button>
      
      <el-button v-if="isAdmin" type="success" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增教室
      </el-button>
    </div>

    <el-alert 
      v-if="isTeacher" 
      title="预览模式：您可以查看全校教室资源及设施配置。如需借用教室或反馈设施故障，请联系后勤管理员。" 
      type="info" 
      show-icon 
      :closable="false" 
      style="margin-bottom: 15px" 
    />

    <el-table :data="tableData" v-loading="loading" stripe border>
      <el-table-column prop="roomId" label="教室编号" width="120" />
      <el-table-column prop="roomName" label="教室名称" min-width="150" />
      <el-table-column prop="building" label="教学楼" width="120" />
      <el-table-column prop="floor" label="楼层" width="80" align="center" />
      <el-table-column prop="capacity" label="容量" width="80" align="center" />
      <el-table-column prop="roomType" label="教室类型" width="120" align="center">
        <template #default="{ row }">
          <el-tag>{{ row.roomType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="hasMultimedia" label="多媒体" width="80" align="center">
        <template #default="{ row }">
          <el-icon :color="row.hasMultimedia === 1 ? '#67c23a' : '#ccc'"><CircleCheck /></el-icon>
        </template>
      </el-table-column>
      <el-table-column prop="hasAc" label="空调" width="80" align="center">
        <template #default="{ row }">
          <el-icon :color="row.hasAc === 1 ? '#67c23a' : '#ccc'"><CircleCheck /></el-icon>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="80" align="center">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '可用' : '停用' }}</el-tag>
        </template>
      </el-table-column>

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

    <el-dialog v-if="isAdmin" v-model="dialogVisible" :title="isEdit ? '编辑教室' : '新增教室'" width="550px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="教室编号" prop="roomId">
              <el-input v-model="form.roomId" :disabled="isEdit" placeholder="如: A101" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教室名称" prop="roomName">
              <el-input v-model="form.roomName" placeholder="请输入教室名称" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="教学楼" prop="building">
              <el-input v-model="form.building" placeholder="如: A栋" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="楼层">
              <el-input-number v-model="form.floor" :min="1" :max="20" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="容量" prop="capacity">
              <el-input-number v-model="form.capacity" :min="10" :max="500" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教室类型">
              <el-select v-model="form.roomType" style="width: 100%">
                <el-option label="普通教室" value="普通教室" />
                <el-option label="多媒体教室" value="多媒体教室" />
                <el-option label="实验室" value="实验室" />
                <el-option label="机房" value="机房" />
                <el-option label="阶梯教室" value="阶梯教室" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="多媒体">
              <el-switch v-model="form.hasMultimedia" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="空调">
              <el-switch v-model="form.hasAc" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="可用" inactive-text="停用" />
            </el-form-item>
          </el-col>
        </el-row>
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
import { getClassroomPage, addClassroom, updateClassroom, deleteClassroom } from '@/api/classroom'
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
const isAdmin = computed(() => userStore.userInfo?.role === 'ADMIN')
const isTeacher = computed(() => userStore.userInfo?.role === 'TEACHER')

const query = reactive({ page: 1, size: 10, keyword: '', roomType: '' })
const form = reactive({ roomId: '', roomName: '', building: '', floor: 1, capacity: 50, roomType: '普通教室', hasMultimedia: 1, hasAc: 1, status: 1 })

// 校验规则
const rules = {
  roomId: [{ required: true, message: '请输入教室编号', trigger: 'blur' }],
  roomName: [{ required: true, message: '请输入教室名称', trigger: 'blur' }],
  building: [{ required: true, message: '请输入教学楼', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容量', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getClassroomPage(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const resetQuery = () => {
  Object.assign(query, { keyword: '', roomType: '', page: 1 })
  loadData()
}

const handleAdd = () => {
  if (!isAdmin.value) return
  isEdit.value = false
  Object.assign(form, { roomId: '', roomName: '', building: '', floor: 1, capacity: 50, roomType: '普通教室', hasMultimedia: 1, hasAc: 1, status: 1 })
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
    await updateClassroom(form)
    ElMessage.success('修改成功')
  } else {
    await addClassroom(form)
    ElMessage.success('新增成功')
  }
  dialogVisible.value = false
  loadData()
}

const handleDelete = (row) => {
  if (!isAdmin.value) return
  ElMessageBox.confirm(`确定要删除教室 ${row.roomName} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteClassroom(row.roomId)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

onMounted(() => loadData())
</script>