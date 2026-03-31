<template>
  <div class="workflow-container">
    <el-container>
      <!-- 头部 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>AI工作流管理</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="createWorkflow">
            <el-icon><Plus /></el-icon>
            创建工作流
          </el-button>
        </div>
      </el-header>

      <!-- 主要内容区 -->
      <el-main class="workflow-main">
        <!-- 工作流列表 -->
        <el-card class="workflow-card">
          <template #header>
            <div class="card-header">
              <span>工作流列表</span>
            </div>
          </template>

          <div class="workflow-list">
            <el-table :data="workflows" stripe style="width: 100%">
              <el-table-column prop="name" label="工作流名称" min-width="200" />
              <el-table-column
                prop="description"
                label="描述"
                min-width="300"
              />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="scope">
                  <el-tag
                    :type="
                      scope.row.status === 'published' ? 'success' : 'warning'
                    "
                    effect="light"
                  >
                    {{ scope.row.status === "published" ? "已发布" : "草稿" }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="200" />
              <el-table-column prop="updatedAt" label="更新时间" width="200" />
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <el-button
                    type="primary"
                    size="small"
                    @click="editWorkflow(scope.row.id)"
                    :icon="Edit"
                  >
                    编辑
                  </el-button>
                  <el-button
                    type="success"
                    size="small"
                    @click="executeWorkflow(scope.row.id)"
                    :icon="Promotion"
                  >
                    执行
                  </el-button>
                  <el-button
                    type="danger"
                    size="small"
                    @click="deleteWorkflow(scope.row)"
                    :icon="Delete"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive, onMounted } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Plus, Edit, Delete, Promotion } from "@element-plus/icons-vue";
import { useRouter } from "vue-router";
import { getWorkflows, deleteWorkflow } from "@/api/workflow";

export default {
  name: "Workflow",
  components: {
    Plus,
    Edit,
    Delete,
    Promotion,
  },
  setup() {
    // 初始化router
    const router = useRouter();

    // 响应式数据
    const workflows = ref([]);
    const loading = ref(false);

    // 加载工作流列表
    const loadWorkflows = async () => {
      loading.value = true;
      try {
        const response = await getWorkflows("user1"); // 暂时使用固定用户ID
        if (response.data) {
          workflows.value = response.data;
        }
      } catch (error) {
        console.error("加载工作流列表失败:", error);
        ElMessage.error("加载工作流列表失败");
      } finally {
        loading.value = false;
      }
    };

    // 创建工作流
    const createWorkflow = () => {
      // 跳转到创建工作流页面
      router.push("/workflow/create");
    };

    // 编辑工作流
    const editWorkflow = (id) => {
      // 跳转到编辑工作流页面
      router.push(`/workflow/edit/${id}`);
    };

    // 执行工作流
    const executeWorkflow = (id) => {
      // 跳转到执行工作流页面
      router.push(`/workflow/execute/${id}`);
    };

    // 删除工作流
    const handleDeleteWorkflow = async (workflow) => {
      try {
        await ElMessageBox.confirm(
          `确定要删除工作流 "${workflow.name}" 吗？`,
          "确认删除",
          {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
          }
        );

        await deleteWorkflow(workflow.id);
        ElMessage.success("删除工作流成功");
        // 重新加载工作流列表
        loadWorkflows();
      } catch (error) {
        if (error !== "cancel") {
          console.error("删除工作流失败:", error);
          ElMessage.error("删除工作流失败");
        }
      }
    };

    // 生命周期钩子
    onMounted(() => {
      loadWorkflows();
    });

    return {
      workflows,
      loading,
      createWorkflow,
      editWorkflow,
      executeWorkflow,
      deleteWorkflow: handleDeleteWorkflow,
    };
  },
};
</script>

<style scoped>
.workflow-container {
  height: 100vh;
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

.workflow-main {
  padding: 20px;
  background: #fafafa;
}

.workflow-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.workflow-list {
  margin-top: 10px;
}
</style>
