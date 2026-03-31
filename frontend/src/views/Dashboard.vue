<template>
  <div class="dashboard-container">
    <!-- 科技感背景 -->
    <div class="tech-background">
      <div class="grid-pattern"></div>
      <div class="glow-effect"></div>
    </div>
    
    <el-container>
      <!-- 头部导航 -->
      <el-header class="dashboard-header">
        <div class="header-left">
          <div class="logo-section">
            <el-icon class="logo-icon"><Magic /></el-icon>
            <h1>AI智能管理系统</h1>
          </div>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userInfo.username || '用户' }}
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人资料</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-container>
        <!-- 侧边栏 -->
        <el-aside width="200px" class="dashboard-sidebar">
          <el-menu
            :default-active="activeMenu"
            :default-openeds="['ai-management', 'knowledge-learning', 'system-management']"
            class="sidebar-menu"
            @select="handleMenuSelect"
          >
            <!-- AI管理分组 -->
            <el-sub-menu index="ai-management">
              <template #title>
                <el-icon><Magic /></el-icon>
                <span style="color: white;">AI管理</span>
              </template>
              <el-menu-item index="ai-chat">
                <el-icon><ChatDotRound /></el-icon>
                <span>AI助手</span>
              </el-menu-item>
              <el-menu-item index="chat-analysis">
                <el-icon><DataAnalysis /></el-icon>
                <span>聊天分析</span>
              </el-menu-item>
              <el-menu-item index="workflow">
                <el-icon><FlowChart /></el-icon>
                <span>AI工作流</span>
              </el-menu-item>
            </el-sub-menu>
            
            <!-- 知识学习分组 -->
            <el-sub-menu index="knowledge-learning">
              <template #title>
                <el-icon><Reading /></el-icon>
                <span style="color: white;">知识学习</span>
              </template>
              <el-menu-item index="knowledge-vue3">
                <el-icon><Document /></el-icon>
                <span>Vue3</span>
              </el-menu-item>
              <el-menu-item index="knowledge-react">
                <el-icon><Document /></el-icon>
                <span>React</span>
              </el-menu-item>
              <el-menu-item index="knowledge-summary">
                <el-icon><Document /></el-icon>
                <span>知识总结</span>
              </el-menu-item>
            </el-sub-menu>
            
            <!-- 系统管理分组 -->
            <el-sub-menu index="system-management">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span style="color: white;">系统管理</span>
              </template>
              <el-menu-item index="users">
                <el-icon><User /></el-icon>
                <span>用户管理</span>
              </el-menu-item>
              <el-menu-item index="redis">
                <el-icon><DataBoard /></el-icon>
                <span>Redis管理</span>
              </el-menu-item>
              <el-menu-item index="monitor">
                <el-icon><Monitor /></el-icon>
                <span>系统监控</span>
              </el-menu-item>
              <el-menu-item index="tools">
                <el-icon><Tools /></el-icon>
                <span>工具管理</span>
              </el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-aside>
        
        <!-- 主内容区 -->
        <el-main class="dashboard-main">
          <!-- 欢迎区域 -->
          <div class="welcome-section glass-card">
            <div class="welcome-content">
              <h2 class="welcome-title">
                <span class="gradient-text">欢迎回来，{{ userInfo.username || '用户' }}！</span>
              </h2>
              <p class="welcome-subtitle">AI智能管理系统 · 让数据驱动决策</p>
            </div>
            <div class="welcome-decoration">
              <div class="pulse-dot"></div>
            </div>
          </div>
          
          <!-- 统计卡片 -->
          <el-row :gutter="20" class="stats-row">
            <el-col :span="6">
              <div class="stats-card glass-card">
                <div class="stats-content">
                  <div class="stats-icon users">
                    <el-icon><User /></el-icon>
                  </div>
                  <div class="stats-info">
                    <h3>用户总数</h3>
                    <p class="stats-number">{{ userStats.totalUsers }}</p>
                    <span class="stats-trend">↗ 持续增长</span>
                  </div>
                </div>
                <div class="stats-glow users-glow"></div>
              </div>
            </el-col>
            
            <el-col :span="6">
              <div class="stats-card glass-card">
                <div class="stats-content">
                  <div class="stats-icon active">
                    <el-icon><Check /></el-icon>
                  </div>
                  <div class="stats-info">
                    <h3>活跃用户</h3>
                    <p class="stats-number">{{ userStats.activeUsers }}</p>
                    <span class="stats-trend">↗ 在线中</span>
                  </div>
                </div>
                <div class="stats-glow active-glow"></div>
              </div>
            </el-col>
            
            <el-col :span="6">
              <div class="stats-card glass-card">
                <div class="stats-content">
                  <div class="stats-icon redis">
                    <el-icon><DataBoard /></el-icon>
                  </div>
                  <div class="stats-info">
                    <h3>Redis状态</h3>
                    <p class="stats-number" :class="redisStatus === '正常' ? 'status-online' : 'status-offline'">
                      {{ redisStatus }}
                    </p>
                    <span class="stats-trend" :class="redisStatus === '正常' ? 'trend-up' : 'trend-down'">
                      {{ redisStatus === '正常' ? '✓ 运行中' : '✗ 异常' }}
                    </span>
                  </div>
                </div>
                <div class="stats-glow redis-glow"></div>
              </div>
            </el-col>
            
            <el-col :span="6">
              <div class="stats-card glass-card">
                <div class="stats-content">
                  <div class="stats-icon system">
                    <el-icon><Monitor /></el-icon>
                  </div>
                  <div class="stats-info">
                    <h3>系统状态</h3>
                    <p class="stats-number status-online">正常</p>
                    <span class="stats-trend trend-up">✓ 健康运行</span>
                  </div>
                </div>
                <div class="stats-glow system-glow"></div>
              </div>
            </el-col>
          </el-row>
          
          <!-- 图表区域 -->
          <el-row :gutter="20" class="charts-row">
            <el-col :span="12">
              <el-card class="chart-card glass-card">
                <template #header>
                  <div class="card-header">
                    <el-icon><Promotion /></el-icon>
                    <span>用户增长趋势</span>
                  </div>
                </template>
                <div ref="userTrendChart" class="chart-container"></div>
              </el-card>
            </el-col>
            
            <el-col :span="12">
              <el-card class="chart-card glass-card">
                <template #header>
                  <div class="card-header">
                    <el-icon><DataBoard /></el-icon>
                    <span>系统使用分布</span>
                  </div>
                </template>
                <div ref="usageChart" class="chart-container"></div>
              </el-card>
            </el-col>
          </el-row>
          
          <el-row :gutter="20" class="charts-row">
            <el-col :span="24">
              <el-card class="chart-card glass-card">
                <template #header>
                  <div class="card-header">
                    <el-icon><DataAnalysis /></el-icon>
                    <span>实时数据监控</span>
                  </div>
                </template>
                <div ref="realtimeChart" class="chart-container-large"></div>
              </el-card>
            </el-col>
          </el-row>
          
          <!-- 快速操作 -->
          <el-card class="quick-actions glass-card">
            <template #header>
              <div class="card-header">
                <el-icon><Setting /></el-icon>
                <span>快速操作</span>
              </div>
            </template>
            <el-row :gutter="20">
              <el-col :span="4">
                <el-button type="primary" class="action-btn" @click="goToUsers">
                  <el-icon><User /></el-icon>
                  用户管理
                </el-button>
              </el-col>
              <el-col :span="4">
                <el-button type="success" class="action-btn" @click="goToRedis">
                  <el-icon><DataBoard /></el-icon>
                  Redis管理
                </el-button>
              </el-col>
              <el-col :span="4">
                <el-button type="info" class="action-btn" @click="goToMonitor">
                  <el-icon><Monitor /></el-icon>
                  系统监控
                </el-button>
              </el-col>
              <el-col :span="4">
                <el-button type="success" class="action-btn" @click="goToAiChat">
                  <el-icon><ChatDotRound /></el-icon>
                  AI助手
                </el-button>
              </el-col>
              <el-col :span="4">
                <el-button type="warning" class="action-btn" @click="goToChatAnalysis">
                  <el-icon><DataAnalysis /></el-icon>
                  聊天分析
                </el-button>
              </el-col>
              <el-col :span="4">
                <el-button type="warning" class="action-btn" @click="refreshData">
                  <el-icon><Refresh /></el-icon>
                  刷新数据
                </el-button>
              </el-col>
            </el-row>
          </el-card>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  User, ArrowDown, DataBoard, Monitor, Check, Refresh, ChatDotRound, 
  DataAnalysis, Magic, Setting, Tools, Promotion, FlowChart, Reading, Document
} from '@element-plus/icons-vue'
import { getUserStats, getHealthStatus } from '@/api/system'
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  components: {
    User,
    ArrowDown,
    DataBoard,
    Monitor,
    Check,
    Refresh,
    ChatDotRound,
    DataAnalysis,
    Magic,
    Setting,
    Tools,
    Promotion,
    FlowChart,
    Reading,
    Document
  },
  setup() {
    const router = useRouter()
    const store = useStore()
    const activeMenu = ref('dashboard')
    
    // 图表引用
    const userTrendChart = ref(null)
    const usageChart = ref(null)
    const realtimeChart = ref(null)
    
    // 图表实例
    let userTrendChartInstance = null
    let usageChartInstance = null
    let realtimeChartInstance = null
    
    // 用户信息
    const userInfo = reactive({
      username: '',
      email: '',
      nickname: ''
    })
    
    // 统计数据
    const userStats = reactive({
      totalUsers: 0,
      activeUsers: 0
    })
    
    const redisStatus = ref('未知')
    
    // 获取用户信息
    const getUserInfo = () => {
      const user = store.state.user
      if (user) {
        userInfo.username = user.username
        userInfo.email = user.email
        userInfo.nickname = user.nickname
      }
    }
    
    // 获取统计数据
    const loadStats = async () => {
      try {
        // 获取用户统计
        const userStatsResponse = await getUserStats()
        if (userStatsResponse.data.success) {
          userStats.totalUsers = userStatsResponse.data.data.totalUsers || 0
          userStats.activeUsers = userStatsResponse.data.data.activeUsers || 0
        }
        
        // 获取系统健康状态
        const healthResponse = await getHealthStatus()
        if (healthResponse.data.success) {
          const components = healthResponse.data.components
          redisStatus.value = components?.redis === 'UP' ? '正常' : '异常'
        }
        
        // 更新图表
        updateCharts()
      } catch (error) {
        console.error('加载统计数据失败:', error)
        ElMessage.warning('部分数据加载失败')
      }
    }
    
    // 初始化用户增长趋势图
    const initUserTrendChart = () => {
      if (!userTrendChart.value) return
      
      userTrendChartInstance = echarts.init(userTrendChart.value)
      const option = {
        backgroundColor: 'transparent',
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
          axisLine: {
            lineStyle: {
              color: '#4a90e2'
            }
          },
          axisLabel: {
            color: '#8b9dc3'
          }
        },
        yAxis: {
          type: 'value',
          axisLine: {
            lineStyle: {
              color: '#4a90e2'
            }
          },
          axisLabel: {
            color: '#8b9dc3'
          },
          splitLine: {
            lineStyle: {
              color: 'rgba(74, 144, 226, 0.1)'
            }
          }
        },
        series: [{
          name: '用户数',
          type: 'line',
          smooth: true,
          data: [120, 132, 101, 134, 90, 230, 210],
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(74, 144, 226, 0.3)' },
              { offset: 1, color: 'rgba(74, 144, 226, 0.05)' }
            ])
          },
          lineStyle: {
            color: '#4a90e2',
            width: 3
          },
          itemStyle: {
            color: '#4a90e2'
          },
          emphasis: {
            focus: 'series'
          }
        }]
      }
      userTrendChartInstance.setOption(option)
    }
    
    // 初始化系统使用分布图
    const initUsageChart = () => {
      if (!usageChart.value) return
      
      usageChartInstance = echarts.init(usageChart.value)
      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          textStyle: {
            color: '#8b9dc3'
          }
        },
        series: [{
          name: '使用分布',
          type: 'pie',
          radius: ['40%', '70%'],
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#0a1929',
            borderWidth: 2
          },
          label: {
            show: true,
            color: '#8b9dc3'
          },
          emphasis: {
            label: {
              show: true,
              fontSize: 16,
              fontWeight: 'bold'
            }
          },
          data: [
            { value: 35, name: 'AI助手', itemStyle: { color: '#4a90e2' } },
            { value: 25, name: '用户管理', itemStyle: { color: '#00d4ff' } },
            { value: 20, name: '系统监控', itemStyle: { color: '#7b2ff7' } },
            { value: 20, name: '其他', itemStyle: { color: '#f093fb' } }
          ]
        }]
      }
      usageChartInstance.setOption(option)
    }
    
    // 初始化实时数据监控图
    const initRealtimeChart = () => {
      if (!realtimeChart.value) return
      
      realtimeChartInstance = echarts.init(realtimeChart.value)
      
      // 生成模拟数据
      const categories = []
      const data1 = []
      const data2 = []
      const data3 = []
      
      for (let i = 0; i < 24; i++) {
        categories.push(i + ':00')
        data1.push(Math.floor(Math.random() * 100) + 50)
        data2.push(Math.floor(Math.random() * 100) + 30)
        data3.push(Math.floor(Math.random() * 100) + 20)
      }
      
      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'cross'
          }
        },
        legend: {
          data: ['用户访问', 'API调用', '数据处理'],
          textStyle: {
            color: '#8b9dc3',
          },
          top: '8%',  // 距离顶部8%，让图例往下移动
          itemGap: 100  // 图例项之间的间距
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: categories,
          axisLine: {
            lineStyle: {
              color: '#4a90e2'
            }
          },
          axisLabel: {
            color: '#8b9dc3'
          }
        },
        yAxis: {
          type: 'value',
          axisLine: {
            lineStyle: {
              color: '#4a90e2'
            }
          },
          axisLabel: {
            color: '#8b9dc3'
          },
          splitLine: {
            lineStyle: {
              color: 'rgba(74, 144, 226, 0.1)'
            }
          }
        },
        series: [
          {
            name: '用户访问',
            type: 'line',
            smooth: true,
            data: data1,
            lineStyle: {
              color: '#4a90e2',
              width: 2
            },
            itemStyle: {
              color: '#4a90e2'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(74, 144, 226, 0.3)' },
                { offset: 1, color: 'rgba(74, 144, 226, 0.05)' }
              ])
            }
          },
          {
            name: 'API调用',
            type: 'line',
            smooth: true,
            data: data2,
            lineStyle: {
              color: '#00d4ff',
              width: 2
            },
            itemStyle: {
              color: '#00d4ff'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(0, 212, 255, 0.3)' },
                { offset: 1, color: 'rgba(0, 212, 255, 0.05)' }
              ])
            }
          },
          {
            name: '数据处理',
            type: 'line',
            smooth: true,
            data: data3,
            lineStyle: {
              color: '#7b2ff7',
              width: 2
            },
            itemStyle: {
              color: '#7b2ff7'
            },
            areaStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: 'rgba(123, 47, 247, 0.3)' },
                { offset: 1, color: 'rgba(123, 47, 247, 0.05)' }
              ])
            }
          }
        ]
      }
      realtimeChartInstance.setOption(option)
    }
    
    // 更新图表数据
    const updateCharts = () => {
      if (userTrendChartInstance) {
        // 根据实际数据更新用户趋势图
        const newData = Array.from({ length: 7 }, () => 
          Math.floor(Math.random() * 50) + userStats.totalUsers - 25
        )
        userTrendChartInstance.setOption({
          series: [{
            data: newData
          }]
        })
      }
      
      if (usageChartInstance) {
        // 更新使用分布图
        const total = userStats.totalUsers || 100
        usageChartInstance.setOption({
          series: [{
            data: [
              { value: Math.floor(total * 0.35), name: 'AI助手' },
              { value: Math.floor(total * 0.25), name: '用户管理' },
              { value: Math.floor(total * 0.20), name: '系统监控' },
              { value: Math.floor(total * 0.20), name: '其他' }
            ]
          }]
        })
      }
    }
    
    // 处理窗口大小变化
    const handleResize = () => {
      userTrendChartInstance?.resize()
      usageChartInstance?.resize()
      realtimeChartInstance?.resize()
    }
    
    // 处理菜单选择
    const handleMenuSelect = (index) => {
      activeMenu.value = index
      switch (index) {
        case 'users':
          goToUsers()
          break
        case 'redis':
          goToRedis()
          break
        case 'monitor':
          goToMonitor()
          break
        case 'ai-chat':
          goToAiChat()
          break
        case 'chat-analysis':
          goToChatAnalysis()
          break
        case 'workflow':
          goToWorkflow()
          break
        case 'knowledge-vue3':
          goToKnowledge('vue3')
          break
        case 'knowledge-react':
          goToKnowledge('react')
          break
        case 'knowledge-summary':
          goToKnowledge('vue3', 'summary')
          break
        case 'tools':
          goToTools()
          break
      }
    }
    
    // 处理用户下拉菜单
    const handleCommand = (command) => {
      switch (command) {
        case 'profile':
          ElMessage.info('个人资料功能开发中...')
          break
        case 'logout':
          handleLogout()
          break
      }
    }
    
    // 退出登录
    const handleLogout = async () => {
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        // 清除用户信息
        store.commit('CLEAR_USER')
        store.commit('CLEAR_TOKEN')
        
        ElMessage.success('已退出登录')
        router.push('/login')
      } catch {
        // 用户取消
      }
    }
    
    // 导航方法
    const goToUsers = () => {
      router.push('/users')
    }
    
    const goToRedis = () => {
      router.push('/redis')
    }
    
    const goToMonitor = () => {
      router.push('/monitor')
    }
    
    const goToAiChat = () => {
      router.push('/ai-chat')
    }
    
    const goToChatAnalysis = () => {
      router.push('/chat-analysis')
    }
    
    const goToWorkflow = () => {
      router.push('/workflow')
    }
    
    const goToKnowledge = (tab = 'vue3', mode = 'learning') => {
      if (mode === 'summary') {
        router.push({ path: '/knowledge', query: { mode: 'summary' } })
        return
      }
      router.push({ path: '/knowledge', query: { tab } })
    }
    
    const goToTools = () => {
      router.push('/tools')
    }
    
    const refreshData = () => {
      loadStats()
      ElMessage.success('数据已刷新')
    }
    
    // 组件挂载时执行
    onMounted(async () => {
      getUserInfo()
      await loadStats()
      
      await nextTick()
      initUserTrendChart()
      initUsageChart()
      initRealtimeChart()
      
      window.addEventListener('resize', handleResize)
    })
    
    // 组件卸载时清理
    onBeforeUnmount(() => {
      window.removeEventListener('resize', handleResize)
      userTrendChartInstance?.dispose()
      usageChartInstance?.dispose()
      realtimeChartInstance?.dispose()
    })
    
    return {
      activeMenu,
      userInfo,
      userStats,
      redisStatus,
      userTrendChart,
      usageChart,
      realtimeChart,
      handleMenuSelect,
      handleCommand,
      goToUsers,
      goToRedis,
      goToMonitor,
      goToAiChat,
      goToChatAnalysis,
      goToWorkflow,
      goToKnowledge,
      goToTools,
      refreshData
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
  position: relative;
  overflow: hidden;
}

