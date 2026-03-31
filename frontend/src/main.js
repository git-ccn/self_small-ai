import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './assets/css/global.css'

// 引入v-md-editor
import VMdPreview from '@kangc/v-md-editor/lib/preview'
import '@kangc/v-md-editor/lib/style/preview.css'
// 引入github主题
import githubTheme from '@kangc/v-md-editor/lib/theme/github'
import '@kangc/v-md-editor/lib/theme/style/github.css'
// 引入highlight.js
import hljs from 'highlight.js'

// 配置v-md-editor
VMdPreview.use(githubTheme, {
  Hljs: hljs
})

const app = createApp(App)

app.use(store)
app.use(router)
app.use(ElementPlus)
app.use(VMdPreview)

app.mount('#app')
