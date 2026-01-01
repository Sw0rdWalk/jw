<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>请假审批</span>
          <el-radio-group v-model="query.status" @change="handleSearch">
            <el-radio-button :value="null">全部</el-radio-button>
            <el-radio-button :value="0">待审核</el-radio-button>
            <el-radio-button :value="1">已批准</el-radio-button>
            <el-radio-button :value="2">已拒绝</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" stripe border>
        <el-table-column prop="applicantName" label="申请人" width="100" align="center" />
        <el-table-column prop="applicantType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.applicantType === 'TEACHER' ? 'success' : ''" size="small">
              {{ row.applicantType === 'TEACHER' ? '教师' : '学生' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="leaveType" label="请假类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="leaveTypeMap[row.leaveType]?.type" size="small">
              {{ row.leaveType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="110" align="center" />
        <el-table-column prop="endDate" label="结束日期" width="110" align="center" />
        <el-table-column prop="days" label="天数" width="60" align="center" />
        <el-table-column prop="reason" label="请假原因" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type" size="small">
              {{ statusMap[row.status]?.label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="160" align="center" />
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link @click="handleReview(row, 1)">批准</el-button>
              <el-button type="danger" link @click="handleReview(row, 2)">拒绝</el-button>
            </template>
            <span v-else style="color: #999">已处理</span>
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

    <!-- 审核对话框 -->
    <el-dialog v-model="dialogVisible" :title="reviewStatus === 1 ? '批准请假' : '拒绝请假'" width="400px">
      <el-form label-width="80px">
        <el-form-item label="审核意见">
          <el-input v-model="reviewComment" type="textarea" :rows="3" :placeholder="reviewStatus === 1 ? '可选填写批准意见' : '请填写拒绝原因'" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :type="reviewStatus === 1 ? 'success' : 'danger'" @click="confirmReview" :loading="submitting">
          {{ reviewStatus === 1 ? '确认批准' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAllLeaveRequests, reviewLeaveRequest } from '@/api/leave'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const submitting = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const reviewStatus = ref(1)
const reviewComment = ref('')
const currentRow = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, status: null })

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

const loadData = async () => {
  loading.value = true
  try {
    const res = await getAllLeaveRequests(query)
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.pageNum = 1
  loadData()
}

const handleReview = (row, status) => {
  currentRow.value = row
  reviewStatus.value = status
  reviewComment.value = ''
  dialogVisible.value = true
}

const confirmReview = async () => {
  submitting.value = true
  try {
    await reviewLeaveRequest({
      id: currentRow.value.id,
      status: reviewStatus.value,
      reviewComment: reviewComment.value
    })
    ElMessage.success(reviewStatus.value === 1 ? '已批准' : '已拒绝')
    dialogVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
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
