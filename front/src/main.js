import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
// 导入 echarts 以确保 md-editor-v3 能够使用它
import * as echarts from 'echarts'

// 将 echarts 挂载到 window 对象，以便 md-editor-v3 能够访问
if (typeof window !== 'undefined') {
  window.echarts = echarts
}

createApp(App).mount('#app')
