<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="info-card" shadow="hover">
          <div class="user-header">
            <el-avatar :size="100" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
            <h3 class="real-name">{{ userStore.userInfo?.realName }}</h3>
            <el-tag :type="roleBadge.type" effect="plain">{{ roleBadge.text }}</el-tag>
          </div>
          <el-divider />
          <div class="user-bio">
            <div class="bio-item">
              <el-icon><Postcard /></el-icon>
              <span>账号：{{ userStore.userInfo?.username }}</span>
            </div>
            <div class="bio-item">
              <el-icon><Timer /></el-icon>
              <span>登记时间：{{ userStore.userInfo?.enrollmentDate || '2025-09-01' }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <!-- 详细档案展示 (只读) -->
        <el-card shadow="hover" class="detail-card">
          <template #header>
            <div class="card-title">档案详细信息</div>
          </template>
          
          <!-- 学生档案 -->
          <el-descriptions v-if="userStore.role === 'STUDENT'" :column="2" border>
            <el-descriptions-item label="性别">
              <el-tag size="small">{{ userStore.userInfo?.gender || '保密' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="出生日期">{{ userStore.userInfo?.birthDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所属学院">{{ userStore.userInfo?.collegeName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="所在专业">{{ userStore.userInfo?.majorName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="行政班级">{{ userStore.userInfo?.className || '-' }}</el-descriptions-item>
            <el-descriptions-item label="入学年份">{{ userStore.userInfo?.enrollmentDate?.substring(0, 4) || '-' }} 年</el-descriptions-item>
            <el-descriptions-item label="家庭住址" :span="2">{{ userStore.userInfo?.address || '暂未录入' }}</el-descriptions-item>
          </el-descriptions>

          <!-- 教师档案 -->
          <el-descriptions v-else-if="userStore.role === 'TEACHER'" :column="2" border>
            <el-descriptions-item label="性别">
              <el-tag size="small" type="success">{{ userStore.userInfo?.gender || '保密' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="出生日期">{{ userStore.userInfo?.birthDate || '-' }}</el-descriptions-item>
            <el-descriptions-item label="任职学院">{{ userStore.userInfo?.collegeName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="岗位职称">{{ userStore.userInfo?.title || '-' }}</el-descriptions-item>
            <el-descriptions-item label="最高学历">{{ userStore.userInfo?.education || '-' }}</el-descriptions-item>
            <el-descriptions-item label="办公地点">{{ userStore.userInfo?.office || '综合办公楼' }}</el-descriptions-item>
            <el-descriptions-item label="主讲课程" :span="2">
              <el-tag v-for="tag in (userStore.userInfo?.teachCourse?.split(',') || [])" :key="tag" class="mr-5">
                {{ tag }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <div v-else class="empty-detail">
            <el-empty description="当前角色无需详细档案" :image-size="60" />
          </div>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-title">联系方式维护</div>
          </template>
          <el-form :model="profileForm" label-width="100px" class="profile-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="联系电话">
                  <el-input v-model="profileForm.phone" placeholder="请输入您的手机号" prefix-icon="Phone" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="电子邮箱">
                  <el-input v-model="profileForm.email" placeholder="请输入您的邮箱" prefix-icon="Message" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile">更新联系方式</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="hover" class="mt-20">
          <template #header>
            <div class="card-title">安全设置</div>
          </template>
          <el-form :model="pwdForm" label-width="100px" class="profile-form">
            <el-form-item label="旧密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" @click="handleUpdatePassword">修改登录密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { updateProfile, updatePassword, getCurrentUserInfo } from '@/api/user'
import { Postcard, Timer, Phone, Message, Lock } from '@element-plus/icons-vue'

const userStore = useUserStore()

// 角色标识逻辑
const roleBadge = computed(() => {
  const role = userStore.userInfo?.role
  if (role === 'STUDENT') return { text: '在校学生', type: '' }
  if (role === 'TEACHER') return { text: '授课教师', type: 'success' }
  return { text: '系统用户', type: 'info' }
})

// 表单数据
const profileForm = ref({
  realName: '',
  phone: '',
  email: ''
})

const pwdForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 初始化加载
onMounted(async () => {
  try {
    const res = await getCurrentUserInfo()
    if (res.data) {
      userStore.setUserInfo(res.data)
      profileForm.value.phone = res.data.phone || ''
      profileForm.value.email = res.data.email || ''
    }
  } catch (e) {
    console.error('获取详细资料失败', e)
  }
})

// 保存资料
const handleUpdateProfile = async () => {
    try {
        await updateProfile({
            phone: profileForm.value.phone,
            email: profileForm.value.email
        })
        ElMessage.success('个人资料更新成功！')
        // 更新本地 store 中的用户信息
        userStore.userInfo.phone = profileForm.value.phone
        userStore.userInfo.email = profileForm.value.email
    } catch (error) {
        console.error(error)
    }
}

// 修改密码
const handleUpdatePassword = () => {
  if (!pwdForm.value.oldPassword || !pwdForm.value.newPassword) {
    return ElMessage.warning('请完整填写密码信息')
  }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    return ElMessage.error('两次输入的新密码不一致')
  }
  
  ElMessageBox.confirm('确定修改密码并退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
      try {
          await updatePassword({
              oldPassword: pwdForm.value.oldPassword,
              newPassword: pwdForm.value.newPassword
          })
          ElMessage.success('密码修改成功，请重新登录')
          userStore.logout()
      } catch (error) {
          console.error(error)
      }
  })
}
</script>

<style lang="scss" scoped>
.profile-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 84px);

  .info-card {
    .user-header {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 10px 0;
      .real-name { margin: 15px 0 8px; font-size: 20px; color: #303133; }
    }
    .user-bio {
      padding: 10px;
      .bio-item {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 15px;
        color: #606266;
        font-size: 14px;
      }
    }
  }

  .card-title { font-weight: bold; font-size: 16px; color: #409eff; }
  .mt-20 { margin-top: 20px; }
  .detail-card {
    :deep(.el-descriptions__label) { background: #f0f2f5; width: 120px; font-weight: bold; }
  }
  .profile-form { padding-top: 10px; }
  .mr-5 { margin-right: 5px; }
  .empty-detail { padding: 40px 0; }
}
</style>