<template>
  <div class="redis-management">
    <el-container>
      <!-- 头部导航 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>Redis管理</h1>
        </div>
        <div class="header-right">
          <el-button type="success" @click="handleInitTestData">
            <el-icon><DataBoard /></el-icon>
            初始化测试数据
          </el-button>
          <el-button type="primary" @click="showAddKeyDialog">
            <el-icon><Plus /></el-icon>
            新增键值
          </el-button>
          <el-button type="danger" @click="handleFlushAll">
            <el-icon><Delete /></el-icon>
            清空所有
          </el-button>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="page-main">
        <!-- 返回按钮 -->
        <BackButton />
        <!-- Redis信息卡片 -->
        <el-row :gutter="20" class="info-row">
          <el-col :span="8">
            <el-card class="info-card">
              <div class="info-content">
                <div class="info-icon redis">
                  <el-icon><DataBoard /></el-icon>
                </div>
                <div class="info-text">
                  <h3>总键数</h3>
                  <p class="info-number">{{ redisInfo.totalKeys }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="info-card">
              <div class="info-content">
                <div class="info-icon status">
                  <el-icon><CircleCheck /></el-icon>
                </div>
                <div class="info-text">
                  <h3>连接状态</h3>
                  <p class="info-number">{{ redisInfo.status }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="info-card">
              <div class="info-content">
                <div class="info-icon time">
                  <el-icon><Clock /></el-icon>
                </div>
                <div class="info-text">
                  <h3>最后更新</h3>
                  <p class="info-number">{{ formatTime(redisInfo.timestamp) }}</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 搜索和操作区域 -->
        <el-card class="search-card" shadow="never">
          <el-form :model="searchForm" :inline="true" class="search-form">
            <el-form-item label="键模式">
              <el-input
                v-model="searchForm.pattern"
                placeholder="输入键模式，如: user:*"
                clearable
                @keyup.enter="handleSearch"
                style="width: 300px"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSearch">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="handleReset">
                <el-icon><Refresh /></el-icon>
                重置
              </el-button>
              <el-button @click="loadRedisInfo">
                <el-icon><Refresh /></el-icon>
                刷新信息
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- Redis键列表 -->
        <el-card class="table-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>Redis键列表</span>
              <div class="header-actions">
                <el-button 
                  type="danger" 
                  :disabled="selectedKeys.length === 0"
                  @click="handleBatchDelete"
                >
                  <el-icon><Delete /></el-icon>
                  批量删除
                </el-button>
                <el-button @click="loadKeys">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </template>

          <el-table
            v-loading="loading"
            :data="keyList"
            @selection-change="handleSelectionChange"
            stripe
            border
            style="width: 100%"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="key" label="键名" min-width="200">
              <template #default="{ row }">
                <el-text type="primary" class="key-text">{{ row.key }}</el-text>
              </template>
            </el-table-column>
            <el-table-column prop="value" label="值" min-width="150">
              <template #default="{ row }">
                <el-text class="value-text">{{ formatValue(row.value) }}</el-text>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="getTypeTagType(row.type)">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="expire" label="过期时间" width="120">
              <template #default="{ row }">
                <el-text :type="getExpireTextType(row.expire)">
                  {{ formatExpire(row.expire) }}
                </el-text>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button size="small" @click="handleViewKey(row)" title="查看">
                    <el-icon><View /></el-icon>
                  </el-button>
                  <el-button size="small" @click="handleEditKey(row)" title="编辑">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button size="small" @click="handleSetExpire(row)" title="设置过期">
                    <el-icon><Timer /></el-icon>
                  </el-button>
                  <el-button size="small" @click="handleIncrement(row)" title="递增">
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button size="small" @click="handleDecrement(row)" title="递减">
                    <el-icon><Minus /></el-icon>
                  </el-button>
                  <el-button size="small" type="danger" @click="handleDeleteKey(row)" title="删除">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-main>
    </el-container>

    <!-- 新增/编辑键值对话框 -->
    <el-dialog
      v-model="keyDialogVisible"
      :title="keyDialogTitle"
      width="600px"
      @close="handleKeyDialogClose"
    >
      <el-form
        ref="keyFormRef"
        :model="keyForm"
        :rules="keyFormRules"
        label-width="100px"
      >
        <el-form-item label="键名" prop="key">
          <el-input v-model="keyForm.key" placeholder="请输入键名" />
        </el-form-item>
        <el-form-item label="值" prop="value">
          <el-input 
            v-model="keyForm.value" 
            type="textarea" 
            :rows="4"
            placeholder="请输入值"
          />
        </el-form-item>
        <el-form-item label="过期时间">
          <el-input-number 
            v-model="keyForm.timeout" 
            :min="0" 
            placeholder="秒，0表示永不过期"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #666;">秒（0表示永不过期）</span>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="keyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleKeySubmit" :loading="submitting">
          {{ keyForm.isEdit ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看键值对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="键值详情"
      width="600px"
    >
      <el-descriptions :column="1" border>
        <el-descriptions-item label="键名">
          <el-text type="primary">{{ currentKey.key }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="值">
          <el-text>{{ currentKey.value }}</el-text>
        </el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeTagType(currentKey.type)">{{ currentKey.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="过期时间">
          <el-text :type="getExpireTextType(currentKey.expire)">
            {{ formatExpire(currentKey.expire) }}
          </el-text>
        </el-descriptions-item>
        <el-descriptions-item label="是否存在">
          <el-tag :type="currentKey.exists ? 'success' : 'danger'">
            {{ currentKey.exists ? '存在' : '不存在' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 设置过期时间对话框 -->
    <el-dialog
      v-model="expireDialogVisible"
      title="设置过期时间"
      width="400px"
    >
      <el-form :model="expireForm" label-width="100px">
        <el-form-item label="键名">
          <el-input v-model="expireForm.key" disabled />
        </el-form-item>
        <el-form-item label="过期时间">
          <el-input-number 
            v-model="expireForm.timeout" 
            :min="0" 
            placeholder="秒"
            style="width: 200px"
          />
          <span style="margin-left: 10px; color: #666;">秒（0表示永不过期）</span>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="expireDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSetExpireSubmit" :loading="submitting">
          设置
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Delete, Search, Refresh, View, Edit, Timer, Minus,
  DataBoard, CircleCheck, Clock
} from '@element-plus/icons-vue'
import BackButton from '@/components/BackButton.vue'
import { 
  getAllRedisKeys, 
  setRedisKey, 
  deleteRedisKey, 
  batchDeleteRedisKeys,
  getRedisKeyInfo,
  setRedisExpire,
  incrementRedisKey,
  decrementRedisKey,
  getRedisInfo,
  flushAllRedisKeys,
  initRedisTestData,
  clearRedisTestData
} from '@/api/system'

export default {
  name: 'RedisManagement',
  components: {
    Plus, Delete, Search, Refresh, View, Edit, Timer, Minus,
    DataBoard, CircleCheck, Clock,
    BackButton
  },
  setup() {
    // 响应式数据
    const loading = ref(false)
    const submitting = ref(false)
    const keyDialogVisible = ref(false)
    const viewDialogVisible = ref(false)
    const expireDialogVisible = ref(false)
    const keyList = ref([])
    const selectedKeys = ref([])

    // Redis信息
    const redisInfo = reactive({
      totalKeys: 0,
      status: 'unknown',
      timestamp: 0
    })

    // 搜索表单
    const searchForm = reactive({
      pattern: '*'
    })

    // 键表单
    const keyForm = reactive({
      key: '',
      value: '',
      timeout: 0,
      isEdit: false
    })

    // 过期时间表单
    const expireForm = reactive({
      key: '',
      timeout: 0
    })

    // 当前查看的键
    const currentKey = reactive({
      key: '',
      value: '',
      type: '',
      expire: -1,
      exists: false
    })

    // 表单验证规则
    const keyFormRules = {
      key: [
        { required: true, message: '请输入键名', trigger: 'blur' }
      ],
      value: [
        { required: true, message: '请输入值', trigger: 'blur' }
      ]
    }

    const keyFormRef = ref()

    // 计算属性
    const keyDialogTitle = computed(() => {
      return keyForm.isEdit ? '编辑键值' : '新增键值'
    })

    // 方法
    const loadRedisInfo = async () => {
      try {
        const response = await getRedisInfo()
        if (response.data.success) {
          Object.assign(redisInfo, response.data.data)
        }
      } catch (error) {
        console.error('获取Redis信息失败:', error)
        ElMessage.error('获取Redis信息失败')
      }
    }

    const loadKeys = async () => {
      loading.value = true
      try {
        const response = await getAllRedisKeys(searchForm.pattern)
        if (response.data.success) {
          const keys = response.data.keys || []
          keyList.value = keys.map(key => ({
            key,
            value: '',
            type: 'String',
            expire: -1
          }))
          
          // 获取每个键的详细信息
          for (let i = 0; i < keyList.value.length; i++) {
            try {
              const keyInfoResponse = await getRedisKeyInfo(keyList.value[i].key)
              if (keyInfoResponse.data.success) {
                const keyInfo = keyInfoResponse.data.data
                keyList.value[i] = {
                  key: keyInfo.key,
                  value: keyInfo.value,
                  type: keyInfo.type,
                  expire: keyInfo.expire,
                  exists: keyInfo.exists
                }
              }
            } catch (error) {
              console.error(`获取键 ${keyList.value[i].key} 信息失败:`, error)
            }
          }
        } else {
          ElMessage.error(response.data.message || '获取键列表失败')
        }
      } catch (error) {
        console.error('获取键列表失败:', error)
        ElMessage.error('获取键列表失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      loadKeys()
    }

    const handleReset = () => {
      searchForm.pattern = '*'
      loadKeys()
    }

    const handleSelectionChange = (selection) => {
      selectedKeys.value = selection
    }

    const showAddKeyDialog = () => {
      resetKeyForm()
      keyDialogVisible.value = true
    }

    const handleEditKey = (row) => {
      Object.assign(keyForm, {
        key: row.key,
        value: row.value,
        timeout: row.expire === -1 ? 0 : row.expire,
        isEdit: true
      })
      keyDialogVisible.value = true
    }

    const handleViewKey = async (row) => {
      try {
        const response = await getRedisKeyInfo(row.key)
        if (response.data.success) {
          Object.assign(currentKey, response.data.data)
          viewDialogVisible.value = true
        } else {
          ElMessage.error(response.data.message || '获取键信息失败')
        }
      } catch (error) {
        console.error('获取键信息失败:', error)
        ElMessage.error('获取键信息失败')
      }
    }

    const handleSetExpire = (row) => {
      Object.assign(expireForm, {
        key: row.key,
        timeout: row.expire === -1 ? 0 : row.expire
      })
      expireDialogVisible.value = true
    }

    const handleIncrement = async (row) => {
      try {
        const response = await incrementRedisKey(row.key)
        if (response.data.success) {
          ElMessage.success(`递增成功，新值: ${response.data.value}`)
          loadKeys()
        } else {
          ElMessage.error(response.data.message || '递增失败')
        }
      } catch (error) {
        console.error('递增失败:', error)
        ElMessage.error('递增失败')
      }
    }

    const handleDecrement = async (row) => {
      try {
        const response = await decrementRedisKey(row.key)
        if (response.data.success) {
          ElMessage.success(`递减成功，新值: ${response.data.value}`)
          loadKeys()
        } else {
          ElMessage.error(response.data.message || '递减失败')
        }
      } catch (error) {
        console.error('递减失败:', error)
        ElMessage.error('递减失败')
      }
    }

    const handleDeleteKey = async (row) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除键 "${row.key}" 吗？`,
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await deleteRedisKey(row.key)
        if (response.data.success) {
          ElMessage.success('删除成功')
          loadKeys()
          loadRedisInfo()
        } else {
          ElMessage.error(response.data.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除键失败:', error)
          ElMessage.error('删除键失败')
        }
      }
    }

    const handleBatchDelete = async () => {
      if (selectedKeys.value.length === 0) {
        ElMessage.warning('请选择要删除的键')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${selectedKeys.value.length} 个键吗？`,
          '确认批量删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const keys = selectedKeys.value.map(item => item.key)
        const response = await batchDeleteRedisKeys(keys)
        if (response.data.success) {
          ElMessage.success(`成功删除 ${response.data.deletedCount} 个键`)
          loadKeys()
          loadRedisInfo()
        } else {
          ElMessage.error(response.data.message || '批量删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除失败:', error)
          ElMessage.error('批量删除失败')
        }
      }
    }

    const handleInitTestData = async () => {
      try {
        await ElMessageBox.confirm(
          '确定要初始化Redis测试数据吗？这将清空现有数据并创建测试数据。',
          '确认初始化',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await initRedisTestData()
        if (response.data.success) {
          ElMessage.success(`测试数据初始化成功，创建了 ${response.data.data.totalKeys} 个键`)
          loadKeys()
          loadRedisInfo()
        } else {
          ElMessage.error(response.data.message || '初始化失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('初始化测试数据失败:', error)
          ElMessage.error('初始化失败')
        }
      }
    }

    const handleFlushAll = async () => {
      try {
        await ElMessageBox.confirm(
          '确定要清空所有Redis键吗？此操作不可恢复！',
          '确认清空',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await flushAllRedisKeys()
        if (response.data.success) {
          ElMessage.success(`清空成功，删除了 ${response.data.deletedCount} 个键`)
          loadKeys()
          loadRedisInfo()
        } else {
          ElMessage.error(response.data.message || '清空失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('清空失败:', error)
          ElMessage.error('清空失败')
        }
      }
    }

    const handleKeySubmit = async () => {
      if (!keyFormRef.value) return

      try {
        await keyFormRef.value.validate()
        submitting.value = true

        const response = await setRedisKey(
          keyForm.key, 
          keyForm.value, 
          keyForm.timeout || 0
        )
        
        if (response.data.success) {
          ElMessage.success(keyForm.isEdit ? '更新成功' : '创建成功')
          keyDialogVisible.value = false
          loadKeys()
          loadRedisInfo()
        } else {
          ElMessage.error(response.data.message || '操作失败')
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleSetExpireSubmit = async () => {
      try {
        submitting.value = true

        const response = await setRedisExpire(expireForm.key, expireForm.timeout)
        
        if (response.data.success) {
          ElMessage.success('设置过期时间成功')
          expireDialogVisible.value = false
          loadKeys()
        } else {
          ElMessage.error(response.data.message || '设置失败')
        }
      } catch (error) {
        console.error('设置过期时间失败:', error)
        ElMessage.error('设置失败')
      } finally {
        submitting.value = false
      }
    }

    const handleKeyDialogClose = () => {
      resetKeyForm()
      if (keyFormRef.value) {
        keyFormRef.value.resetFields()
      }
    }

    const resetKeyForm = () => {
      Object.assign(keyForm, {
        key: '',
        value: '',
        timeout: 0,
        isEdit: false
      })
    }

    // 格式化方法
    const formatValue = (value) => {
      if (value === null || value === undefined) return '-'
      const str = String(value)
      return str.length > 50 ? str.substring(0, 50) + '...' : str
    }

    const formatExpire = (expire) => {
      if (expire === -1) return '永不过期'
      if (expire === -2) return '已过期'
      return `${expire}秒`
    }

    const formatTime = (timestamp) => {
      if (!timestamp) return '-'
      return new Date(timestamp).toLocaleString('zh-CN')
    }

    const getTypeTagType = (type) => {
      const typeMap = {
        'String': 'success',
        'Integer': 'warning',
        'Long': 'info',
        'Double': 'primary',
        'Boolean': 'danger'
      }
      return typeMap[type] || 'info'
    }

    const getExpireTextType = (expire) => {
      if (expire === -1) return 'info'
      if (expire === -2) return 'danger'
      if (expire < 60) return 'warning'
      return 'success'
    }

    // 生命周期
    onMounted(() => {
      loadRedisInfo()
      loadKeys()
    })

    return {
      loading,
      submitting,
      keyDialogVisible,
      viewDialogVisible,
      expireDialogVisible,
      keyList,
      selectedKeys,
      redisInfo,
      searchForm,
      keyForm,
      expireForm,
      currentKey,
      keyFormRules,
      keyFormRef,
      keyDialogTitle,
      loadRedisInfo,
      loadKeys,
      handleSearch,
      handleReset,
      handleSelectionChange,
      showAddKeyDialog,
      handleEditKey,
      handleViewKey,
      handleSetExpire,
      handleIncrement,
      handleDecrement,
      handleDeleteKey,
      handleBatchDelete,
      handleInitTestData,
      handleFlushAll,
      handleKeySubmit,
      handleSetExpireSubmit,
      handleKeyDialogClose,
      formatValue,
      formatExpire,
      formatTime,
      getTypeTagType,
      getExpireTextType
    }
  }
}
</script>

<style scoped>
.redis-management {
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

.info-row {
  margin-bottom: 20px;
}

.info-card {
  border-radius: 8px;
}

.info-content {
  display: flex;
  align-items: center;
}

.info-icon {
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

.info-icon.redis {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.info-icon.status {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.info-icon.time {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.info-text h3 {
  color: #333;
  font-size: 14px;
  margin-bottom: 5px;
}

.info-number {
  color: #333;
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  margin: 0;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
}

.search-form .el-form-item {
  margin-bottom: 0;
  margin-right: 0;
}

.search-form .el-form-item__label {
  white-space: nowrap;
  margin-right: 8px;
}

.table-card {
  min-height: 600px;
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

.action-buttons {
  display: flex;
  gap: 4px;
  flex-wrap: nowrap;
  justify-content: flex-start;
  align-items: center;
  min-width: 260px;
}

.action-buttons .el-button {
  flex-shrink: 0;
  white-space: nowrap;
  padding: 5px;
  font-size: 12px;
  min-width: 32px;
}

.key-text {
  font-family: 'Courier New', monospace;
  font-weight: 500;
}

.value-text {
  font-family: 'Courier New', monospace;
  font-size: 12px;
}

.el-form-item {
  margin-bottom: 20px;
}

.el-dialog .el-form {
  padding: 0 20px;
}
</style>
