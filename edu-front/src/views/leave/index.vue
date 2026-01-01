<template>
  <div class="page-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>我的请假</span>
          <el-button type="primary" @click="openDialog">
            <el-icon><Plus /></el-icon> 申请请假
          </el-button>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="leaveType" label="请假类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="leaveTypeMap[row.leaveType]?.type" size="small">
              {{ row.leaveType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="120" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="120" align="center" />
        <el-table-column prop="days" label="天数" width="70" align="center" />
        <el-table-column prop="reason" label="请假原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type" size="small">
              {{ statusMap[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewComment" label="审核意见" width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="160" align="center" />
        <el-table-column label="操作" width="80" align="center" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0" 
              type="danger" 
              link 
              @click="handleCancel(row)"
            >撤销</el-button>
            <span v-else style="color: #999">-</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination 
          v-model:current-page="query.pageNum" 
          v-model:page-size="query.pageSize" 
          :total="total"
          :page-sizes="[10, 20, 50]" 
          layout="total, sizes, prev, pager, next"
          @size-change="loadData" 
          @current-change="loadData" 
        />
      </div>
    </el-card>

    <!-- 申请请假对话框 -->
    <el-dialog v-model="dialogVisible" title="申请请假" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="请假类型" prop="leaveType">
          <el-select v-model="form.leaveType" placeholder="请选择类型" style="width: 100%">
            <el-option label="事假" value="事假" />
            <el-option label="病假" value="病假" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="请假时间" prop="dateRange">
          <el-date-picker
            v-model="form.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="请假原因" prop="reason">
          <el-input v-model="form.reason" type="textarea" :rows="4" placeholder="请描述请假原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyLeaveRequests, submitLeaveRequest, cancelLeaveRequest } from '@/api/leave'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref()

const query = reactive({ pageNum: 1, pageSize: 10 })
const form = reactive({ leaveType: '', dateRange: [], reason: '' })

const statusMap = {
  0: { label: '待审核', type: 'warning' },
  1: { label: '已批准', type: 'success' },
  2: { label: '已拒绝', type: 'danger' }
}

const leaveTypeMap = {
  '事假': { type: '' },
  '病假': { type: 'danger' },
  '其他': { type: 'info' }
}

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择请假时间', trigger: 'change' }],
  reason: [{ required: true, message: '请填写请假原因', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMyLeaveRequests(query)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const openDialog = () => {
  Object.assign(form, { leaveType: '', dateRange: [], reason: '' })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate()
  
  submitting.value = true
  try {
    await submitLeaveRequest({
      leaveType: form.leaveType,
      startDate: form.dateRange[0],
      endDate: form.dateRange[1],
      reason: form.reason
    })
    ElMessage.success('申请已提交')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要撤销这条请假申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await cancelLeaveRequest(row.id)
    ElMessage.success('已撤销')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
