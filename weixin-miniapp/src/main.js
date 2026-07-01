import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from '../App.vue'
import router from './router/index.js'
import '@/utils/uni-polyfill.js' // uni API polyfill for H5

export function createApp() {
  const app = createSSRApp(App)
  app.use(createPinia())
  app.use(router)
  return { app }
}
