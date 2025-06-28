
import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import '@/assets/css/global.css'
import '@/assets/css/theme/index.css'
import request from "@/utils/request";
import '@/assets/css/iconfont/iconfont.css'
const app = createApp(App)

app.config.globalProperties.$request = request
app.use(router)
app.mount('#app')
