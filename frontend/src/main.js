import { createApp } from 'vue'
import App from './App.vue'
import './style.css'
import { initDefaultAdmin } from './utils/auth'

// 初始化默认管理员账户
initDefaultAdmin()

createApp(App).mount('#app')