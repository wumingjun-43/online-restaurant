import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src'),  // @ 别名指向 src 目录
    },
  },
  server: {
    port: 5173,                           // 开发服务器端口
    proxy: {
      // 将 /api 请求代理到后端服务，解决跨域问题
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    rollupOptions: {
      output: {
        // 手动拆分 chunk，将 echarts、element-plus 等大依赖单独打包
        manualChunks: {
          'element-plus': ['element-plus', '@element-plus/icons-vue'],
          echarts: ['echarts', 'vue-echarts'],
        },
      },
    },
    // 调大 chunk 警告阈值
    chunkSizeWarningLimit: 1000,
  },
})
