import { computed } from 'vue'
import { useUserStore } from '@/stores/user'

export function usePermission() {
  const userStore = useUserStore()
  const role = computed(() => userStore.userInfo?.role)
  
  return {
    isAdmin: computed(() => role.value === 'ADMIN'),
    isTeacher: computed(() => role.value === 'TEACHER'),
    isStudent: computed(() => role.value === 'STUDENT'),
    isReadOnly: computed(() => role.value === 'TEACHER') // 教师设为只读
  }
}