/* 科技感背景 */
.tech-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  background: linear-gradient(135deg, #0a1929 0%, #1a2332 50%, #0f1419 100%);
  overflow: hidden;
}

.grid-pattern {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: 
    linear-gradient(rgba(74, 144, 226, 0.1) 1px, transparent 1px),
    linear-gradient(90deg, rgba(74, 144, 226, 0.1) 1px, transparent 1px);
  background-size: 50px 50px;
  animation: gridMove 20s linear infinite;
}

@keyframes gridMove {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(50px, 50px);
  }
}

.glow-effect {
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(74, 144, 226, 0.15) 0%, transparent 70%);
  animation: glowPulse 4s ease-in-out infinite;
}

@keyframes glowPulse {
  0%, 100% {
    opacity: 0.5;
    transform: scale(1);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.1);
  }
}

/* 毛玻璃效果卡片 */
.glass-card {
  background: rgba(255, 255, 255, 0.05);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  transition: all 0.3s ease;
}

.glass-card:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(74, 144, 226, 0.5);
  box-shadow: 0 12px 40px rgba(74, 144, 226, 0.2);
  transform: translateY(-2px);
}

.dashboard-header {
  background: rgba(10, 25, 41, 0.8);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(74, 144, 226, 0.2);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  position: relative;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  font-size: 28px;
  color: #4a90e2;
  animation: logoRotate 3s linear infinite;
}

