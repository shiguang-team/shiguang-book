import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import 'element-plus/theme-chalk/dark/css-vars.css'
import App from './App.vue'
import router from './router'

if (localStorage.getItem('theme') === 'dark') {
  document.documentElement.classList.add('dark')
}

createApp(App).use(router).use(ElementPlus).mount('#app')