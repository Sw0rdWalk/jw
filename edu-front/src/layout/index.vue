<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside">
      <div class="logo">
        <el-icon size="28" color="#409eff"><School /></el-icon>
        <span v-show="!isCollapse" class="title">教务管理系统</span>
      </div>
      
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>

        <el-sub-menu index="base" v-if="isAdmin || isTeacher">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>基础数据</span>
          </template>
          <el-menu-item index="/college">学院管理</el-menu-item>
          <el-menu-item index="/major">专业管理</el-menu-item>
          <el-menu-item index="/class">班级管理</el-menu-item>
          <el-menu-item index="/classroom">教室管理</el-menu-item>
          <el-menu-item index="/semester">学期管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="person" v-if="isAdmin || isTeacher">
          <template #title>
            <el-icon><User /></el-icon>
            <span>人员管理</span>
          </template>
          <el-menu-item index="/student">学生管理</el-menu-item>
          <el-menu-item index="/teacher" v-if="isAdmin">教师管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="teach">
          <template #title>
            <el-icon><Reading /></el-icon>
            <span>教学管理</span>
          </template>
          <el-menu-item index="/course">课程管理</el-menu-item>
          <el-menu-item index="/selection">选课管理</el-menu-item>
          <el-menu-item index="/score">成绩管理</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="isCollapse = !isCollapse">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.path !== '/dashboard'">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag size="small" effect="dark" :type="roleType" style="margin-right: 15px">{{ roleName }}</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" icon="User" />
              <span class="username">{{ userStore.userInfo?.realName || '用户' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <component :is="Component" :key="route.fullPath" />
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isCollapse = ref(false)

// 角色逻辑：不再依赖复杂的 hook，直接读取 store 提高响应速度
const role = computed(() => userStore.userInfo?.role || localStorage.getItem('role'))
const isAdmin = computed(() => role.value === 'ADMIN')
const isTeacher = computed(() => role.value === 'TEACHER')

const roleName = computed(() => {
  const map = { 'ADMIN': '管理员', 'TEACHER': '教师', 'STUDENT': '学生' }
  return map[role.value] || '用户'
})

const roleType = computed(() => {
  const map = { 'ADMIN': 'danger', 'TEACHER': 'success', 'STUDENT': 'info' }
  return map[role.value] || ''
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  } else {
    router.push(`/${command}`)
  }
}
</script>

<style lang="scss" scoped>
.layout-container { height: 100vh; width: 100vw; }
.aside {
  background-color: #304156;
  transition: width 0.3s;
  .logo {
    height: 60px; display: flex; align-items: center; justify-content: center;
    gap: 10px; background-color: #2b2f3a;
    .title { color: #fff; font-size: 16px; font-weight: bold; }
  }
  .el-menu { border-right: none; }
}
.header {
  background: #fff; height: 60px; display: flex; align-items: center;
  justify-content: space-between; padding: 0 20px; border-bottom: 1px solid #dcdfe6;
  .header-left { display: flex; align-items: center; gap: 20px;
    .collapse-btn { font-size: 20px; cursor: pointer; }
  }
  .header-right { display: flex; align-items: center;
    .user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; }
  }
}
.main { background-color: #f0f2f5; padding: 20px; overflow-y: auto; }
</style>