@keyframes logoRotate {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

.header-left h1 {
  background: linear-gradient(135deg, #4a90e2 0%, #00d4ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 22px;
  font-weight: 700;
  margin: 0;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #8b9dc3;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.user-info:hover {
  background: rgba(74, 144, 226, 0.1);
  color: #4a90e2;
}

.user-info .el-icon {
  margin: 0 5px;
}

.dashboard-sidebar {
  background: rgba(10, 25, 41, 0.6);
  backdrop-filter: blur(10px);
  border-right: 1px solid rgba(74, 144, 226, 0.2);
  position: relative;
  z-index: 10;
}

.sidebar-menu {
  border: none;
  background: transparent;
}

.sidebar-menu .el-sub-menu {
  margin: 5px 10px;
  border-radius: 6px;
}

.sidebar-menu .el-sub-menu .el-sub-menu__title {
  height: 50px;
  line-height: 50px;
  color: #8b9dc3;
  font-weight: 600;
  border-radius: 6px;
}

.sidebar-menu .el-sub-menu .el-sub-menu__title:hover {
  background: rgba(74, 144, 226, 0.1);
  color: #4a90e2;
}

.sidebar-menu .el-sub-menu .el-menu-item {
  margin: 2px 0;
  padding-left: 50px !important;
  height: 45px;
  line-height: 45px;
  font-size: 14px;
  color: #8b9dc3;
}

.sidebar-menu .el-sub-menu .el-menu-item:hover {
  background: rgba(74, 144, 226, 0.1);
  color: #4a90e2;
}

.sidebar-menu .el-sub-menu .el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(74, 144, 226, 0.3) 0%, rgba(0, 212, 255, 0.3) 100%);
  color: #fff;
}

