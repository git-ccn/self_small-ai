import { createRouter, createWebHistory } from 'vue-router'
import store from '@/store'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: {
      title: '用户登录',
      requiresAuth: false
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: {
      title: '用户注册',
      requiresAuth: false
    }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: {
      title: '控制台',
      requiresAuth: true
    }
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: () => import('@/views/UserManagement.vue'),
    meta: {
      title: '用户管理',
      requiresAuth: true
    }
  },
  {
    path: '/redis',
    name: 'RedisManagement',
    component: () => import('@/views/RedisManagement.vue'),
    meta: {
      title: 'Redis管理',
      requiresAuth: true
    }
  },
  {
    path: '/monitor',
    name: 'SystemMonitor',
    component: () => import('@/views/SystemMonitor.vue'),
    meta: {
      title: '系统监控',
      requiresAuth: true
    }
  },
  {
    path: '/ai-chat',
    name: 'AiChat',
    component: () => import('@/views/AiChat.vue'),
    meta: {
      title: 'AI智能助手',
      requiresAuth: true
    }
  },
  {
    path: '/chat-analysis',
    name: 'ChatAnalysis',
    component: () => import('@/views/ChatAnalysis.vue'),
    meta: {
      title: '聊天记录分析',
      requiresAuth: true
    }
  },
  {
    path: '/tools',
    name: 'ToolManagement',
    component: () => import('@/views/ToolManagement.vue'),
    meta: {
      title: '工具管理',
      requiresAuth: true
    }
  },
  {
    path: '/workflow',
    name: 'Workflow',
    component: () => import('@/views/Workflow.vue'),
    meta: {
      title: 'AI工作流管理',
      requiresAuth: true
    }
  },
  {
    path: '/knowledge',
    name: 'Knowledge',
    component: () => import('@/views/knowledge/Knowledge.vue'),
    meta: {
      title: '知识学习',
      requiresAuth: true
    }
  },
  {
    path: '/workflow/create',
    name: 'WorkflowCreate',
    component: () => import('@/views/WorkflowDesigner.vue'),
    meta: {
      title: '创建工作流',
      requiresAuth: true
    }
  },
  {
    path: '/workflow/edit/:id',
    name: 'WorkflowEdit',
    component: () => import('@/views/WorkflowDesigner.vue'),
    meta: {
      title: '编辑工作流',
      requiresAuth: true
    }
  },
  // {
  //   path: '/health',
  //   name: 'Health',
  //   component: () => import('@/views/Health.vue'),
  //   meta: {
  //     title: '系统监控',
  //     requiresAuth: true
  //   }
  // },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: {
      title: '页面不存在'
    }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  if (to.meta.title) {
    document.title = `${to.meta.title} - 用户管理系统`
  }
  
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    const token = store.state.token
    if (!token) {
      // 未登录，跳转到登录页
      next('/login')
      return
    }
  }
  
  // 如果已登录用户访问登录页，跳转到控制台
  if (to.path === '/login' || to.path === '/register') {
    const token = store.state.token
    if (token) {
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
