<template>
  <div class="user-management">
    <el-container>
      <!-- 头部导航 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>用户管理</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="showCreateDialog">
            <el-icon><Plus /></el-icon>
            新增用户
          </el-button>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="page-main">
        <!-- 返回按钮 -->
        <BackButton />
        <!-- 搜索和筛选区域 -->
        <el-card class="search-card" shadow="never">
          <el-form :model="searchForm" :inline="true" class="search-form">
            <el-form-item label="关键词">
              <el-input
                v-model="searchForm.keyword"
                placeholder="搜索用户名、邮箱、昵称或手机号"
                clearable
                @keyup.enter="handleSearch"
                style="width: 300px"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="状态">
              <el-select 
                v-model="searchForm.status" 
                placeholder="选择状态" 
                clearable
                style="width: 150px"
              >
                <el-option label="全部" value="" />
                <el-option label="激活" value="ACTIVE" />
                <el-option label="未激活" value="INACTIVE" />
                <el-option label="锁定" value="LOCKED" />
                <el-option label="已删除" value="DELETED" />
              </el-select>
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
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 用户列表 -->
        <el-card class="table-card" shadow="never">
          <template #header>
            <div class="card-header">
              <span>用户列表</span>
              <div class="header-actions">
                <el-button 
                  type="danger" 
                  :disabled="selectedUsers.length === 0"
                  @click="handleBatchDelete"
                >
                  <el-icon><Delete /></el-icon>
                  批量删除
                </el-button>
                <el-button @click="loadUsers">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </template>

          <div class="table-container">

          <el-table
            v-loading="loading"
            :data="userList"
            @selection-change="handleSelectionChange"
            stripe
            border
            style="width: 100%"
            table-layout="fixed"
          >
            <el-table-column type="selection" width="55" />
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" min-width="120" />
            <el-table-column prop="email" label="邮箱" min-width="200" />
            <el-table-column prop="nickname" label="昵称" min-width="120" />
            <el-table-column prop="phone" label="手机号" min-width="130" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">
                  {{ getStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" min-width="160">
              <template #default="{ row }">
                {{ formatDate(row.createdAt) }}
              </template>
            </el-table-column>
            <el-table-column prop="updatedAt" label="更新时间" min-width="160">
              <template #default="{ row }">
                {{ formatDate(row.updatedAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-button size="small" @click="handleEdit(row)" title="编辑">
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button 
                    size="small" 
                    :type="row.status === 'ACTIVE' ? 'warning' : 'success'"
                    @click="handleToggleStatus(row)"
                    :title="row.status === 'ACTIVE' ? '禁用' : '启用'"
                  >
                    {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
                  </el-button>
                  <el-button size="small" type="danger" @click="handleDelete(row)" title="删除">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
          </div>

          <!-- 分页 -->
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pagination.currentPage"
              v-model:page-size="pagination.pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="pagination.total"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </el-card>
      </el-main>
    </el-container>

    <!-- 创建/编辑用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userFormRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!userForm.id">
          <el-input 
            v-model="userForm.password" 
            type="password" 
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="userForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="userForm.status" placeholder="选择状态">
            <el-option label="激活" value="ACTIVE" />
            <el-option label="未激活" value="INACTIVE" />
            <el-option label="锁定" value="LOCKED" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ userForm.id ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Search, Refresh, Delete, Edit,
  User, ArrowDown, DataBoard, Monitor, Check
} from '@element-plus/icons-vue'
import BackButton from '@/components/BackButton.vue'
import { 
  getUserPage, 
  createUser, 
  updateUser, 
  deleteUser, 
  batchDeleteUsers,
  updateUserStatus,
  searchUsers
} from '@/api/user'

export default {
  name: 'UserManagement',
  components: {
    Plus, Search, Refresh, Delete, Edit,
    User, ArrowDown, DataBoard, Monitor, Check,
    BackButton
  },
  setup() {
    // 响应式数据
    const loading = ref(false)
    const submitting = ref(false)
    const dialogVisible = ref(false)
    const userList = ref([])
    const selectedUsers = ref([])

    // 搜索表单
    const searchForm = reactive({
      keyword: '',
      status: ''
    })

    // 分页数据
    const pagination = reactive({
      currentPage: 1,
      pageSize: 10,
      total: 0
    })

    // 用户表单
    const userForm = reactive({
      id: null,
      username: '',
      email: '',
      password: '',
      nickname: '',
      phone: '',
      status: 'ACTIVE'
    })

    // 表单验证规则
    const userFormRules = {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
      ],
      email: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
      ],
      nickname: [
        { max: 50, message: '昵称长度不能超过 50 个字符', trigger: 'blur' }
      ],
      phone: [
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
      ]
    }

    const userFormRef = ref()

    // 计算属性
    const dialogTitle = computed(() => {
      return userForm.id ? '编辑用户' : '新增用户'
    })

    // 方法
    const loadUsers = async () => {
      loading.value = true
      try {
        const params = {
          page: pagination.currentPage - 1,
          size: pagination.pageSize,
          sort: 'id',
          direction: 'desc'
        }

        let response
        
        // 如果有搜索关键词，使用搜索API
        if (searchForm.keyword) {
          response = await searchUsers({
            keyword: searchForm.keyword,
            page: pagination.currentPage - 1,
            size: pagination.pageSize
          })
        } else {
          // 否则使用分页API
          response = await getUserPage(params)
        }

        if (response.data.success) {
          let users = response.data.data
          
          // 如果有状态筛选，在前端进行过滤
          if (searchForm.status) {
            users = users.filter(user => user.status === searchForm.status)
          }
          
          userList.value = users
          pagination.total = response.data.totalElements || response.data.total
          
          // 显示搜索结果提示
          if (searchForm.keyword || searchForm.status) {
            const keywordText = searchForm.keyword ? `关键词"${searchForm.keyword}"` : ''
            const statusText = searchForm.status ? `状态"${getStatusText(searchForm.status)}"` : ''
            const searchText = [keywordText, statusText].filter(Boolean).join(' + ')
            ElMessage.success(`搜索完成，找到 ${users.length} 条记录 (${searchText})`)
          }
        } else {
          ElMessage.error(response.data.message || '获取用户列表失败')
        }
      } catch (error) {
        console.error('获取用户列表失败:', error)
        ElMessage.error('获取用户列表失败')
      } finally {
        loading.value = false
      }
    }

    const handleSearch = () => {
      console.log('搜索参数:', searchForm)
      pagination.currentPage = 1
      loadUsers()
    }

    const handleReset = () => {
      searchForm.keyword = ''
      searchForm.status = ''
      pagination.currentPage = 1
      loadUsers()
    }

    const handleSizeChange = (size) => {
      pagination.pageSize = size
      pagination.currentPage = 1
      loadUsers()
    }

    const handleCurrentChange = (page) => {
      pagination.currentPage = page
      loadUsers()
    }

    const handleSelectionChange = (selection) => {
      selectedUsers.value = selection
    }

    const showCreateDialog = () => {
      resetUserForm()
      dialogVisible.value = true
    }

    const handleEdit = (row) => {
      Object.assign(userForm, {
        id: row.id,
        username: row.username,
        email: row.email,
        password: '',
        nickname: row.nickname,
        phone: row.phone,
        status: row.status
      })
      dialogVisible.value = true
    }

    const handleSubmit = async () => {
      if (!userFormRef.value) return

      try {
        await userFormRef.value.validate()
        submitting.value = true

        if (userForm.id) {
          // 更新用户
          const { password, ...updateData } = userForm
          const response = await updateUser(userForm.id, updateData)
          if (response.data.success) {
            ElMessage.success('用户更新成功')
            dialogVisible.value = false
            loadUsers()
          } else {
            ElMessage.error(response.data.message || '用户更新失败')
          }
        } else {
          // 创建用户
          const response = await createUser(userForm)
          if (response.data.success) {
            ElMessage.success('用户创建成功')
            dialogVisible.value = false
            loadUsers()
          } else {
            ElMessage.error(response.data.message || '用户创建失败')
          }
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('操作失败')
      } finally {
        submitting.value = false
      }
    }

    const handleDelete = async (row) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除用户 "${row.username}" 吗？`,
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await deleteUser(row.id)
        if (response.data.success) {
          ElMessage.success('用户删除成功')
          loadUsers()
        } else {
          ElMessage.error(response.data.message || '用户删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除用户失败:', error)
          ElMessage.error('删除用户失败')
        }
      }
    }

    const handleBatchDelete = async () => {
      if (selectedUsers.value.length === 0) {
        ElMessage.warning('请选择要删除的用户')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${selectedUsers.value.length} 个用户吗？`,
          '确认批量删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const ids = selectedUsers.value.map(user => user.id)
        const response = await batchDeleteUsers(ids)
        if (response.data.success) {
          ElMessage.success(`成功删除 ${response.data.deletedCount} 个用户`)
          loadUsers()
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

    const handleToggleStatus = async (row) => {
      const newStatus = row.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
      const action = newStatus === 'ACTIVE' ? '启用' : '禁用'

      try {
        await ElMessageBox.confirm(
          `确定要${action}用户 "${row.username}" 吗？`,
          `确认${action}`,
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const response = await updateUserStatus(row.id, newStatus)
        if (response.data.success) {
          ElMessage.success(`用户${action}成功`)
          loadUsers()
        } else {
          ElMessage.error(response.data.message || `用户${action}失败`)
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error(`${action}用户失败:`, error)
          ElMessage.error(`用户${action}失败`)
        }
      }
    }

    const handleDialogClose = () => {
      resetUserForm()
      if (userFormRef.value) {
        userFormRef.value.resetFields()
      }
    }

    const resetUserForm = () => {
      Object.assign(userForm, {
        id: null,
        username: '',
        email: '',
        password: '',
        nickname: '',
        phone: '',
        status: 'ACTIVE'
      })
    }

    const getStatusType = (status) => {
      const statusMap = {
        ACTIVE: 'success',
        INACTIVE: 'info',
        LOCKED: 'warning',
        DELETED: 'danger'
      }
      return statusMap[status] || 'info'
    }

    const getStatusText = (status) => {
      const statusMap = {
        ACTIVE: '激活',
        INACTIVE: '未激活',
        LOCKED: '锁定',
        DELETED: '已删除'
      }
      return statusMap[status] || status
    }

    const formatDate = (dateString) => {
      if (!dateString) return '-'
      return new Date(dateString).toLocaleString('zh-CN')
    }

    // 生命周期
    onMounted(() => {
      loadUsers()
    })

    return {
      loading,
      submitting,
      dialogVisible,
      userList,
      selectedUsers,
      searchForm,
      pagination,
      userForm,
      userFormRules,
      userFormRef,
      dialogTitle,
      loadUsers,
      handleSearch,
      handleReset,
      handleSizeChange,
      handleCurrentChange,
      handleSelectionChange,
      showCreateDialog,
      handleEdit,
      handleSubmit,
      handleDelete,
      handleBatchDelete,
      handleToggleStatus,
      handleDialogClose,
      getStatusType,
      getStatusText,
      formatDate
    }
  }
}
</script>

<style scoped>
.user-management {
  height: 100vh;
  background: #f5f5f5;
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

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.el-table {
  width: 100%;
}

.el-form-item {
  margin-bottom: 20px;
}

.el-dialog .el-form {
  padding: 0 20px;
}

.action-buttons {
  display: flex;
  gap: 6px;
  flex-wrap: nowrap;
  justify-content: flex-start;
  align-items: center;
  min-width: 200px;
}

.action-buttons .el-button {
  flex-shrink: 0;
  white-space: nowrap;
  padding: 5px 8px;
  font-size: 12px;
}

.action-buttons .el-button:first-child,
.action-buttons .el-button:last-child {
  min-width: 32px;
  padding: 5px;
}

/* 表格容器布局 */
.table-card {
  width: 100%;
}

.table-card .el-card__body {
  padding: 20px;
  width: 100%;
}

.table-container {
  width: 100%;
}

/* 响应式表格 */
@media (max-width: 1200px) {
  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }
  
  .action-buttons .el-button {
    width: 100%;
    margin: 0;
  }
}

/* 页面容器布局 */
.user-management {
  min-height: 100vh;
  width: 100%;
}

.page-main {
  padding: 20px;
}
</style>