.dashboard-main {
  background: transparent;
  padding: 20px;
  position: relative;
  height: calc(100vh - 70px);
  z-index: 1;
  overflow-y: auto;
}

/* 欢迎区域 */
.welcome-section {
  padding: 40px;
  border-radius: 16px;
  margin-bottom: 20px;
  position: relative;
  overflow: hidden;
}

.welcome-content {
  position: relative;
  z-index: 2;
}

.welcome-title {
  margin: 0 0 10px 0;
  font-size: 32px;
  font-weight: 700;
}

.gradient-text {
  background: linear-gradient(135deg, #4a90e2 0%, #00d4ff 50%, #7b2ff7 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: gradientShift 3s ease infinite;
  background-size: 200% 200%;
}

@keyframes gradientShift {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

.welcome-subtitle {
  color: #8b9dc3;
  font-size: 16px;
  margin: 0;
}

.welcome-decoration {
  position: absolute;
  top: 20px;
  right: 30px;
  z-index: 1;
}

.pulse-dot {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(74, 144, 226, 0.3) 0%, transparent 70%);
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.5;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.8;
  }
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  border-radius: 12px;
  padding: 20px;
  position: relative;
  overflow: hidden;
  height: 140px;
}

.stats-content {
  display: flex;
  align-items: center;
  position: relative;
  z-index: 2;
}

