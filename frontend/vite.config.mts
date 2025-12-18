import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  // 将项目根目录外层的 pic 目录作为静态资源目录，便于直接使用图片
  publicDir: '../pic',
  server: {
    port: 5173
  }
})


