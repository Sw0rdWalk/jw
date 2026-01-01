import { fileURLToPath, URL } from 'node:url' // 必须引入这个
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // 关键：这行配置告诉 Vite，代码里的 '@' 符号代表项目的 'src' 目录
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
})