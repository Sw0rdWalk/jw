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
              <el-icon><Calendar /></el-icon>
              <span>注册时间：2025-09-01</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-title">基本资料修改</div>
          </template>
          <el-form :model="profileForm" label-width="100px" class="profile-form">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="真实姓名">
                  <el-input v-model="profileForm.realName" disabled />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="所属角色">
                  <el-input :placeholder="roleBadge.text" disabled />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="联系电话">
              <el-input v-model="profileForm.phone" placeholder="请输入您的手机号" />
            </el-form-item>
            <el-form-item label="电子邮箱">
              <el-input v-model="profileForm.email" placeholder="请输入您的邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile">保存基本资料</el-button>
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
import { updateProfile, updatePassword } from '@/api/user'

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
onMounted(() => {
  if (userStore.userInfo) {
    profileForm.value.realName = userStore.userInfo.realName
    profileForm.value.phone = userStore.userInfo.phone || ''
    profileForm.value.email = userStore.userInfo.email || ''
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

  .card-title { font-weight: bold; font-size: 16px; }
  .mt-20 { margin-top: 20px; }
  .profile-form { padding-top: 10px; }
}
</style>