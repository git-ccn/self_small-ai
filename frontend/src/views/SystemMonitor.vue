<template>
  <div class="system-monitor">
    <el-container>
      <!-- 头部导航 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>系统监控</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="refreshData">
            <el-icon><Refresh /></el-icon>
            刷新数据
          </el-button>
          <el-button 
            :type="autoRefresh ? 'success' : 'default'" 
            @click="toggleAutoRefresh"
          >
            <el-icon><Timer /></el-icon>
            {{ autoRefresh ? '停止自动刷新' : '开启自动刷新' }}
          </el-button>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="page-main">
        <!-- 返回按钮 -->
        <BackButton />
        <!-- 系统状态概览 -->
        <el-row :gutter="20" class="status-row">
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-content">
                <div class="status-icon app">
                  <el-icon><Monitor /></el-icon>
                </div>
                <div class="status-text">
                  <h3>应用状态</h3>
                  <p class="status-value" :class="systemStatus.status === 'UP' ? 'success' : 'danger'">
                    {{ systemStatus.status === 'UP' ? '运行正常' : '异常' }}
                  </p>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-content">
                <div class="status-icon redis">
                  <el-icon><DataBoard /></el-icon>
                </div>
                <div class="status-text">
                  <h3>Redis状态</h3>
                  <p class="status-value" :class="systemStatus.redis === 'UP' ? 'success' : 'danger'">
                    {{ systemStatus.redis === 'UP' ? '连接正常' : '连接异常' }}
                  </p>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-content">
                <div class="status-icon memory">
                  <el-icon><Cpu /></el-icon>
                </div>
                <div class="status-text">
                  <h3>内存使用率</h3>
                  <p class="status-value" :class="getMemoryStatusClass(metrics.memory?.heapUsagePercent)">
                    {{ metrics.memory?.heapUsagePercent || 0 }}%
                  </p>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="status-card">
              <div class="status-content">
                <div class="status-icon threads">
                  <el-icon><Connection /></el-icon>
                </div>
                <div class="status-text">
                  <h3>活跃线程</h3>
                  <p class="status-value info">
                    {{ metrics.threads?.count || 0 }}
                  </p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 系统信息详情 -->
        <el-row :gutter="20" class="info-row">
          <!-- 系统基本信息 -->
          <el-col :span="12">
            <el-card class="info-card">
              <template #header>
                <div class="card-header">
                  <span>系统信息</span>
                  <el-tag type="info">{{ systemInfo.version }}</el-tag>
                </div>
              </template>
              
              <el-descriptions :column="1" border>
                <el-descriptions-item label="应用名称">
                  {{ systemInfo.application }}
                </el-descriptions-item>
                <el-descriptions-item label="版本">
                  {{ systemInfo.version }}
                </el-descriptions-item>
                <el-descriptions-item label="运行时间">
                  {{ systemInfo.jvm?.uptimeText || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="JVM名称">
                  {{ systemInfo.jvm?.name || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="JVM版本">
                  {{ systemInfo.jvm?.version || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="JVM厂商">
                  {{ systemInfo.jvm?.vendor || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="操作系统">
                  {{ systemInfo.os?.name || '-' }} {{ systemInfo.os?.version || '' }}
                </el-descriptions-item>
                <el-descriptions-item label="系统架构">
                  {{ systemInfo.os?.arch || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="处理器数量">
                  {{ systemInfo.os?.processors || '-' }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>
          </el-col>

          <!-- 内存使用情况 -->
          <el-col :span="12">
            <el-card class="info-card">
              <template #header>
                <div class="card-header">
                  <span>内存使用情况</span>
                  <el-tag :type="getMemoryStatusType(metrics.memory?.heapUsagePercent)">
                    {{ metrics.memory?.heapUsagePercent || 0 }}%
                  </el-tag>
                </div>
              </template>
              
              <div class="memory-info">
                <div class="memory-item">
                  <div class="memory-label">堆内存使用</div>
                  <div class="memory-value">
                    {{ formatBytes(systemInfo.memory?.heapUsed) }} / {{ formatBytes(systemInfo.memory?.heapMax) }}
                  </div>
                  <el-progress 
                    :percentage="metrics.memory?.heapUsagePercent || 0" 
                    :color="getMemoryProgressColor(metrics.memory?.heapUsagePercent)"
                    :stroke-width="8"
                  />
                </div>
                
                <div class="memory-item">
                  <div class="memory-label">非堆内存使用</div>
                  <div class="memory-value">
                    {{ formatBytes(systemInfo.memory?.nonHeapUsed) }}
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 性能指标图表 -->
        <el-row :gutter="20" class="chart-row">
          <el-col :span="24">
            <el-card class="chart-card">
              <template #header>
                <div class="card-header">
                  <span>实时性能监控</span>
                  <div class="header-actions">
                    <el-button size="small" @click="clearChartData">
                      <el-icon><Delete /></el-icon>
                      清空数据
                    </el-button>
                  </div>
                </div>
              </template>
              
              <div class="chart-container">
                <div class="chart-item">
                  <h4>内存使用率趋势</h4>
                  <div class="chart-placeholder" ref="memoryChart">
                    <div class="chart-data">
                      <div 
                        v-for="(item, index) in chartData.memory" 
                        :key="index"
                        class="chart-bar"
                        :style="{ height: item + '%' }"
                        :title="`${item}%`"
                      ></div>
                    </div>
                  </div>
                </div>
                
                <div class="chart-item">
                  <h4>线程数趋势</h4>
                  <div class="chart-placeholder" ref="threadChart">
                    <div class="chart-data">
                      <div 
                        v-for="(item, index) in chartData.threads" 
                        :key="index"
                        class="chart-bar"
                        :style="{ height: (item / Math.max(...chartData.threads) * 100) + '%' }"
                        :title="`${item}`"
                      ></div>
                    </div>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 详细指标表格 -->
        <el-row :gutter="20" class="table-row">
          <el-col :span="24">
            <el-card class="table-card">
              <template #header>
                <div class="card-header">
                  <span>详细指标</span>
                  <el-tag type="info">最后更新: {{ lastUpdateTime }}</el-tag>
                </div>
              </template>
              
              <el-table :data="metricsTableData" stripe border>
                <el-table-column prop="category" label="类别" width="120" />
                <el-table-column prop="name" label="指标名称" width="200" />
                <el-table-column prop="value" label="当前值" width="150" />
                <el-table-column prop="unit" label="单位" width="100" />
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.statusType" size="small">
                      {{ row.status }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="description" label="描述" />
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Refresh, Timer, Monitor, DataBoard, Cpu, Connection, Delete
} from '@element-plus/icons-vue'
import BackButton from '@/components/BackButton.vue'
import { 
  getHealthStatus, 
  getSystemInfo, 
  getSystemMetrics,
  getRedisInfo
} from '@/api/system'

export default {
  name: 'SystemMonitor',
  components: {
    Refresh, Timer, Monitor, DataBoard, Cpu, Connection, Delete,
    BackButton
  },
  setup() {
    // 响应式数据
    const loading = ref(false)
    const autoRefresh = ref(false)
    const refreshInterval = ref(null)
    const lastUpdateTime = ref('')

    // 系统状态数据
    const systemStatus = reactive({
      status: 'UNKNOWN',
      redis: 'UNKNOWN'
    })

    const systemInfo = reactive({
      application: '',
      version: '',
      jvm: {},
      memory: {},
      threads: {},
      os: {},
      redis: {}
    })

    const metrics = reactive({
      memory: {},
      threads: {},
      uptime: {},
      redis: {}
    })

    // 图表数据
    const chartData = reactive({
      memory: [],
      threads: []
    })

    // 计算属性 - 表格数据
    const metricsTableData = computed(() => {
      return [
        {
          category: '内存',
          name: '堆内存使用率',
          value: `${metrics.memory?.heapUsagePercent || 0}%`,
          unit: '%',
          status: getMemoryStatus(metrics.memory?.heapUsagePercent),
          statusType: getMemoryStatusType(metrics.memory?.heapUsagePercent),
          description: 'JVM堆内存使用百分比'
        },
        {
          category: '内存',
          name: '堆内存使用量',
          value: `${metrics.memory?.heapUsedMB || 0}`,
          unit: 'MB',
          status: '正常',
          statusType: 'success',
          description: '当前堆内存使用量'
        },
        {
          category: '内存',
          name: '堆内存最大值',
          value: `${metrics.memory?.heapMaxMB || 0}`,
          unit: 'MB',
          status: '正常',
          statusType: 'success',
          description: 'JVM堆内存最大值'
        },
        {
          category: '线程',
          name: '当前线程数',
          value: `${metrics.threads?.count || 0}`,
          unit: '个',
          status: getThreadStatus(metrics.threads?.count),
          statusType: getThreadStatusType(metrics.threads?.count),
          description: '当前活跃线程数量'
        },
        {
          category: '线程',
          name: '峰值线程数',
          value: `${metrics.threads?.peak || 0}`,
          unit: '个',
          status: '正常',
          statusType: 'success',
          description: '历史峰值线程数量'
        },
        {
          category: '系统',
          name: '运行时间',
          value: metrics.uptime?.formatted || '-',
          unit: '',
          status: '正常',
          statusType: 'success',
          description: '应用运行总时间'
        },
        {
          category: 'Redis',
          name: '连接状态',
          value: metrics.redis?.status || 'UNKNOWN',
          unit: '',
          status: metrics.redis?.status === 'UP' ? '正常' : '异常',
          statusType: metrics.redis?.status === 'UP' ? 'success' : 'danger',
          description: 'Redis数据库连接状态'
        }
      ]
    })

    // 方法
    const loadSystemData = async () => {
      try {
        loading.value = true
        
        // 并行加载所有数据
        const [healthResponse, systemResponse, metricsResponse, redisResponse] = await Promise.all([
          getHealthStatus(),
          getSystemInfo(),
          getSystemMetrics(),
          getRedisInfo()
        ])

        // 处理健康状态
        if (healthResponse.data) {
          systemStatus.status = healthResponse.data.status || 'UNKNOWN'
          systemStatus.redis = healthResponse.data.components?.redis || 'UNKNOWN'
        }

        // 处理系统信息
        if (systemResponse.data.success) {
          Object.assign(systemInfo, systemResponse.data.data)
        }

        // 处理性能指标
        if (metricsResponse.data.success) {
          Object.assign(metrics, metricsResponse.data.data)
          
          // 更新图表数据
          updateChartData()
        }

        // 处理Redis信息
        if (redisResponse.data.success) {
          systemInfo.redis = redisResponse.data.data
        }

        lastUpdateTime.value = new Date().toLocaleString('zh-CN')
        
      } catch (error) {
        console.error('加载系统数据失败:', error)
        ElMessage.error('加载系统数据失败')
      } finally {
        loading.value = false
      }
    }

    const updateChartData = () => {
      // 更新内存使用率图表
      if (metrics.memory?.heapUsagePercent !== undefined) {
        chartData.memory.push(metrics.memory.heapUsagePercent)
        if (chartData.memory.length > 20) {
          chartData.memory.shift()
        }
      }

      // 更新线程数图表
      if (metrics.threads?.count !== undefined) {
        chartData.threads.push(metrics.threads.count)
        if (chartData.threads.length > 20) {
          chartData.threads.shift()
        }
      }
    }

    const refreshData = () => {
      loadSystemData()
      ElMessage.success('数据已刷新')
    }

    const toggleAutoRefresh = () => {
      autoRefresh.value = !autoRefresh.value
      
      if (autoRefresh.value) {
        refreshInterval.value = setInterval(() => {
          loadSystemData()
        }, 5000) // 每5秒刷新一次
        ElMessage.success('已开启自动刷新')
      } else {
        if (refreshInterval.value) {
          clearInterval(refreshInterval.value)
          refreshInterval.value = null
        }
        ElMessage.info('已停止自动刷新')
      }
    }

    const clearChartData = () => {
      chartData.memory = []
      chartData.threads = []
      ElMessage.success('图表数据已清空')
    }

    // 格式化方法
    const formatBytes = (bytes) => {
      if (!bytes) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
    }

    const getMemoryStatus = (percent) => {
      if (percent >= 90) return '危险'
      if (percent >= 80) return '警告'
      if (percent >= 60) return '正常'
      return '良好'
    }

    const getMemoryStatusType = (percent) => {
      if (percent >= 90) return 'danger'
      if (percent >= 80) return 'warning'
      if (percent >= 60) return 'success'
      return 'info'
    }

    const getMemoryStatusClass = (percent) => {
      if (percent >= 90) return 'danger'
      if (percent >= 80) return 'warning'
      if (percent >= 60) return 'success'
      return 'info'
    }

    const getMemoryProgressColor = (percent) => {
      if (percent >= 90) return '#f56c6c'
      if (percent >= 80) return '#e6a23c'
      if (percent >= 60) return '#67c23a'
      return '#409eff'
    }

    const getThreadStatus = (count) => {
      if (count >= 200) return '过高'
      if (count >= 100) return '正常'
      return '良好'
    }

    const getThreadStatusType = (count) => {
      if (count >= 200) return 'danger'
      if (count >= 100) return 'warning'
      return 'success'
    }

    // 生命周期
    onMounted(() => {
      loadSystemData()
    })

    onUnmounted(() => {
      if (refreshInterval.value) {
        clearInterval(refreshInterval.value)
      }
    })

    return {
      loading,
      autoRefresh,
      lastUpdateTime,
      systemStatus,
      systemInfo,
      metrics,
      chartData,
      metricsTableData,
      loadSystemData,
      refreshData,
      toggleAutoRefresh,
      clearChartData,
      formatBytes,
      getMemoryStatus,
      getMemoryStatusType,
      getMemoryStatusClass,
      getMemoryProgressColor,
      getThreadStatus,
      getThreadStatusType
    }
  }
}
</script>

<style scoped>
.system-monitor {
  min-height: 100vh;
  width: 100%;
}

.page-header {
  background: white;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left h1 {
  color: #333;
  font-size: 20px;
  font-weight: 600;
  margin: 0;
}

.page-main {
  padding: 20px;
}

.status-row, .info-row, .chart-row, .table-row {
  margin-bottom: 20px;
}

.status-card, .info-card, .chart-card, .table-card {
  border-radius: 8px;
}

.status-content {
  display: flex;
  align-items: center;
}

.status-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.status-icon.app {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.status-icon.redis {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.status-icon.memory {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.status-icon.threads {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.status-text h3 {
  color: #333;
  font-size: 14px;
  margin-bottom: 5px;
}

.status-value {
  color: #333;
  font-size: 18px;
  font-weight: 600;
  margin: 0;
}

.status-value.success {
  color: #67c23a;
}

.status-value.danger {
  color: #f56c6c;
}

.status-value.warning {
  color: #e6a23c;
}

.status-value.info {
  color: #409eff;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.memory-info {
  padding: 10px 0;
}

.memory-item {
  margin-bottom: 20px;
}

.memory-label {
  color: #666;
  font-size: 14px;
  margin-bottom: 5px;
}

.memory-value {
  color: #333;
  font-size: 16px;
  font-weight: 500;
  margin-bottom: 10px;
}

.chart-container {
  display: flex;
  gap: 40px;
  padding: 20px 0;
}

.chart-item {
  flex: 1;
}

.chart-item h4 {
  color: #333;
  font-size: 16px;
  margin-bottom: 15px;
  text-align: center;
}

.chart-placeholder {
  height: 200px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 10px;
  background: #fafafa;
}

.chart-data {
  display: flex;
  align-items: end;
  height: 100%;
  gap: 2px;
}

.chart-bar {
  flex: 1;
  background: linear-gradient(to top, #409eff, #67c23a);
  border-radius: 2px 2px 0 0;
  min-height: 2px;
  transition: all 0.3s ease;
}

.chart-bar:hover {
  background: linear-gradient(to top, #337ecc, #529b2e);
}

.el-descriptions {
  margin-top: 10px;
}

.el-progress {
  margin-top: 10px;
}
</style>