.stats-icon {
  width: 70px;
  height: 70px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 28px;
  color: white;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.3);
}

.stats-icon.users {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stats-icon.active {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stats-icon.redis {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stats-icon.system {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stats-info h3 {
  color: #8b9dc3;
  font-size: 14px;
  margin: 0 0 8px 0;
  font-weight: 500;
}

.stats-number {
  color: #fff;
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 5px 0;
}

.stats-number.status-online {
  color: #43e97b;
}

.stats-number.status-offline {
  color: #f5576c;
}

.stats-trend {
  font-size: 12px;
  color: #8b9dc3;
}

.stats-trend.trend-up {
  color: #43e97b;
}

.stats-trend.trend-down {
  color: #f5576c;
}

.stats-glow {
  position: absolute;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  filter: blur(60px);
  opacity: 0.3;
  z-index: 1;
}

.users-glow {
  background: #667eea;
  top: -50px;
  right: -50px;
}

.active-glow {
  background: #f093fb;
  top: -50px;
  right: -50px;
}

.redis-glow {
  background: #4facfe;
  top: -50px;
  right: -50px;
}

.system-glow {
  background: #43e97b;
  top: -50px;
  right: -50px;
}

/* 图表区域 */
.charts-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
  /* height: 400px; */
}

.chart-card :deep(.el-card__header) {
  background: transparent;
  border-bottom: 1px solid rgba(74, 144, 226, 0.2);
  padding: 15px 20px;
}

.chart-card :deep(.el-card__body) {
  padding: 20px;
  height: calc(100% - 60px);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #4a90e2;
  font-weight: 600;
  font-size: 16px;
}

.card-header .el-icon {
  font-size: 20px;
}

.chart-container {
  width: 100%;
  height: 100%;
  min-height: 320px;
}

.chart-container-large {
  width: 100%;
  height: 100%;
  min-height: 400px;
}

/* 快速操作 */
.quick-actions {
  border-radius: 12px;
}

.quick-actions :deep(.el-card__header) {
  background: transparent;
  border-bottom: 1px solid rgba(74, 144, 226, 0.2);
  padding: 15px 20px;
}

.quick-actions :deep(.el-card__body) {
  padding: 20px;
}

.action-btn {
  width: 100%;
  height: 60px;
  font-size: 14px;
  border-radius: 8px;
  background: rgba(74, 144, 226, 0.1);
  border: 1px solid rgba(74, 144, 226, 0.3);
  color: #4a90e2;
  transition: all 0.3s ease;
}

.action-btn:hover {
  background: rgba(74, 144, 226, 0.2);
  border-color: #4a90e2;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.3);
}

.action-btn .el-icon {
  margin-right: 5px;
}

/* 滚动条样式 */
.dashboard-main::-webkit-scrollbar {
  width: 8px;
}

.dashboard-main::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 4px;
}

.dashboard-main::-webkit-scrollbar-thumb {
  background: rgba(74, 144, 226, 0.5);
  border-radius: 4px;
}

.dashboard-main::-webkit-scrollbar-thumb:hover {
  background: rgba(74, 144, 226, 0.7);
}
</style>
