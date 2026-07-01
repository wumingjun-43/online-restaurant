/**
 * 管理后台入口文件
 * 初始化 Vue 应用、路由、状态管理和 UI 组件库
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'              // Pinia 状态管理
import router from './router'                     // 路由配置
import ElementPlus from 'element-plus'             // Element Plus UI 组件库
import 'element-plus/dist/index.css'               // Element Plus 样式
import zhCn from 'element-plus/es/locale/lang/zh-cn'  // 中文语言包
import * as ElementPlusIconsVue from '@element-plus/icons-vue'  // Element Plus 图标
import App from './App.vue'
import './assets/styles/global.scss'               // 全局样式

// 创建 Vue 应用实例
const app = createApp(App)

// 注册 Pinia 状态管理
app.use(createPinia())

// 注册路由
app.use(router)

// 注册 Element Plus（使用中文语言包）
app.use(ElementPlus, {
  locale: zhCn,
})

// 全局注册所有 Element Plus 图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 挂载应用
app.mount('#app')
