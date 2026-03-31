<template>
  <div class="workflow-designer">
    <el-container>
      <!-- 头部 -->
      <el-header class="designer-header">
        <div class="header-left">
          <h1>{{ isEdit ? '编辑工作流' : '创建工作流' }}</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="saveWorkflow" :loading="saving">
            <el-icon><Check /></el-icon>
            保存
          </el-button>
          <el-button type="success" @click="debugWorkflow">
            <el-icon><VideoPlay /></el-icon>
            调试
          </el-button>
          <el-button @click="cancel">
            <el-icon><Close /></el-icon>
            取消
          </el-button>
        </div>
      </el-header>

      <el-container>
        <!-- 左侧面板 - 节点库 -->
        <el-aside width="250px" class="node-library">
          <el-card>
            <template #header>
              <span>节点库</span>
            </template>
            
            <div class="node-list">
              <div 
                v-for="node in nodeLibrary" 
                :key="node.type"
                class="node-item"
                draggable="true"
                @dragstart="onDragStart($event, node)"
              >
                <!-- <el-icon :size="24">{{ node.icon }}</el-icon> -->
                <span>{{ node.label }}</span>
              </div>
            </div>
          </el-card>
        </el-aside>

        <!-- 主设计区 -->
        <el-main class="designer-main">
          <div 
            class="canvas-container"
            @dragover.prevent
            @drop="onDrop($event)"
          >
            <!-- 工作流画布 -->
            <div class="workflow-canvas">
              <!-- 工作流配置面板 -->
              <el-card class="workflow-config" v-if="!showCanvas">
                <template #header>
                  <span>工作流配置</span>
                </template>
                
                <el-form label-width="80px">
                  <el-form-item label="工作流名称">
                    <el-input v-model="workflow.name" placeholder="请输入工作流名称" />
                  </el-form-item>
                  <el-form-item label="工作流描述">
                    <el-input 
                      v-model="workflow.description" 
                      type="textarea" 
                      :rows="3" 
                      placeholder="请输入工作流描述" 
                    />
                  </el-form-item>
                  <el-form-item label="状态">
                    <el-select v-model="workflow.status" placeholder="请选择状态">
                      <el-option label="草稿" value="draft" />
                      <el-option label="已发布" value="published" />
                    </el-select>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="enterDesigner">
                      <el-icon><Setting /></el-icon>
                      进入设计器
                    </el-button>
                  </el-form-item>
                </el-form>
              </el-card>
              
              <!-- 设计器画布 -->
                <div v-else class="canvas" @click="clearSelection">
                  <!-- 网格背景 -->
                  <div class="grid-background"></div>
                
                <!-- 工作流节点 -->
                <div 
                  v-for="node in workflow.nodes" 
                  :key="node.id"
                  class="workflow-node"
                  :class="{
                    'selected': selectedNode && selectedNode.id === node.id,
                    'dragging': isDragging && draggedNode && draggedNode.id === node.id,
                    'debug-pending': nodeDebugStatus[node.id] === 'pending',
                    'debug-running': nodeDebugStatus[node.id] === 'running',
                    'debug-success': nodeDebugStatus[node.id] === 'success',
                    'debug-failed': nodeDebugStatus[node.id] === 'failed'
                  }"
                  :style="{
                    left: node.position.x + 'px',
                    top: node.position.y + 'px'
                  }"
                  :data-node-id="node.id"
                  @mousedown="onNodeMouseDown($event, node)"
                  @click.stop="selectNode(node)"
                >
                  <div class="node-header">
                    <!-- <el-icon>{{ node.icon }}</el-icon> -->
                    <span>{{ node.label }}</span>
                    <div class="node-header-actions">
                      <!-- 错误图标 -->
                      <el-tooltip 
                        v-if="nodeDebugStatus[node.id] === 'failed' && node.errorInfo"
                        :content="node.errorInfo"
                        placement="top"
                      >
                        <el-icon class="error-icon"><InfoFilled /></el-icon>
                      </el-tooltip>
                      <!-- 删除按钮 -->
                      <el-button 
                        size="small" 
                        type="danger" 
                        circle 
                        @click.stop="removeNode(node.id)"
                      >
                        <el-icon><Delete /></el-icon>
                      </el-button>
                    </div>
                  </div>
                  <div class="node-content">
                    <div class="node-type">{{ node.type }}</div>
                  </div>
                  <!-- 连接点 - 根据节点类型条件显示 -->
                  <div class="node-ports">
                    <!-- 开始节点没有输入端口，结束节点没有输出端口 -->
                    <div 
                      v-if="node.type !== 'start'" 
                      class="port port-input" 
                      data-port-type="input"
                    ></div>
                    <div 
                      v-if="node.type !== 'end'" 
                      class="port port-output" 
                      data-port-type="output"
                      @mousedown="onPortMouseDown($event, node, 'output')"
                    ></div>
                  </div>
                </div>
                
                <!-- 工作流连线 -->
                <svg class="workflow-edges">
                  <!-- 箭头标记定义 -->
                  <defs>
                    <marker id="arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto">
                      <path d="M 0 0 L 10 5 L 0 10 z" fill="#1890ff" />
                    </marker>
                  </defs>
                  
                  <!-- 现有连线 -->
                  <g v-for="edge in workflow.edges" :key="edge.id" @mouseenter="showEdgePlus(edge)" @mouseleave="hideEdgePlus">
                    <path 
                      :d="getCurvePath(edge.source.x, edge.source.y, edge.target.x, edge.target.y)"
                      :stroke="selectedEdge && selectedEdge.id === edge.id ? '#67c23a' : '#1890ff'"
                      :stroke-width="selectedEdge && selectedEdge.id === edge.id ? 3 : 2"
                      fill="none"
                      marker-end="url(#arrow)"
                      style="cursor: pointer;"
                      @click.stop="selectEdge(edge)"
                      pointer-events="all"
                    />
                    <!-- 连线中点的加号按钮 -->
                    <g 
                      v-if="hoveredEdge && hoveredEdge.id === edge.id"
                      :transform="`translate(${getEdgeMidpoint(edge).x}, ${getEdgeMidpoint(edge).y})`"
                      @click.stop="openNodeMenu(edge)"
                      pointer-events="all"
                      @mouseenter.stop
                      @mouseleave.stop
                    >
                      <circle 
                        r="12" 
                        fill="#409eff" 
                        stroke="white" 
                        stroke-width="2"
                        style="cursor: pointer;"
                      />
                      <text 
                        text-anchor="middle" 
                        dominant-baseline="middle" 
                        fill="white" 
                        font-size="14" 
                        font-weight="bold"
                      >
                        +
                      </text>
                    </g>
                  </g>
                  
                  <!-- 临时连线 -->
                  <path 
                    v-if="tempEdge.show"
                    :d="getCurvePath(tempEdge.start.x, tempEdge.start.y, tempEdge.end.x, tempEdge.end.y)"
                    stroke="#1890ff"
                    stroke-width="2"
                    stroke-dasharray="5,5"
                    fill="none"
                    marker-end="url(#arrow)"
                  />
                </svg>
                
                <!-- 节点选择菜单 -->
                <div 
                    v-if="nodeMenu.show" 
                    class="node-menu"
                    :style="{
                      left: nodeMenu.position.x + 'px',
                      top: nodeMenu.position.y + 'px'
                    }"
                    @click.stop
                  >
                  <el-card shadow="hover" class="node-menu-card">
                    <div class="node-menu-list">
                      <div 
                        v-for="node in nodeLibrary" 
                        :key="node.type"
                        class="node-menu-item"
                        @click="addNodeBetweenEdges(node)"
                      >
                        <span>{{ node.label }}</span>
                      </div>
                    </div>
                  </el-card>
                </div>
              </div>
            </div>
          </div>
        </el-main>

        <!-- 右侧面板 - 属性编辑/调试面板 -->
        <el-aside width="500px" class="property-panel">
          <!-- 调试面板 -->
          <el-card shadow="never" v-if="showDebugPanel">
            <template #header>
              <div class="panel-header">
                <span>调试面板</span>
                <el-button type="danger" size="small" @click="showDebugPanel = false">
                  <el-icon><Close /></el-icon>
                  关闭
                </el-button>
              </div>
            </template>
            
            <div class="debug-chat-container">
              <!-- 调试状态图例 -->
              <div class="debug-legend">
                <div class="legend-item">
                  <div class="legend-color legend-pending"></div>
                  <span>等待中</span>
                </div>
                <div class="legend-item">
                  <div class="legend-color legend-running"></div>
                  <span>调试中</span>
                </div>
                <div class="legend-item">
                  <div class="legend-color legend-success"></div>
                  <span>完成</span>
                </div>
                <div class="legend-item">
                  <div class="legend-color legend-failed"></div>
                  <span>失败</span>
                </div>
              </div>
              
              <!-- 聊天消息列表 -->
              <div class="chat-messages">
                <div 
                  v-for="(message, index) in chatMessages" 
                  :key="index"
                  :class="['chat-message', `message-${message.type}`]"
                >
                  <!-- 用户消息 -->
                  <div v-if="message.type === 'user'" class="message-wrapper message-user">
                    <div class="message-content">
                      <div class="message-text">{{ message.content }}</div>
                    </div>
                    <div class="message-avatar user-avatar">
                      <img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Ccircle cx='50' cy='50' r='45' fill='%2395ec69'/%3E%3Ctext x='50' y='65' font-size='40' text-anchor='middle' fill='white'%3E我%3C/text%3E%3C/svg%3E" alt="用户" />
                    </div>
                  </div>
                  
                  <!-- AI助手消息 -->
                  <div v-else-if="message.type === 'assistant'" class="message-wrapper message-assistant">
                    <div class="message-avatar ai-avatar">
                      <img src="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Ccircle cx='50' cy='50' r='45' fill='%23409eff'/%3E%3Ctext x='50' y='65' font-size='40' text-anchor='middle' fill='white'%3EAI%3C/text%3E%3C/svg%3E" alt="AI" />
                    </div>
                    <div class="message-content">
                      <div class="message-text">{{ message.content }}</div>
                    </div>
                  </div>
                  
                  <!-- 系统消息 -->
                  <div v-else class="message-wrapper">
                    <div class="message-content system-content">
                      <div class="message-text">{{ message.content }}</div>
                    </div>
                  </div>
                </div>
              </div>
              
              <!-- 聊天输入框 -->
              <div class="chat-input-area">
                <el-input
                  v-model="chatInput"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入测试内容..."
                  @keydown.ctrl.enter="sendChatMessage"
                  :disabled="chatLoading"
                />
                <div class="chat-actions">
                  <el-button 
                    type="primary" 
                    @click="sendChatMessage"
                    :loading="chatLoading"
                    :disabled="!chatInput.trim()"
                  >
                    发送
                  </el-button>
                  <span class="hint">Ctrl + Enter 发送</span>
                </div>
              </div>
            </div>
          </el-card>
          
          <!-- 属性编辑面板 -->
          <el-card shadow="never" v-else>
            <template #header>
              <span>属性编辑</span>
            </template>
            
            <div v-if="selectedNode" class="property-content">
              <h3>{{ selectedNode.label }}</h3>
              <el-form label-width="80px">
                <el-form-item label="节点名称">
                  <el-input v-model="selectedNode.label" placeholder="请输入节点名称" />
                </el-form-item>
                <el-form-item label="节点类型">
                  <el-input v-model="selectedNode.type" disabled placeholder="节点类型" />
                </el-form-item>
                
                <!-- 开始节点特殊配置 -->
                <template v-if="selectedNode.type === 'start'">
                  <!-- 工作流级变量 -->
                  <el-divider content-position="left">工作流级变量</el-divider>
                  <div class="variable-section">
                    <el-button type="primary" size="small" @click="addWorkflowVariable">
                      + 添加
                    </el-button>
                    <el-table :data="workflowVariables" style="margin-top: 10px;">
                      <el-table-column prop="name" label="变量名称" min-width="100">
                        <template #default="scope">
                          <el-input v-model="scope.row.name" placeholder="请输入变量名称" />
                        </template>
                      </el-table-column>
                      <el-table-column prop="sourceType" label="数据来源" min-width="120">
                        <template #default="scope">
                          <el-select v-model="scope.row.sourceType" placeholder="请选择数据来源">
                            <el-option label="输入" value="input" />
                            <el-option label="引用" value="reference" />
                          </el-select>
                        </template>
                      </el-table-column>
                      <el-table-column prop="defaultValue" label="默认值" min-width="150">
                        <template #default="scope">
                          <template v-if="scope.row.sourceType === 'input'">
                            <el-input v-model="scope.row.defaultValue" placeholder="请输入默认值" />
                          </template>
                          <template v-else>
                            <el-select v-model="scope.row.defaultValue" placeholder="请选择引用变量">
                              <el-option 
                                v-for="variable in getAllAvailableVariables(selectedNode)" 
                                :key="variable.key" 
                                :label="variable.label" 
                                :value="variable.key" 
                              />
                            </el-select>
                          </template>
                        </template>
                      </el-table-column>
                      <el-table-column prop="type" label="类型" min-width="100">
                        <template #default="scope">
                          <el-select v-model="scope.row.type" placeholder="请选择类型">
                            <el-option label="字符串" value="string" />
                            <el-option label="数字" value="number" />
                            <el-option label="布尔值" value="boolean" />
                            <el-option label="数组" value="array" />
                            <el-option label="对象" value="object" />
                          </el-select>
                        </template>
                      </el-table-column>
                      <el-table-column label="操作" width="80">
                        <template #default="scope">
                          <el-button type="danger" size="small" @click="removeWorkflowVariable(scope.$index)">
                            删除
                          </el-button>
                        </template>
                      </el-table-column>
                    </el-table>
                    <div v-if="workflowVariables.length === 0" class="no-data">暂无数据</div>
                  </div>
                  
                  <!-- 启动工作流的输入变量 -->
                  <el-divider content-position="left">启动工作流的输入变量</el-divider>
                  <div class="variable-section">
                    <el-button type="primary" size="small" @click="addInputVariable">
                      + 添加
                    </el-button>
                    <el-table :data="inputVariables" style="margin-top: 10px;">
                      <el-table-column prop="name" label="变量名称" min-width="100">
                        <template #default="scope">
                          <el-input v-model="scope.row.name" placeholder="请输入变量名称" />
                        </template>
                      </el-table-column>
                      <el-table-column prop="defaultValue" label="默认值" min-width="100">
                        <template #default="scope">
                          <el-input v-model="scope.row.defaultValue" placeholder="请输入默认值" />
                        </template>
                      </el-table-column>
                      <el-table-column prop="type" label="类型" min-width="100">
                        <template #default="scope">
                          <el-select v-model="scope.row.type" placeholder="请选择类型">
                            <el-option label="字符串" value="string" />
                            <el-option label="数字" value="number" />
                            <el-option label="布尔值" value="boolean" />
                            <el-option label="数组" value="array" />
                            <el-option label="对象" value="object" />
                          </el-select>
                        </template>
                      </el-table-column>
                      <el-table-column prop="required" label="必填" width="80">
                        <template #default="scope">
                          <el-switch v-model="scope.row.required" />
                        </template>
                      </el-table-column>
                      <el-table-column label="操作" width="80">
                        <template #default="scope">
                          <el-button type="danger" size="small" @click="removeInputVariable(scope.$index)">
                            删除
                          </el-button>
                        </template>
                      </el-table-column>
                    </el-table>
                    <div v-if="inputVariables.length === 0" class="no-data">暂无数据</div>
                  </div>
                </template>
                
                <!-- 其他节点默认配置 -->
                <template v-else>
                  <!-- 输入变量 -->
                  <el-divider content-position="left">输入变量</el-divider>
                  <div class="variable-section">
                    <el-button type="primary" size="small" @click="addNodeInputVariable">
                      + 添加
                    </el-button>
                    <el-alert 
                      v-if="variableErrorMessage" 
                      :title="variableErrorMessage" 
                      type="error" 
                      :closable="false"
                      style="margin-top: 10px; margin-bottom: 10px;"
                    />
                    <el-table :data="nodeInputVariables" style="margin-top: 10px;">
                      <el-table-column prop="name" label="变量名称" min-width="120">
                        <template #default="scope">
                          <el-input 
                            v-model="scope.row.name" 
                            placeholder="请输入变量名称（仅限英文字母）" 
                            @blur="validateVariableName(scope.$index)"
                            @change="handleChange(scope.row.name)"
                          />
                        </template>
                      </el-table-column>
                      <el-table-column prop="sourceType" label="数据来源" min-width="120">
                        <template #default="scope">
                          <el-select v-model="scope.row.sourceType" placeholder="请选择数据来源">
                            <el-option label="输入" value="input" />
                            <el-option label="引用" value="reference" />
                          </el-select>
                        </template>
                      </el-table-column>
                      <el-table-column label="值" min-width="150">
                        <template #header>
                          <span>值</span>
                          <span class="required-mark">*</span>
                        </template>
                        <template #default="scope">
                          <template v-if="scope.row.sourceType === 'input'">
                            <el-input v-model="scope.row.source" placeholder="请输入值" />
                          </template>
                          <template v-else>
                            <el-tree-select 
                              v-model="scope.row.source" 
                              :data="buildVariableTree(selectedNode)" 
                              placeholder="请选择引用变量"
                              :props="{
                                value: 'key',
                                label: 'label',
                                children: 'children'
                              }"
                              style="width: 100%;"
                            />
                          </template>
                        </template>
                      </el-table-column>
                      <el-table-column prop="type" label="类型" min-width="100">
                        <template #default="scope">
                          <el-select v-model="scope.row.type" placeholder="请选择类型">
                            <el-option label="字符串" value="string" />
                            <el-option label="数字" value="number" />
                            <el-option label="布尔值" value="boolean" />
                            <el-option label="数组" value="array" />
                            <el-option label="对象" value="object" />
                          </el-select>
                        </template>
                      </el-table-column>
                      <el-table-column label="操作" width="80">
                        <template #default="scope">
                          <el-button type="danger" size="small" @click="removeNodeInputVariable(scope.$index)">
                            删除
                          </el-button>
                        </template>
                      </el-table-column>
                    </el-table>
                    <div v-if="nodeInputVariables.length === 0" class="no-data">暂无数据</div>
                  </div>
                  
                  <!-- 大模型节点特殊配置 -->
                  <template v-if="selectedNode.type === 'llm'">
                    <!-- 用户提示词 -->
                    <div class="llm-prompt-section">
                      <div class="llm-prompt-label">
                        <span class="required-mark">*</span>
                        用户提示词
                      </div>
                      <div class="prompt-config">
                        <div class="prompt-header">
                          <div class="prompt-actions">
                            <el-button size="small">模板</el-button>
                            <el-button type="primary" size="small">AI一键优化</el-button>
                            <el-button size="small">
                              <el-icon><ArrowUp /></el-icon>
                            </el-button>
                          </div>
                        </div>
                        <div class="input-wrapper">
                          <div 
                              ref="promptInputRef"
                              class="prompt-editor"
                              contenteditable
                              :placeholder="'user prompt，模型处理的具体指令或问题，输入/插入本节点的输入变量'"
                              @input="handlePromptInput"
                              @focus="handlePromptFocus"
                              @blur="handlePromptBlur"
                            ></div>
                          <!-- 变量选择面板 -->
                          <div 
                            v-if="showVariablePanel" 
                            class="variable-panel"
                            ref="variablePanelRef"
                          >
                            <div class="variable-list">
                              <div>输入变量</div>
                              <div 
                                v-for="variable in availableInputVariables" 
                                :key="variable.name"
                                class="variable-item"
                                @click="insertVariable(variable)"
                              >
                                {{ variable.name }}
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </template>
                  
                  <!-- 回复节点特殊配置 -->
                  <template v-if="selectedNode.type === 'reply'">
                    <!-- 回复内容 -->
                    <div class="reply-section">
                      <div class="reply-label">
                        <span class="required-mark">*</span>
                        回复内容
                      </div>
                      <div class="reply-config">
                        <div class="input-wrapper">
                          <div 
                              ref="replyInputRef"
                              class="reply-editor"
                              contenteditable
                              :placeholder="'请输入回复内容，可以使用变量，输入/插入本节点的输入变量'"
                              @input="handleReplyInput"
                              @focus="handleReplyFocus"
                              @blur="handleReplyBlur"
                            ></div>
                          <!-- 变量选择面板 -->
                          <div 
                            v-if="showReplyVariablePanel" 
                            class="variable-panel"
                            ref="replyVariablePanelRef"
                          >
                            <div class="variable-list">
                              <div>输入变量</div>
                              <div 
                                v-for="variable in availableInputVariables" 
                                :key="variable.name"
                                class="variable-item"
                                @click="insertReplyVariable(variable)"
                              >
                                {{ variable.name }}
                              </div>
                            </div>
                          </div>
                        </div>
                      </div>
                    </div>
                  </template>
                  
                  <!-- 输出变量 -->
                  <el-divider content-position="left">输出变量</el-divider>
                  <div class="output-variables-section">
                    <el-collapse>
                      <el-collapse-item title="输出变量">
                        <div class="output-variable-item" v-for="variable in getNodeOutputVariables(selectedNode)" :key="variable.name">
                          <div class="variable-header">
                            <el-icon v-if="variable.children && variable.children.length > 0"><CaretRight /></el-icon>
                            <span class="variable-name">{{ variable.name }}</span>
                            <span class="variable-type">{{ variable.type }}</span>
                          </div>
                          <div class="variable-description">{{ variable.description }}</div>
                          <!-- 子变量 -->
                          <div class="variable-children" v-if="variable.children && variable.children.length > 0">
                            <div class="child-variable" v-for="child in variable.children" :key="child.name">
                              <span class="child-variable-name">{{ child.name }}</span>
                              <span class="child-variable-type">{{ child.type }}</span>
                              <div class="child-variable-description">{{ child.description }}</div>
                            </div>
                          </div>
                        </div>
                      </el-collapse-item>
                    </el-collapse>
                  </div>
                </template>
              </el-form>
            </div>
            <div v-else class="no-selection">
              <p>请选择一个节点进行编辑</p>
            </div>
          </el-card>
        </el-aside>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive, onMounted, onUnmounted, watch,nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Check, Close, Setting, Delete, CaretRight, ArrowUp, VideoPlay, Loading, ArrowDown, ArrowRight, InfoFilled } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { createWorkflow, updateWorkflow, getWorkflow } from '@/api/workflow'
import { chatAi } from '@/api/ai'

export default {
  name: 'WorkflowDesigner',
  components: {
    Check, Close, Setting, Delete, CaretRight, ArrowUp, VideoPlay, Loading, ArrowDown, ArrowRight, InfoFilled
  },
  props: {
    id: {
      type: String,
      default: ''
    }
  },
  setup(props) {
    // 初始化router
    const router = useRouter()
    
    // 响应式数据
    const isEdit = ref(!!props.id)
    const saving = ref(false)
    const showCanvas = ref(false)
    const selectedNode = ref(null)
    const showDebugPanel = ref(false)
    const chatMessages = ref([])
    const chatInput = ref('')
    const chatLoading = ref(false)
    const nodeDebugStatus = ref({}) // 节点调试状态
    const showExecutionDetails = ref(false) // 是否显示执行详情
    const executionResults = ref([]) // 执行结果详情
    
    // 连线相关变量
    const tempEdge = reactive({
      show: false,
      start: { x: 0, y: 0 },
      end: { x: 0, y: 0 },
      sourceNodeId: null,
      targetNodeId: null
    })
    
    const isConnecting = ref(false)
    const connectionStartNode = ref(null)
    const selectedEdge = ref(null) // 选中的连线
    const hoveredEdge = ref(null) // 鼠标悬停的连线
    
    // 节点菜单状态
    const nodeMenu = reactive({
      show: false,
      position: { x: 0, y: 0 },
      targetEdge: null
    })
    
    // 工作流级变量
    const workflowVariables = ref([])
    
    // 启动工作流的输入变量
    const inputVariables = ref([])
    
    // 节点输入变量
    const nodeInputVariables = ref([])
    
    // 变量验证相关
    const variableErrorMessage = ref('')
    const variableErrorMessageTitle = ref('')
    
    // 变量选择面板相关变量
    const showVariablePanel = ref(false)
    const availableInputVariables = ref([])
    const variablePanelRef = ref(null)
    const promptInputRef = ref(null)
    const editPromptRef = ref(null)
    const inputPosition = ref({ start: 0, end: 0 })
    
    // 回复节点变量选择面板相关变量
    const showReplyVariablePanel = ref(false)
    const replyVariablePanelRef = ref(null)
    const replyInputRef = ref(null)
    const replyInputPosition = ref({ start: 0, end: 0 })
    
    // 工作流数据
    const workflow = reactive({
      name: '',
      description: '',
      status: 'draft',
      nodes: [],
      edges: []
    })
    
    // 初始化工作流节点
    const initWorkflowNodes = () => {
      // 检查是否已有开始节点
      const startNode = workflow.nodes.find(node => node.type === 'start')
      // 检查是否已有结束节点
      const endNode = workflow.nodes.find(node => node.type === 'end')
      
      // 如果没有开始节点，添加一个
      if (!startNode) {
        workflow.nodes.push({
          id: 'node_start_' + Date.now(),
          type: 'start',
          label: '开始节点',
          icon: 'CircleCheckFilled',
          position: { x: 100, y: 200 },
          config: '{}'
        })
      }
      
      // 如果没有结束节点，添加一个
      if (!endNode) {
        workflow.nodes.push({
          id: 'node_end_' + Date.now(),
          type: 'end',
          label: '结束节点',
          icon: 'CircleCloseFilled',
          position: { x: 600, y: 200 },
          config: '{}'
        })
      }
      
      // 移除多余的开始节点（如果有）
      const startNodes = workflow.nodes.filter(node => node.type === 'start')
      if (startNodes.length > 1) {
        // 保留第一个开始节点，移除其他的
        for (let i = 1; i < startNodes.length; i++) {
          const index = workflow.nodes.findIndex(node => node.id === startNodes[i].id)
          if (index > -1) {
            workflow.nodes.splice(index, 1)
          }
        }
      }
      
      // 移除多余的结束节点（如果有）
      const endNodes = workflow.nodes.filter(node => node.type === 'end')
      if (endNodes.length > 1) {
        // 保留第一个结束节点，移除其他的
        for (let i = 1; i < endNodes.length; i++) {
          const index = workflow.nodes.findIndex(node => node.id === endNodes[i].id)
          if (index > -1) {
            workflow.nodes.splice(index, 1)
          }
        }
      }
    }
    
    // 节点库
    const nodeLibrary = [
      // 信息处理
      { type: 'llm', label: '大模型', icon: 'ChatRound' },
      { type: 'llm_intent', label: '大模型意图识别', icon: 'DataAnalysis' },
      { type: 'llm_knowledge', label: '大模型知识问答', icon: 'QuestionFilled' },
      { type: 'llm_tag', label: '大模型标签提取', icon: 'ColumHeight' },
      { type: 'knowledge_retrieval', label: '知识检索', icon: 'Search' },
      { type: 'plugin', label: '插件', icon: 'Setting' },
      { type: 'tool', label: '工具', icon: 'Tools' },
      { type: 'code', label: '代码', icon: 'Code' },
      { type: 'workflow', label: '工作流', icon: 'Operation' },
      { type: 'agent', label: 'Agent', icon: 'Avatar' },
      // 变量处理
      { type: 'variable_aggregate', label: '变量聚合', icon: 'Collection' },
      { type: 'variable_assign', label: '变量赋值', icon: 'EditPen' },
      { type: 'variable_convert', label: '变量转换', icon: 'Refresh' },
      // 基础
      { type: 'condition', label: '条件判断', icon: 'Switch' },
      { type: 'reply', label: '回复', icon: 'Message' },
      { type: 'message_queue', label: '消息队列', icon: 'List' },
      { type: 'database', label: '数据库', icon: 'Database' },
      { type: 'loop', label: '循环', icon: 'RefreshRight' },
      { type: 'batch_process', label: '批处理', icon: 'Operation' }
    ]
    
    // 加载工作流
    const loadWorkflow = async () => {
      if (isEdit.value) {
        try {
          const response = await getWorkflow(props.id)
          if (response.data) {
            const data = response.data
            workflow.name = data.name
            workflow.description = data.description
            workflow.status = data.status
            workflow.nodes = JSON.parse(data.nodes || '[]')
            workflow.edges = JSON.parse(data.edges || '[]')
            showCanvas.value = true
          }
        } catch (error) {
          console.error('加载工作流失败:', error)
          ElMessage.error('加载工作流失败')
        }
      }
    }
    
    // 保存工作流
    const saveWorkflow = async () => {
      if (!workflow.name.trim()) {
        ElMessage.warning('请输入工作流名称')
        return
      }
      
      // 验证所有节点的输入变量是否都已填写
      for (const node of workflow.nodes) {
        if (node.inputVariables && node.inputVariables.length > 0) {
          for (const variable of node.inputVariables) {
            if (!variable.source || variable.source.trim() === '') {
              ElMessage.warning(`节点"${node.label}"的输入变量"${variable.name}"的值不能为空`)
              return
            }
          }
        }
      }
      
      saving.value = true
      try {
        const data = {
          name: workflow.name,
          description: workflow.description,
          status: workflow.status,
          nodes: JSON.stringify(workflow.nodes),
          edges: JSON.stringify(workflow.edges),
          creatorId: 'user1' // 暂时使用固定用户ID
        }
        
        let response
        if (isEdit.value) {
          response = await updateWorkflow(props.id, data)
        } else {
          response = await createWorkflow(data)
        }
        
        if (response.data) {
          ElMessage.success(isEdit.value ? '更新工作流成功' : '创建工作流成功')
          // 返回工作流列表页面
          router.push('/workflow')
        }
      } catch (error) {
        console.error('保存工作流失败:', error)
        ElMessage.error('保存工作流失败')
      } finally {
        saving.value = false
      }
    }
    
    // 取消操作
    const cancel = () => {
      router.push('/workflow')
    }
    
    // 验证所有节点是否都正确连接（形成链式）
    const validateAllNodesConnected = () => {
      if (workflow.nodes.length === 0) {
        return { valid: false, message: '没有节点' }
      }
      
      // 检查开始节点和结束节点是否直接相连
      const startNode = workflow.nodes.find(n => n.type === 'start')
      const endNode = workflow.nodes.find(n => n.type === 'end')
      
      if (startNode && endNode) {
        const directConnection = workflow.edges.find(edge => 
          edge.source.nodeId === startNode.id && edge.target.nodeId === endNode.id
        )
        if (directConnection) {
          return {
            valid: false,
            errors: ['开始节点和结束节点不能直接相连']
          }
        }
      }
      
      // 统计每个节点的输入和输出连线数
      const nodeConnections = {}
      workflow.nodes.forEach(node => {
        nodeConnections[node.id] = {
          inputCount: 0,
          outputCount: 0,
          label: node.label,
          type: node.type
        }
      })
      
      // 统计连线
      workflow.edges.forEach(edge => {
        if (nodeConnections[edge.source.nodeId]) {
          nodeConnections[edge.source.nodeId].outputCount++
        }
        if (nodeConnections[edge.target.nodeId]) {
          nodeConnections[edge.target.nodeId].inputCount++
        }
      })
      
      // 检查每个节点的连接状态
      const errors = []
      
      workflow.nodes.forEach(node => {
        const connections = nodeConnections[node.id]
        
        // 开始节点：必须有输出连线，不能有输入连线
        if (node.type === 'start') {
          if (connections.outputCount === 0) {
            errors.push(`${node.label}（开始节点）没有输出连线`)
          }
          if (connections.inputCount > 0) {
            errors.push(`${node.label}（开始节点）不应该有输入连线`)
          }
        }
        // 结束节点：必须有输入连线，不能有输出连线
        else if (node.type === 'end') {
          if (connections.inputCount === 0) {
            errors.push(`${node.label}（结束节点）没有输入连线`)
          }
          if (connections.outputCount > 0) {
            errors.push(`${node.label}（结束节点）不应该有输出连线`)
          }
        }
        // 中间节点：必须有输入和输出连线
        else {
          if (connections.inputCount === 0) {
            errors.push(`${node.label}没有输入连线`)
          }
          if (connections.outputCount === 0) {
            errors.push(`${node.label}没有输出连线`)
          }
        }
      })
      
      // 检查是否形成链式（所有节点是否连通）
      if (errors.length === 0) {
        // 从开始节点开始，检查是否能遍历到所有节点
        if (!startNode) {
          errors.push('缺少开始节点')
        } else {
          const visited = new Set()
          const queue = [startNode.id]
          
          while (queue.length > 0) {
            const currentId = queue.shift()
            if (visited.has(currentId)) continue
            visited.add(currentId)
            
            // 找到当前节点的所有输出连线
            workflow.edges
              .filter(edge => edge.source.nodeId === currentId)
              .forEach(edge => {
                if (!visited.has(edge.target.nodeId)) {
                  queue.push(edge.target.nodeId)
                }
              })
          }
          
          // 检查是否所有节点都被访问到
          const unvisitedNodes = workflow.nodes.filter(node => !visited.has(node.id))
          if (unvisitedNodes.length > 0) {
            errors.push(`以下节点未连接到主链：${unvisitedNodes.map(n => n.label).join('、')}`)
          }
        }
      }
      
      return {
        valid: errors.length === 0,
        errors
      }
    }
    
    // 进入设计器
    const enterDesigner = () => {
      // 验证工作流名称
      if (!workflow.name.trim()) {
        ElMessage.warning('请输入工作流名称')
        return
      }
      
      // 进入设计器
      showCanvas.value = true
    }
    
    // 调试工作流
    const debugWorkflow = () => {
      if (!workflow.name.trim()) {
        ElMessage.warning('请输入工作流名称')
        return
      }
      
      // 验证画布上必须有节点
      if (workflow.nodes.length < 2) {
        ElMessage.warning('画布上至少需要2个节点（开始节点和结束节点）')
        return
      }
      
      // 验证所有节点是否都正确连接（形成链式）
      const connectionValidation = validateAllNodesConnected()
      if (!connectionValidation.valid) {
        ElMessage.error(connectionValidation.errors[0])
        return
      }
      
      // 显示调试面板
      showDebugPanel.value = true
      
      // 清空聊天记录
      chatMessages.value = []
    }
    
    // 发送聊天消息
    const sendChatMessage = () => {
      if (!chatInput.value.trim()) {
        return
      }
      
      const userMessage = chatInput.value.trim()
      
      // 添加用户消息
      chatMessages.value.push({
        type: 'user',
        content: userMessage
      })
      
      chatInput.value = ''
      chatLoading.value = true
      
      // 重置所有节点状态和执行结果
      nodeDebugStatus.value = {}
      executionResults.value = []
      showExecutionDetails.value = false
      
      // 获取变量的实际值（支持引用类型）
      const getVariableValue = (variable, allNodes) => {
        if (!variable) return ''
        
        // 如果是输入类型，直接返回值
        if (variable.sourceType === 'input') {
          return variable.source || variable.defaultValue || ''
        }
        
        // 如果是引用类型，需要找到被引用的变量
        if (variable.sourceType === 'reference' && variable.source) {
          console.log('引用变量:', variable.source);
          
          // 处理系统变量
          if (variable.source.startsWith('SYS.')) {
            if (variable.source === 'SYS.UserQuery') {
              // 返回用户输入的数据（调试时用户输入的消息）
              return userMessage || ''
            } else if (variable.source === 'SYS.ChatHistory') {
              // 返回整个聊天记录数据（调试时的聊天记录）
              return JSON.stringify(chatMessages.value, null, 2) || ''
            }
          }
          
          // 解析引用路径，格式为 nodeId.variableName 或 variableName（开始节点的变量）
          const parts = variable.source.split('.')
          
          if (parts.length === 1) {
            // 没有点号，说明是引用开始节点的变量
            const varName = parts[0]
            
            // 在工作流级变量中查找
            const workflowVar = workflowVariables.value.find(v => v.name === varName)
            if (workflowVar) {
              return workflowVar.source || workflowVar.defaultValue || ''
            }
            
            // 在启动工作流的输入变量中查找
            const inputVar = inputVariables.value.find(v => v.name === varName)
            if (inputVar) {
              return inputVar.source || inputVar.defaultValue || ''
            }
          } else if (parts.length >= 2) {
            // 有点号，说明是引用其他节点的输出变量
            const nodeId = parts[0]
            const varName = parts.slice(1)
            
            // 找到被引用的节点
            const referencedNode = allNodes.find(n => n.id === nodeId)
            
            if (referencedNode && referencedNode.outputVariables) {
              // 在被引用节点的输入变量中查找
              const result = varName.reduce((acc, cur) => {
                if (acc) {
                  return acc[cur]
                }
                return null
              }, referencedNode.outputVariables)
              console.log('被引用节点:', referencedNode,varName,result);
              return result || ''
            }
          }
        }
        
        return variable.defaultValue || ''
      }
      
      // 模拟工作流执行
      setTimeout(() => {
        // 按照链式顺序执行节点
        const executeNodesInOrder = async () => {
          // 从开始节点开始
          const startNode = workflow.nodes.find(n => n.type === 'start')
          if (!startNode) {
            chatLoading.value = false
            return
          }
          
          // 构建执行顺序（按照连线顺序）
          const executionOrder = []
          const visited = new Set()
          const queue = [startNode.id]
          
          while (queue.length > 0) {
            const currentId = queue.shift()
            if (visited.has(currentId)) continue
            visited.add(currentId)
            
            const node = workflow.nodes.find(n => n.id === currentId)
            if (node) {
              executionOrder.push(node)
              
              // 找到当前节点的所有输出连线
              workflow.edges
                .filter(edge => edge.source.nodeId === currentId)
                .forEach(edge => {
                  if (!visited.has(edge.target.nodeId)) {
                    queue.push(edge.target.nodeId)
                  }
                })
            }
          }
          
          // 依次执行节点
          for (let i = 0; i < executionOrder.length; i++) {
            const node = executionOrder[i]
            let errorMessage = '节点执行失败' // 默认错误信息
            
            // 设置节点状态为pending
            nodeDebugStatus.value[node.id] = 'pending'
            
            await new Promise(resolve => setTimeout(resolve, 300))
            
            // 设置节点状态为running
            nodeDebugStatus.value[node.id] = 'running'
            
            await new Promise(resolve => setTimeout(resolve, 1000))
            
            // 模拟执行结果
            const isSuccess = true
            
            if (isSuccess) {
              // 如果是大模型节点，调用AI接口并赋值给输出变量
              if (node.type === 'llm') {
                // 替换提示词中的变量
                let prompt = node.prompt || ''
                
                // 处理变量标签（从 HTML 字符串中提取变量名称并替换）
                if (prompt) {
                  // 使用 DOMParser 解析 HTML 字符串
                  const parser = new DOMParser()
                  const doc = parser.parseFromString(prompt, 'text/html')
                  const variableTags = doc.querySelectorAll('.variable-tag-name')
                  
                  variableTags.forEach(tag => {
                    const variableName = tag.textContent
                    // 使用正在执行的节点的输入变量
                    const currentNodeVariables = node.inputVariables || []
                    const variable = currentNodeVariables.find(v => v.name === variableName)
                    if (variable) {
                      // 找到包含变量名称的整个变量标签
                      const variableTag = tag.closest('.variable-tag')
                      if (variableTag) {
                        // 使用递归函数获取变量的实际值（支持引用类型）
                        const variableValue = getVariableValue(variable, workflow.nodes)
                        // 替换整个变量标签为变量值
                        prompt = prompt.replace(variableTag.outerHTML, variableValue)
                      }
                    }
                  })
                }
                
                // 替换变量占位符（兼容旧格式）
                const variablePattern = /\{(\w+)\}/g
                const currentNodeVariables = node.inputVariables || []
                prompt = prompt.replace(variablePattern, (match, variableName) => {
                  // 查找变量值
                  const variable = currentNodeVariables.find(v => v.name === variableName)
                  if (variable) {
                    // 使用递归函数获取变量的实际值（支持引用类型）
                    return getVariableValue(variable, workflow.nodes)
                  }
                  return match
                })
                
                // 调用AI接口
                try {
                  const response = await chatAi({ message: prompt })
                  if (response.data && response.data.data) {
                    const aiResponse = response.data.data.content
                    // 将AI回复赋值给节点的输出变量
                    node.outputVariables = {
                      Output: {
                        Content: aiResponse,
                        Tokens: 100 // 模拟token数
                      },
                      Error: null
                    }
                  }
                } catch (error) {
                  console.error('调用AI接口失败:', error)
                  // 根据错误类型显示具体的错误信息
                  let errorMessage = '调用AI接口失败'
                  if (error.response) {
                    if (error.response.status === 401) {
                      errorMessage = '认证失败，请检查API密钥'
                    } else if (error.response.status === 429) {
                      errorMessage = '请求过于频繁，请稍后重试'
                    } else if (error.response.status === 500) {
                      errorMessage = '服务器内部错误'
                    } else if (error.response.status >= 400 && error.response.status < 500) {
                      errorMessage = '请求参数错误'
                    } else {
                      errorMessage = `网络错误: ${error.response.status}`
                    }
                  } else if (error.code === 'ECONNABORTED') {
                    errorMessage = '请求被取消'
                  } else if (error.code === 'ETIMEDOUT') {
                    errorMessage = '请求超时，请检查网络连接'
                  } else if (error.message) {
                    errorMessage = error.message
                  }
                  
                  // 将错误信息赋值给节点的输出变量
                  node.outputVariables = {
                    Output: null,
                    Error: {
                      FailCode: error.code || 'UNKNOWN_ERROR',
                      FailMessage: errorMessage
                    }
                  }
                  // 保存错误信息到节点
                  node.errorInfo = errorMessage
                  // 设置节点状态为失败
                  nodeDebugStatus.value[node.id] = 'failed'
                  chatLoading.value = false
                  return
                }
              }
              
              // 如果是回复节点，添加AI回复
              if (node.type === 'reply') {
                // 替换回复内容中的变量
                let replyContent = node.replyContent || ''
                
                // 处理变量标签（从 HTML 字符串中提取变量名称并替换）
                if (replyContent) {
                  // 使用 DOMParser 解析 HTML 字符串
                  const parser = new DOMParser()
                  const doc = parser.parseFromString(replyContent, 'text/html')
                  const variableTags = doc.querySelectorAll('.variable-tag-name')
                  
                  variableTags.forEach(tag => {
                    const variableName = tag.textContent
                    // 使用正在执行的节点的输入变量
                    const currentNodeVariables = node.inputVariables || []
                    const variable = currentNodeVariables.find(v => v.name === variableName)
                    if (variable) {
                      // 找到包含变量名称的整个变量标签
                      const variableTag = tag.closest('.variable-tag')
                      if (variableTag) {
                        // 使用递归函数获取变量的实际值（支持引用类型）
                        const variableValue = getVariableValue(variable, workflow.nodes)
                        // 替换整个变量标签为变量值
                        replyContent = replyContent.replace(variableTag.outerHTML, variableValue)
                      }
                    }
                  })
                }
                
                // 替换变量占位符（兼容旧格式）
                const variablePattern = /\{(\w+)\}/g
                const currentNodeVariables = node.inputVariables || []
                replyContent = replyContent.replace(variablePattern, (match, variableName) => {
                  // 查找变量值
                  const variable = currentNodeVariables.find(v => v.name === variableName)
                  if (variable) {
                    // 使用递归函数获取变量的实际值（支持引用类型）
                    return getVariableValue(variable, workflow.nodes)
                  }
                  return match
                })
                
                chatMessages.value.push({
                  type: 'assistant',
                  content: replyContent
                })
              }
              nodeDebugStatus.value[node.id] = 'success'
            } else {
              nodeDebugStatus.value[node.id] = 'failed'
              // 保存错误信息到节点
              node.errorInfo = errorMessage || '节点执行失败'
              chatLoading.value = false
              return
            }
          }
          
          // 检查是否有reply节点执行成功
          const hasReplyNode = executionOrder.some(node => node.type === 'reply')
          if (!hasReplyNode) {
            // 如果没有reply节点，添加提示消息
            chatMessages.value.push({
              type: 'system',
              content: '工作流执行完成，但没有回复节点，无AI回复'
            })
          }
          
          // 所有节点执行完成
          chatLoading.value = false
        }
        
        executeNodesInOrder()
      }, 1000)
    }
    
    // 更新可用的输入变量
    const updateAvailableVariables = () => {
      if (selectedNode.value) {
        availableInputVariables.value = nodeInputVariables.value
      }
    }
    
    // 处理提示词输入事件
    const handlePromptInput = () => {
      // 使用ref获取contenteditable元素
      const inputElement = promptInputRef.value
      
      if (!inputElement) return
      
      // 更新selectedNode.value.prompt（使用innerHTML保留变量标签）
      // if (selectedNode.value) {
      //   selectedNode.value.prompt = inputElement.innerHTML || ''
      // }
      
      // 检查是否输入了"/"
      try {
        const selection = window.getSelection()
        if (selection.rangeCount > 0) {
          const range = selection.getRangeAt(0)
          const preRange = range.cloneRange()
          console.log('range===',range,range.startOffset,inputElement);
          
          preRange.setStart(inputElement, 0)
          preRange.setEnd(range.startContainer, range.startOffset)
          const textBeforeCursor = preRange.toString()
          const cursorPosition = textBeforeCursor.length
          
          if (cursorPosition > 0 && textBeforeCursor.charAt(cursorPosition - 1) === '/') {
            updateAvailableVariables()
            // 确保availableInputVariables.value是数组
            if (!Array.isArray(availableInputVariables.value)) {
              availableInputVariables.value = []
            }
            showVariablePanel.value = true
            inputPosition.value = { start: cursorPosition - 1, end: cursorPosition }
            
            // 延迟获取变量面板引用并调整位置
            nextTick(() => {          
              if (variablePanelRef.value) {
                // 获取变量面板的尺寸
                try {
                  // 直接使用range获取光标位置
                  const cursorRect = range.getBoundingClientRect()
                  console.log('cursorRect===',cursorRect.bottom);
                  
                  // 计算面板位置：显示在光标下方，左对齐
                  let top = cursorRect.bottom + 5
                  let left = cursorRect.left
                  
                  // 设置变量面板位置
                  variablePanelRef.value.style.position = 'fixed'
                  variablePanelRef.value.style.top = `${top}px`
                  variablePanelRef.value.style.left = `${left}px`
                  variablePanelRef.value.style.zIndex = '10000'  // 提高z-index确保显示在所有元素之上
                } catch (e) {
                  console.error('获取光标坐标失败：', e)
                  // 失败时使用默认位置
                  const inputRect = inputElement.getBoundingClientRect()
                  variablePanelRef.value.style.position = 'fixed'
                  variablePanelRef.value.style.top = `${inputRect.bottom + window.scrollY + 5}px`
                  variablePanelRef.value.style.left = `${inputRect.left + window.scrollX}px`
                  variablePanelRef.value.style.zIndex = '10000'
                }
              }
            })
          } else {
            // 如果没有输入"/"，隐藏变量面板
            showVariablePanel.value = false
          }
        }
      } catch (e) {
        console.error('处理提示词输入事件失败：', e)
        showVariablePanel.value = false
      }
    }
    
    // 处理提示词聚焦事件
    const handlePromptFocus = () => {
      // 可以在这里添加聚焦时的逻辑
    }
    
    // 处理提示词失焦事件
    const handlePromptBlur = () => {
      // 更新selectedNode.value.prompt（使用innerHTML保留变量标签）
      console.log('promptInputRef.value===',promptInputRef.value,promptInputRef.value.innerHTML);
      
      if (promptInputRef.value) {
        selectedNode.value.prompt = promptInputRef.value.innerHTML || ''
      }
      // 延迟关闭面板，以便点击变量项时能够触发点击事件
      setTimeout(() => {
        showVariablePanel.value = false
      }, 200)
    }
    
    // 插入变量
    const insertVariable = (variable) => {
      console.log('variable===',variable);
      
      const inputElement = promptInputRef.value
      const childnode = inputElement.childNodes
      const divNode = document.createElement('div')
      divNode.contentEditable = 'false'
      divNode.classList.add('variable-tag')
      const spanNode = document.createElement('span')
      spanNode.classList.add('variable-tag-name')
      spanNode.textContent = variable.name
      spanNode.dataset.variableId = variable.id
      const varNode = document.createElement('span')
      varNode.textContent = 'var'
      varNode.classList.add('variable-tag-var')
      divNode.appendChild(varNode)
      divNode.appendChild(spanNode)
      for(let i = 0;i<childnode.length;i++){
        console.log('childnode[i]===',childnode[i].nodeType,typeof childnode[i].data,childnode[i]);
        if(childnode[i].nodeType === 3 && i === childnode.length - 1){
          childnode[i].textContent = childnode[i].textContent.slice(0,childnode[i].textContent.length - 1)
        }
      }
      // 更新节点数据
      inputElement.appendChild(divNode)
      nextTick(() => {
        selectedNode.value.prompt = promptInputRef.value.innerHTML || ''
      })
    }
    
    // 处理回复内容输入事件
    const handleReplyInput = () => {
      const inputElement = replyInputRef.value
      
      if (!inputElement) return
      
      // 更新selectedNode.value.replyContent（使用innerHTML保留变量标签）
      if (selectedNode.value) {
        selectedNode.value.replyContent = inputElement.innerHTML || ''
      }
      
      // 检查是否输入了"/"
      try {
        const selection = window.getSelection()
        if (selection.rangeCount > 0) {
          const range = selection.getRangeAt(0)
          const preRange = range.cloneRange()
          
          preRange.setStart(inputElement, 0)
          preRange.setEnd(range.startContainer, range.startOffset)
          const textBeforeCursor = preRange.toString()
          const cursorPosition = textBeforeCursor.length
          
          if (cursorPosition > 0 && textBeforeCursor.charAt(cursorPosition - 1) === '/') {
            updateAvailableVariables()
            // 确保availableInputVariables.value是数组
            if (!Array.isArray(availableInputVariables.value)) {
              availableInputVariables.value = []
            }
            showReplyVariablePanel.value = true
            replyInputPosition.value = { start: cursorPosition - 1, end: cursorPosition }
            
            // 延迟获取变量面板引用并调整位置
            nextTick(() => {          
              if (replyVariablePanelRef.value) {
                try {
                  // 直接使用range获取光标位置
                  const cursorRect = range.getBoundingClientRect()
                  
                  // 计算面板位置：显示在光标下方，左对齐
                  let top = cursorRect.bottom + 5
                  let left = cursorRect.left
                  
                  // 设置变量面板位置
                  replyVariablePanelRef.value.style.position = 'fixed'
                  replyVariablePanelRef.value.style.top = `${top}px`
                  replyVariablePanelRef.value.style.left = `${left}px`
                  replyVariablePanelRef.value.style.zIndex = '10000'
                } catch (e) {
                  console.error('获取光标坐标失败：', e)
                  // 失败时使用默认位置
                  const inputRect = inputElement.getBoundingClientRect()
                  replyVariablePanelRef.value.style.position = 'fixed'
                  replyVariablePanelRef.value.style.top = `${inputRect.bottom + window.scrollY + 5}px`
                  replyVariablePanelRef.value.style.left = `${inputRect.left + window.scrollX}px`
                  replyVariablePanelRef.value.style.zIndex = '10000'
                }
              }
            })
          } else {
            // 如果没有输入"/"，隐藏变量面板
            showReplyVariablePanel.value = false
          }
        }
      } catch (e) {
        console.error('处理回复内容输入事件失败：', e)
        showReplyVariablePanel.value = false
      }
    }
    
    // 处理回复内容聚焦事件
    const handleReplyFocus = () => {
      // 可以在这里添加聚焦时的逻辑
    }
    
    // 处理回复内容失焦事件
    const handleReplyBlur = () => {
      // 更新selectedNode.value.replyContent（使用innerHTML保留变量标签）
      if (replyInputRef.value && selectedNode.value) {
        selectedNode.value.replyContent = replyInputRef.value.innerHTML || ''
      }
      // 延迟关闭面板，以便点击变量项时能够触发点击事件
      setTimeout(() => {
        showReplyVariablePanel.value = false
      }, 200)
    }
    
    // 插入回复变量
    const insertReplyVariable = (variable) => {
      console.log('reply variable===',variable);
      
      const inputElement = replyInputRef.value
      const childnode = inputElement.childNodes
      const divNode = document.createElement('div')
      divNode.contentEditable = 'false'
      divNode.classList.add('variable-tag')
      const spanNode = document.createElement('span')
      spanNode.classList.add('variable-tag-name')
      spanNode.textContent = variable.name
      spanNode.dataset.variableId = variable.id
      const varNode = document.createElement('span')
      varNode.textContent = 'var'
      varNode.classList.add('variable-tag-var')
      divNode.appendChild(varNode)
      divNode.appendChild(spanNode)
      for(let i = 0;i<childnode.length;i++){
        if(childnode[i].nodeType === 3 && i === childnode.length - 1){
          childnode[i].textContent = childnode[i].textContent.slice(0,childnode[i].textContent.length - 1)
        }
      }
      // 更新节点数据
      inputElement.appendChild(divNode)
      nextTick(() => {
        selectedNode.value.replyContent = replyInputRef.value.innerHTML || ''
      })
    }
    
    // 拖拽开始事件
    const onDragStart = (event, node) => {
      event.dataTransfer.setData('application/json', JSON.stringify(node))
    }
    
    // 拖拽结束事件
    const onDrop = (event) => {
      event.preventDefault()
      try {
        const nodeData = JSON.parse(event.dataTransfer.getData('application/json'))
        const rect = event.target.getBoundingClientRect()
        const x = event.clientX - rect.left
        const y = event.clientY - rect.top
        
        // 检查是否为开始或结束节点，如果是则不允许添加（已经初始化时添加）
        if (nodeData.type === 'start' || nodeData.type === 'end') {
          ElMessage.warning('开始节点和结束节点只能有一个，已在初始化时添加')
          return
        }
        
        // 创建新节点
        const newNode = {
          id: 'node_' + Date.now(),
          type: nodeData.type,
          label: nodeData.label,
          icon: nodeData.icon,
          position: { x, y },
          config: '{}',
          // 为大模型节点添加prompt属性
          prompt: nodeData.type === 'llm' ? '' : undefined,
          // 为回复节点添加replyContent属性
          replyContent: nodeData.type === 'reply' ? '' : undefined
        }
        
        workflow.nodes.push(newNode)
      } catch (error) {
        console.error('解析节点数据失败:', error)
      }
    }
    
    // 选择节点
    const selectNode = (node) => {
      selectedNode.value = node
      selectedEdge.value = null // 选择节点时取消选中连线
      
      // 延迟更新编辑器内容，确保 DOM 已更新
      nextTick(() => {
        if (node.type === 'llm' && promptInputRef.value) {
          // 使用innerHTML恢复变量标签
          promptInputRef.value.innerHTML = node.prompt || ''
        } else if (node.type === 'reply' && replyInputRef.value) {
          // 使用innerHTML恢复变量标签
          replyInputRef.value.innerHTML = node.replyContent || ''
        }
      })
    }
    
    // 选择连线
    const selectEdge = (edge) => {
      selectedEdge.value = edge
      selectedNode.value = null // 选择连线时取消选中节点
    }
    
    // 显示连线上的加号
    const showEdgePlus = (edge) => {
      hoveredEdge.value = edge
    }
    
    // 隐藏连线上的加号
    const hideEdgePlus = () => {
      hoveredEdge.value = null
    }
    
    // 获取连线中点
    const getEdgeMidpoint = (edge) => {
      // 计算贝塞尔曲线中点
      const startX = edge.source.x
      const startY = edge.source.y
      const endX = edge.target.x
      const endY = edge.target.y
      
      // 简化计算：使用直线中点作为贝塞尔曲线中点的近似
      const midX = (startX + endX) / 2
      const midY = (startY + endY) / 2
      
      return { x: midX, y: midY }
    }
    
    // 打开节点菜单
    const openNodeMenu = (edge) => {
    console.log('nodeMenu===',edge);    
      const midpoint = getEdgeMidpoint(edge)
      nodeMenu.position.x = midpoint.x
      nodeMenu.position.y = midpoint.y
    //   console.log('midpoint===',midpoint);
      
      nodeMenu.targetEdge = edge
      nodeMenu.show = true
    }
    
    // 生成唯一ID
    const generateUniqueId = (prefix = '') => {
      return `${prefix}${Date.now()}_${Math.floor(Math.random() * 1000)}`
    }
    
    // 在连线上添加节点
    const addNodeBetweenEdges = (nodeType) => {
      // 关闭菜单
      nodeMenu.show = false
      
      if (!nodeMenu.targetEdge) return
      
      const edge = nodeMenu.targetEdge
      const sourceNode = workflow.nodes.find(n => n.id === edge.source.nodeId)
      const targetNode = workflow.nodes.find(n => n.id === edge.target.nodeId)
      
      if (!sourceNode || !targetNode) return
      
      // 获取连线中点
      const midpoint = getEdgeMidpoint(edge)
      
      // 创建新节点
      const newNode = {
        id: generateUniqueId('node_'),
        type: nodeType.type,
        label: nodeType.label,
        icon: nodeType.icon,
        position: { 
          x: midpoint.x - 100, // 居中显示（节点宽度200px）
          y: midpoint.y - 40 // 居中显示（节点高度80px）
        },
        config: '{}',
        // 为大模型节点添加prompt属性
        prompt: nodeType.type === 'llm' ? '' : undefined
      }
      
      workflow.nodes.push(newNode)
      
      // 删除原连线
      const edgeIndex = workflow.edges.findIndex(e => e.id === edge.id)
      if (edgeIndex > -1) {
        workflow.edges.splice(edgeIndex, 1)
      }
      
      // 创建从源节点到新节点的连线
      const edge1 = {
        id: generateUniqueId('edge_'),
        source: {
          nodeId: sourceNode.id,
          x: sourceNode.position.x + 200, // 节点宽度
          y: sourceNode.position.y + 32 // 节点中心点y坐标
        },
        target: {
          nodeId: newNode.id,
          x: newNode.position.x,
          y: newNode.position.y + 32 // 节点中心点y坐标
        }
      }
      
      // 创建从新节点到目标节点的连线
      const edge2 = {
        id: generateUniqueId('edge_'),
        source: {
          nodeId: newNode.id,
          x: newNode.position.x + 200, // 节点宽度
          y: newNode.position.y + 32 // 节点中心点y坐标
        },
        target: {
          nodeId: targetNode.id,
          x: targetNode.position.x,
          y: targetNode.position.y + 32 // 节点中心点y坐标
        }
      }
      
      workflow.edges.push(edge1)
      workflow.edges.push(edge2)
    }
    
    // 删除选中的连线
    const deleteSelectedEdge = () => {
      if (selectedEdge.value) {
        const index = workflow.edges.findIndex(e => e.id === selectedEdge.value.id)
        if (index > -1) {
          workflow.edges.splice(index, 1)
          selectedEdge.value = null
        }
      }
    }
    
    // 清除所有选中状态
    const clearSelection = () => {
      selectedNode.value = null
      selectedEdge.value = null
      // 关闭节点菜单
      nodeMenu.show = false
    }
    
    // 添加工作流级变量
    const addWorkflowVariable = () => {
      workflowVariables.value.push({
        name: '',
        defaultValue: '',
        sourceType: 'input',
        type: 'string'
      })
    }
    
    // 删除工作流级变量
    const removeWorkflowVariable = (index) => {
      workflowVariables.value.splice(index, 1)
    }
    
    // 添加启动工作流的输入变量
    const addInputVariable = () => {
      inputVariables.value.push({
        name: '',
        defaultValue: '',
        sourceType: 'input',
        type: 'string',
        required: false
      })
    }
    
    // 删除启动工作流的输入变量
    const removeInputVariable = (index) => {
      inputVariables.value.splice(index, 1)
    }
    
    // 添加节点输入变量
    const addNodeInputVariable = () => {
      // 验证变量名称
      const newName = `variable_${Date.now()}`
      const existingNames = nodeInputVariables.value.map(v => v.name)
      
      // 检查变量名称是否重复
      if (existingNames.includes(newName)) {
        variableErrorMessageTitle.value = '添加失败'
        variableErrorMessage.value = '变量名称已存在，请使用其他名称'
        return
      }
      
      // 添加新变量
      nodeInputVariables.value.push({
        id: generateUniqueId('node_input_'),
        name: newName,
        source: '',
        sourceType: 'input',
        type: 'string'
      })
      
      // 清除错误信息
      variableErrorMessageTitle.value = ''
      variableErrorMessage.value = ''
    }

    const updateNodeInputVariable = (name) => {
      
    }

    // 名称更新
    const handleChange = (name)=>{
      updateNodeInputVariable(name)
    }
    
    // 验证变量名称
    const validateVariableName = (index) => {
      const variable = nodeInputVariables.value[index]
      if (!variable) return
      
      // 检查变量名称是否为空
      if (!variable.name || variable.name.trim() === '') {
        variableErrorMessageTitle.value = '验证失败'
        variableErrorMessage.value = '变量名称不能为空'
        return
      }
      
      // 检查变量名称是否只包含英文字母
      const englishRegex = /^[a-zA-Z_][a-zA-Z0-9_]*$/
      if (!englishRegex.test(variable.name)) {
        variableErrorMessageTitle.value = '验证失败'
        variableErrorMessage.value = '变量名称只能包含英文字母、数字和下划线'
        return
      }
      
      // 检查变量名称是否重复（排除当前变量）
      const existingNames = nodeInputVariables.value
        .map((v, i) => i !== index ? v.name : '')
        .filter(name => name !== '')
      
      if (existingNames.includes(variable.name)) {
        variableErrorMessageTitle.value = '验证失败'
        variableErrorMessage.value = '变量名称已存在，请使用其他名称'
        return
      }
      
      // 清除错误信息
      variableErrorMessageTitle.value = ''
      variableErrorMessage.value = ''
      
      // 同步更新提示词中的变量引用
      syncVariableReferences(variable.id,variable.name)
    }
    
    // 同步更新提示词中的变量引用
    const syncVariableReferences = (id,newName) => {
      console.log('syncVariableReferences===',newName);
      if (!promptInputRef.value || !selectedNode.value) return
      
      const inputElement = promptInputRef.value
      
      // 查找所有变量标签
      const variableTags = inputElement.querySelectorAll('.variable-tag')
      let updated = false
      
      variableTags.forEach(tag => {
        const varSpan = tag.querySelector('.variable-tag-name')
        const varId = varSpan.dataset.variableId
        if (varSpan && varId === id) {
          // 更新变量名称
          varSpan.textContent = newName
          updated = true
        }
      })
      
      // 如果有更新，同步到节点数据
      if (updated && selectedNode.value) {
        selectedNode.value.prompt = inputElement.textContent
      }
    }
    
    // 删除节点输入变量
    const removeNodeInputVariable = (index) => {
      nodeInputVariables.value.splice(index, 1)
      // 清除错误信息
      variableErrorMessageTitle.value = ''
      variableErrorMessage.value = ''
    }
    
    // 构建变量树形结构
    const buildVariableTree = (currentNode) => {
      const allVariables = getAllAvailableVariables(currentNode)
      const tree = []
      
      // 系统变量（SYS.开头的变量）
      const sysVars = allVariables.filter(v => v.key.startsWith('SYS.'))
      if (sysVars.length > 0) {
        const sysTree = {
          key: 'SYS',
          label: 'SYS (系统变量)',
          children: sysVars.map(variable => ({
            key: variable.key,
            label: variable.label.replace('SYS.', ''),
            children: []
          }))
        }
        tree.push(sysTree)
      }
      
      // 工作流变量（不包含.的变量，且不是系统变量）
      const workflowVars = allVariables.filter(v => !v.key.includes('.') && !v.key.startsWith('SYS.'))
      workflowVars.forEach(variable => {
        tree.push({
          key: variable.key,
          label: variable.label,
          children: []
        })
      })
      
      // 节点输出变量（包含.的变量，且不是系统变量）
      const nodeVars = allVariables.filter(v => v.key.includes('.') && !v.key.startsWith('SYS.'))
      
      // 按节点分组
      const nodes = {}
      nodeVars.forEach(variable => {
        const parts = variable.key.split('.')
        const nodeId = parts[0]
        const node = workflow.nodes.find(n => n.id === nodeId)
        if (node) {
          const nodeLabel = `${node.label} (${node.type})`
          if (!nodes[nodeId]) {
            nodes[nodeId] = {
              node,
              label: nodeLabel,
              variables: []
            }
          }
          nodes[nodeId].variables.push(variable)
        }
      })
      
      // 为每个节点构建变量树
      Object.values(nodes).forEach(nodeInfo => {
        const nodeTree = {
          key: nodeInfo.node.id,
          label: nodeInfo.label,
          children: []
        }
        
        // 构建节点的变量树
        const varTree = {}
        
        nodeInfo.variables.forEach(variable => {
          const parts = variable.key.split('.')
          const varPath = parts.slice(1).join('.') // 去掉nodeId
          const varParts = varPath.split('.')
          
          // 构建变量树
          let current = varTree
          varParts.forEach((part, index) => {
            if (!current[part]) {
              current[part] = {
                key: index === varParts.length - 1 ? variable.key : `${parts[0]}.${varParts.slice(0, index + 1).join('.')}`,
                label: index === varParts.length - 1 ? variable.label.split('.').pop() : part,
                children: {}
              }
            }
            current = current[part].children
          })
        })
        
        // 将对象树转换为数组树
        const buildTreeFromObject = (obj) => {
          return Object.values(obj).map(item => {
            return {
              key: item.key,
              label: item.label,
              children: buildTreeFromObject(item.children)
            }
          })
        }
        
        nodeTree.children = buildTreeFromObject(varTree)
        tree.push(nodeTree)
      })
      
      return tree
    }
    
    // 获取所有可用变量（开始节点定义的变量 + 通过连线可达的前面节点的输出变量）
    const getAllAvailableVariables = (currentNode) => {
      const availableVariables = []
      
      // 获取通过连线可以到达当前节点的所有前置节点
      const getPredecessorNodes = (node) => {
        const predecessors = new Set()
        
        // 递归查找所有前置节点
        const findPredecessors = (targetNode) => {
          workflow.edges.forEach(edge => {
            if (edge.target.nodeId === targetNode.id) {
              const sourceNode = workflow.nodes.find(n => n.id === edge.source.nodeId)
              if (sourceNode && !predecessors.has(sourceNode.id)) {
                predecessors.add(sourceNode.id)
                findPredecessors(sourceNode)
              }
            }
          })
        }
        
        findPredecessors(node)
        return Array.from(predecessors).map(id => workflow.nodes.find(n => n.id === id))
      }
      
      // 获取通过连线可达的前置节点
      const predecessorNodes = getPredecessorNodes(currentNode)
      
      // 检查是否可以到达开始节点
      const canReachStartNode = () => {
        // 检查前置节点中是否有开始节点
        const hasStartNode = predecessorNodes.some(node => node.type === 'start')
        // 或者当前节点就是开始节点
        return hasStartNode || currentNode.type === 'start'
      }
      
      // 如果可以到达开始节点，添加开始节点定义的变量
      if (canReachStartNode()) {
        // 添加工作流级变量
        workflowVariables.value.forEach(variable => {
          availableVariables.push({
            key: variable.name,
            label: `${variable.name} (工作流级变量)`
          })
        })
        
        // 添加启动工作流的输入变量
        inputVariables.value.forEach(variable => {
          availableVariables.push({
            key: variable.name,
            label: `${variable.name} (启动输入变量)`
          })
        })
      }
      
      // 添加前置节点的输出变量
      predecessorNodes.forEach(node => {
        const outputVariables = getNodeOutputVariables(node)
        outputVariables.forEach(variable => {
          // 添加主变量
          availableVariables.push({
            key: `${node.id}.${variable.name}`,
            label: `${node.label}.${variable.name} (${node.type})`
          })
          
          // 添加子变量
          if (variable.children && variable.children.length > 0) {
            variable.children.forEach(child => {
              availableVariables.push({
                key: `${node.id}.${variable.name}.${child.name}`,
                label: `${node.label}.${variable.name}.${child.name} (${node.type})`
              })
            })
          }
        })
      })
      
      // 添加系统变量（所有节点都可以使用）
      availableVariables.push({
        key: 'SYS.UserQuery',
        label: 'SYS.UserQuery (系统变量-用户输入)'
      })
      availableVariables.push({
        key: 'SYS.ChatHistory',
        label: 'SYS.ChatHistory (系统变量-聊天记录)'
      })
      
      return availableVariables
    }
    
    // 获取节点输出变量
    const getNodeOutputVariables = (node) => {
      // 开始节点和结束节点不显示默认输出变量
      if (node.type === 'start' || node.type === 'end') {
        return []
      }
      
      // 根据节点类型返回不同的输出变量
      const outputVariablesMap = {
        // 信息处理
        'llm': [
          {
            name: 'Output',
            type: 'object',
            description: '大模型输出内容',
            children: [
              { name: 'Content', type: 'string', description: '大模型回复内容' },
              { name: 'Tokens', type: 'number', description: '消耗的token数' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'llm_intent': [
          {
            name: 'Output',
            type: 'object',
            description: '意图识别结果',
            children: [
              { name: 'Intent', type: 'string', description: '识别的意图' },
              { name: 'Confidence', type: 'number', description: '识别置信度' },
              { name: 'Entities', type: 'array', description: '识别的实体' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'llm_knowledge': [
          {
            name: 'Output',
            type: 'object',
            description: '知识问答结果',
            children: [
              { name: 'Answer', type: 'string', description: '回答内容' },
              { name: 'References', type: 'array', description: '参考资料列表' },
              { name: 'Tokens', type: 'number', description: '消耗的token数' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'llm_tag': [
          {
            name: 'Output',
            type: 'object',
            description: '标签提取结果',
            children: [
              { name: 'Tags', type: 'array', description: '提取的标签列表' },
              { name: 'ConfidenceScores', type: 'object', description: '标签置信度分数' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'knowledge_retrieval': [
          {
            name: 'Output',
            type: 'object',
            description: '知识检索结果',
            children: [
              { name: 'Documents', type: 'array', description: '检索到的文档列表' },
              { name: 'TotalCount', type: 'number', description: '检索到的文档总数' },
              { name: 'ExecutionTime', type: 'number', description: '检索执行时间（毫秒）' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'plugin': [
          {
            name: 'Output',
            type: 'object',
            description: '插件执行结果',
            children: [
              { name: 'Result', type: 'object', description: '插件返回结果' },
              { name: 'PluginName', type: 'string', description: '插件名称' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'tool': [
          {
            name: 'Output',
            type: 'object',
            description: '工具执行结果',
            children: [
              { name: 'Result', type: 'object', description: '工具返回结果' },
              { name: 'ToolName', type: 'string', description: '工具名称' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'code': [
          {
            name: 'Output',
            type: 'object',
            description: '代码执行结果',
            children: [
              { name: 'Code', type: 'string', description: '代码内容' },
              { name: 'Language', type: 'string', description: '代码语言' },
              { name: 'ExecutionResult', type: 'string', description: '代码执行结果' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'workflow': [
          {
            name: 'Output',
            type: 'object',
            description: '子工作流执行结果',
            children: [
              { name: 'Result', type: 'object', description: '子工作流返回结果' },
              { name: 'WorkflowId', type: 'string', description: '子工作流ID' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'agent': [
          {
            name: 'Output',
            type: 'object',
            description: 'Agent执行结果',
            children: [
              { name: 'Result', type: 'object', description: 'Agent返回结果' },
              { name: 'AgentName', type: 'string', description: 'Agent名称' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        // 变量处理
        'variable_aggregate': [
          {
            name: 'Output',
            type: 'object',
            description: '变量聚合结果',
            children: [
              { name: 'AggregatedValue', type: 'object', description: '聚合后的变量值' },
              { name: 'AggregationType', type: 'string', description: '聚合类型' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'variable_assign': [
          {
            name: 'Output',
            type: 'object',
            description: '变量赋值结果',
            children: [
              { name: 'VariableName', type: 'string', description: '变量名称' },
              { name: 'VariableValue', type: 'object', description: '变量值' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'variable_convert': [
          {
            name: 'Output',
            type: 'object',
            description: '变量转换结果',
            children: [
              { name: 'ConvertedValue', type: 'object', description: '转换后的变量值' },
              { name: 'SourceType', type: 'string', description: '源数据类型' },
              { name: 'TargetType', type: 'string', description: '目标数据类型' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        // 基础
        'condition': [
          {
            name: 'Output',
            type: 'object',
            description: '条件判断结果',
            children: [
              { name: 'ConditionMet', type: 'boolean', description: '条件是否满足' },
              { name: 'ConditionResult', type: 'string', description: '条件判断结果' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'reply': [
          {
            name: 'Output',
            type: 'object',
            description: '回复结果',
            children: [
              { name: 'ReplyContent', type: 'string', description: '回复内容' },
              { name: 'ReplyType', type: 'string', description: '回复类型' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'message_queue': [
          {
            name: 'Output',
            type: 'object',
            description: '消息队列操作结果',
            children: [
              { name: 'MessageId', type: 'string', description: '消息ID' },
              { name: 'QueueName', type: 'string', description: '队列名称' },
              { name: 'Operation', type: 'string', description: '执行的操作' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'database': [
          {
            name: 'Output',
            type: 'object',
            description: '数据库操作结果',
            children: [
              { name: 'Result', type: 'object', description: '数据库操作返回结果' },
              { name: 'AffectedRows', type: 'number', description: '影响的行数' },
              { name: 'Operation', type: 'string', description: '执行的数据库操作' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'loop': [
          {
            name: 'Output',
            type: 'object',
            description: '循环执行结果',
            children: [
              { name: 'LoopCount', type: 'number', description: '循环次数' },
              { name: 'LoopResults', type: 'array', description: '循环结果列表' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ],
        'batch_process': [
          {
            name: 'Output',
            type: 'object',
            description: '批处理执行结果',
            children: [
              { name: 'ProcessedCount', type: 'number', description: '处理的记录数' },
              { name: 'SuccessCount', type: 'number', description: '成功的记录数' },
              { name: 'FailedCount', type: 'number', description: '失败的记录数' },
              { name: 'Results', type: 'array', description: '处理结果列表' }
            ]
          },
          {
            name: 'Error',
            type: 'object',
            description: '运行时的报错信息',
            children: [
              { name: 'FailCode', type: 'string', description: '运行时报错Code' },
              { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
            ]
          }
        ]
      }
      
      // 默认输出变量
      const defaultOutputVariables = [
        {
          name: 'Output',
          type: 'object',
          description: '输出内容',
          children: [
            { name: 'Result', type: 'string', description: '节点执行结果' }
          ]
        },
        {
          name: 'Error',
          type: 'object',
          description: '运行时的报错信息',
          children: [
            { name: 'FailCode', type: 'string', description: '运行时报错Code' },
            { name: 'FailMessage', type: 'string', description: '运行时报错描述' }
          ]
        }
      ]
      
      return outputVariablesMap[node.type] || defaultOutputVariables
    }
    
    // 键盘事件处理
    const handleKeyDown = (event) => {
      // 按下Delete或Backspace键删除选中的连线
      if ((event.key === 'Delete' || event.key === 'Backspace') && selectedEdge.value) {
        deleteSelectedEdge()
      }
    }
    
    // 节点拖拽相关变量
    const isDragging = ref(false)
    const draggedNode = ref(null)
    const dragStartPos = ref({ x: 0, y: 0 })
    
    // 节点鼠标按下事件
    const onNodeMouseDown = (event, node) => {
      if (event.target.classList.contains('el-button')) {
        return
      }
      
      isDragging.value = true
      draggedNode.value = node
      dragStartPos.value = {
        x: event.clientX - node.position.x,
        y: event.clientY - node.position.y
      }
      
      // 添加全局事件监听
      document.addEventListener('mousemove', onMouseMove)
      document.addEventListener('mouseup', onMouseUp)
    }
    
    // 鼠标移动事件
    const onMouseMove = (event) => {
      if (!isDragging.value || !draggedNode.value) {
        return
      }
      
      const newX = event.clientX - dragStartPos.value.x
      const newY = event.clientY - dragStartPos.value.y
      
      // 更新节点位置
      draggedNode.value.position.x = newX
      draggedNode.value.position.y = newY
      
      // 更新与该节点相关的所有连线
        updateNodeEdges(draggedNode.value)
       
    }
    
    // 生成贝塞尔曲线路径
    const getCurvePath = (x1, y1, x2, y2) => {
      // 计算控制点，实现平滑曲线
      const dx = Math.abs(x2 - x1)
      const controlOffset = Math.max(dx / 2, 100) // 控制点偏移量
      
      // 起点控制点：向右偏移controlOffset
      const cx1 = x1 + controlOffset
      const cy1 = y1
      
      // 终点控制点：向左偏移controlOffset
      const cx2 = x2 - controlOffset
      const cy2 = y2
      
      // 返回贝塞尔曲线路径
      return `M ${x1} ${y1} C ${cx1} ${cy1}, ${cx2} ${cy2}, ${x2} ${y2}`
    }
    
    // 更新节点相关的所有连线
    const updateNodeEdges = (node) => {
      workflow.edges.forEach(edge => {
        // 更新以该节点为源的连线
        if (edge.source.nodeId === node.id) {
          edge.source.x = node.position.x + 200 // 节点宽度
          edge.source.y = node.position.y + 32 // 节点中心点y坐标，向下移动8px
        }
        
        // 更新以该节点为目标的连线
        if (edge.target.nodeId === node.id) {
          edge.target.x = node.position.x
          edge.target.y = node.position.y + 32 // 节点中心点y坐标，向下移动8px
        }
      })
    }
    
    // 鼠标释放事件
    const onMouseUp = () => {
      if (isDragging.value) {
        isDragging.value = false
        draggedNode.value = null
        
        // 移除全局事件监听
        document.removeEventListener('mousemove', onMouseMove)
        document.removeEventListener('mouseup', onMouseUp)
      }
    }
    
    // 端口鼠标按下事件 - 开始连线
    const onPortMouseDown = (event, node, portType) => {
      if (portType !== 'output') return
      
      event.stopPropagation()
      isConnecting.value = true
      connectionStartNode.value = node
      
      // 获取端口在画布中的绝对位置
      const canvasRect = document.querySelector('.canvas').getBoundingClientRect()
      const portRect = event.target.getBoundingClientRect()
      
      tempEdge.show = true
      tempEdge.start.x = portRect.right - canvasRect.left - 2
      tempEdge.start.y = portRect.top + portRect.height / 2 - canvasRect.top
      tempEdge.end.x = tempEdge.start.x
      tempEdge.end.y = tempEdge.start.y
      tempEdge.sourceNodeId = node.id
      
      // 添加全局事件监听
      document.addEventListener('mousemove', onConnectMouseMove)
      document.addEventListener('mouseup', onConnectMouseUp)
    }
    
    // 连线过程中的鼠标移动事件
    const onConnectMouseMove = (event) => {
      if (!isConnecting.value) return
      
      const canvasRect = document.querySelector('.canvas').getBoundingClientRect()
      tempEdge.end.x = event.clientX - canvasRect.left
      tempEdge.end.y = event.clientY - canvasRect.top
    }
    
    // 连线过程中的鼠标释放事件
    const onConnectMouseUp = (event) => {
      isConnecting.value = false
      
      // 检查是否释放到了目标端口
      const targetElement = event.target
      if (targetElement.classList.contains('port') && targetElement.classList.contains('port-input')) {
        // 找到目标节点
        const targetNodeElement = targetElement.closest('.workflow-node')
        if (targetNodeElement) {
          const targetNodeId = targetNodeElement.dataset.nodeId
          if (targetNodeId && targetNodeId !== tempEdge.sourceNodeId) {
            // 检查两个节点之间是否已经存在连线
            const existingEdge = workflow.edges.find(edge => 
              edge.source.nodeId === tempEdge.sourceNodeId && edge.target.nodeId === targetNodeId
            )
            
            // 如果不存在，创建新连线
            if (!existingEdge) {
              // 找到源节点和目标节点
              const sourceNode = workflow.nodes.find(n => n.id === tempEdge.sourceNodeId)
              const targetNode = workflow.nodes.find(n => n.id === targetNodeId)
              
              if (sourceNode && targetNode) {
                // 计算实际的连接点坐标
                const sourceX = sourceNode.position.x + 200 // 节点宽度
                const sourceY = sourceNode.position.y + 32 // 节点中心点y坐标，向下移动8px
                const targetX = targetNode.position.x
                const targetY = targetNode.position.y + 32 // 节点中心点y坐标，向下移动8px
                
                // 创建新连线
                const newEdge = {
                  id: generateUniqueId('edge_'),
                  source: {
                    nodeId: tempEdge.sourceNodeId,
                    x: sourceX,
                    y: sourceY
                  },
                  target: {
                    nodeId: targetNodeId,
                    x: targetX,
                    y: targetY
                  }
                }
                
                workflow.edges.push(newEdge)
              }
            }
          }
        }
      }
      
      // 重置临时连线
      tempEdge.show = false
      connectionStartNode.value = null
      
      // 移除全局事件监听
      document.removeEventListener('mousemove', onConnectMouseMove)
      document.removeEventListener('mouseup', onConnectMouseUp)
    }
    
    // 移除节点
    const removeNode = (nodeId) => {
      const node = workflow.nodes.find(n => n.id === nodeId)
      if (node) {
        // 不允许删除开始和结束节点
        if (node.type === 'start' || node.type === 'end') {
          ElMessage.warning('开始节点和结束节点不能删除')
          return
        }
        
        const index = workflow.nodes.findIndex(n => n.id === nodeId)
        if (index > -1) {
          workflow.nodes.splice(index, 1)
          // 同时移除相关连线
          workflow.edges = workflow.edges.filter(edge => 
            edge.source.nodeId !== nodeId && edge.target.nodeId !== nodeId
          )
          
          if (selectedNode.value && selectedNode.value.id === nodeId) {
            selectedNode.value = null
          }
        }
      }
    }
    
    // 生命周期钩子
    onMounted(() => {
      loadWorkflow()
      // 添加键盘事件监听
      document.addEventListener('keydown', handleKeyDown)
      // 初始化节点
      initWorkflowNodes()
    })
    
    // 监听showCanvas变化，进入设计器时初始化节点
    watch(showCanvas, (newVal) => {
      if (newVal) {
        // 延迟执行，确保DOM已渲染
        nextTick(() => {
          initWorkflowNodes()
        })
      }
    })
    
    // 监听selectedNode变化，同步输入变量数据
    watch(selectedNode, (newNode) => {
      if (newNode) {
        // 从节点对象中加载输入变量
        nodeInputVariables.value = newNode.inputVariables || []
      } else {
        nodeInputVariables.value = []
      }
    })
    
    // 监听nodeInputVariables变化，同步到selectedNode
    watch(nodeInputVariables, (newVariables) => {
      if (selectedNode.value) {
        selectedNode.value.inputVariables = [...newVariables]
      }
    }, { deep: true })
    
    // 组件卸载前清理事件监听
    onUnmounted(() => {
      document.removeEventListener('mousemove', onMouseMove)
      document.removeEventListener('mouseup', onMouseUp)
      // 移除键盘事件监听
      document.removeEventListener('keydown', handleKeyDown)
    })
    
    return {
      isEdit,
      saving,
      showCanvas,
      selectedNode,
      selectedEdge,
      workflow,
      nodeLibrary,
      tempEdge,
      hoveredEdge,
      nodeMenu,
      isDragging,
      draggedNode,
      workflowVariables,
      inputVariables,
      nodeInputVariables,
      handleChange,
      saveWorkflow,
      debugWorkflow,
      showDebugPanel,
      chatMessages,
      chatInput,
      chatLoading,
      nodeDebugStatus,
      showExecutionDetails,
      executionResults,
      sendChatMessage,
      enterDesigner,
      cancel,
      onDragStart,
      onDrop,
      removeNode,
      onPortMouseDown,
      onNodeMouseDown,
      selectNode,
      selectEdge,
      showEdgePlus,
      hideEdgePlus,
      getEdgeMidpoint,
      openNodeMenu,
      addNodeBetweenEdges,
      addWorkflowVariable,
      removeWorkflowVariable,
      addInputVariable,
      removeInputVariable,
      addNodeInputVariable,
      removeNodeInputVariable,
      getNodeOutputVariables,
      getAllAvailableVariables,
      buildVariableTree,
      getCurvePath,
      clearSelection,
      // 变量选择面板相关
      showVariablePanel,
      availableInputVariables,
      variablePanelRef,
      promptInputRef,
      handlePromptInput,
      handlePromptFocus,
      handlePromptBlur,
      insertVariable,
      // 回复节点变量选择面板相关
      showReplyVariablePanel,
      replyVariablePanelRef,
      replyInputRef,
      handleReplyInput,
      handleReplyFocus,
      handleReplyBlur,
      insertReplyVariable,
      // 变量验证相关
      variableErrorMessage,
      variableErrorMessageTitle,
      validateVariableName,
      syncVariableReferences
    }
  }
}
</script>

<style scoped>
.workflow-designer {
  height: 100vh;
  width: 100%;
  background: #f5f5f5;
}
</style>

<!-- 非scoped样式，用于动态插入的变量标签 -->
<style>
.variable-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: #F4EEFC;
  color: #7B5AE8;
  font-size: 12px;
  padding: 4px;
  border-radius: 5px;
  font-weight: 600;
  margin: 0 4px;
  cursor: default;
  user-select: none;
  outline: none;
  letter-spacing: 0.5px;
}
.variable-tag-var {
  border: 1px solid;
  font-size: smaller;
  padding: 1px;
}
</style>

<style scoped>

.designer-header {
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

.header-right {
  display: flex;
  gap: 10px;
}

.node-library {
  background: white;
  border-right: 1px solid #e6e6e6;
  padding: 20px;
  overflow-y: auto;
  max-height: calc(100vh - 60px);
}

.node-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.node-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border: 1px solid #e6e6e6;
  border-radius: 6px;
  cursor: grab;
  transition: all 0.3s;
}

.node-item:hover {
  border-color: #409eff;
  background: #ecf5ff;
}

.node-item:active {
  cursor: grabbing;
}

.designer-main {
  padding: 20px;
  overflow: hidden;
}

.canvas-container {
  height: 100%;
  background: white;
  border: 1px solid #e6e6e6;
  border-radius: 6px;
  overflow: hidden;
}

.workflow-canvas {
  height: 100%;
  position: relative;
}

.workflow-config {
  margin: 20px;
}

.canvas {
  height: 100%;
  position: relative;
  background: #fafafa;
}

.llm-prompt-section {
  margin-bottom: 20px;
}

.reply-section {
  margin-bottom: 20px;
}

.reply-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #303133;
}

.reply-config {
  width: 100%;
}

.llm-prompt-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #303133;
}

.required-mark {
  color: #f56c6c;
  margin-right: 4px;
}

.prompt-config {
  width: 100%;
}

.prompt-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 8px;
}

.prompt-actions {
  display: flex;
  gap: 8px;
}

.input-wrapper {
  position: relative;
}

.variable-panel {
  position: fixed;
  z-index: 10000;
  background: white;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  min-width: 220px;
  max-height: 250px;
  overflow-y: auto;
}

.variable-panel-header {
  padding: 12px 16px;
  font-weight: 600;
  font-size: 14px;
  border-bottom: 1px solid #e6e6e6;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  color: white;
  border-radius: 8px 8px 0 0;
}

.variable-list {
  padding: 4px 0;
  max-height: 200px;
  overflow-y: auto;
}

.variable-item {
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 13px;
  color: #303133;
  border-radius: 6px;
  margin: 2px 8px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.variable-item:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.variable-item::before {
  content: '';
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(102, 126, 234, 0.1);
  transition: all 0.2s;
}

.variable-item:hover::before {
  background: white;
}

.variable-item:hover {
  background-color: #ecf5ff;
}

.grid-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: #fafafa;
  background-image: radial-gradient(#d9d9d9 1px, transparent 1px);
  background-size: 20px 20px;
  background-position: center center;
}

.workflow-node {
  position: absolute;
  width: 200px;
  background: white;
  border: 1px solid #409eff;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
  cursor: move;
  user-select: none;
  transition: all 0.2s;
  z-index: 10;
  overflow: hidden;
}

/* 拖动过程中禁用过渡效果，避免延迟 */
.workflow-node.dragging {
  transition: none;
}

.workflow-node.selected {
  border-color: #1890ff;
  box-shadow: 0 0 0 2px rgba(24, 144, 255, 0.2);
}

/* 节点调试状态样式 */
.workflow-node.debug-pending {
  border-color: #909399;
  background: #f4f4f5;
}

.workflow-node.debug-pending .node-header {
  background: #e9e9eb;
  color: #909399;
}

.workflow-node.debug-running {
  border-color: #9c27b0;
  background: #f3e5f5;
  animation: pulse 1.5s ease-in-out infinite;
}

.workflow-node.debug-running .node-header {
  background: #e1bee7;
  color: #9c27b0;
}

@keyframes pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(156, 39, 176, 0.4);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(156, 39, 176, 0);
  }
}

.workflow-node.debug-success {
  border-color: #52c41a;
  background: #f6ffed;
}

.workflow-node.debug-success .node-header {
  background: #d9f7be;
  color: #52c41a;
}

.workflow-node.debug-failed {
  border-color: #ff4d4f;
  background: #fff1f0;
}

.workflow-node.debug-failed .node-header {
  background: #ffccc7;
  color: #ff4d4f;
}

.node-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 10px;
  background: #f0f5ff;
  color: #1890ff;
  border-bottom: 1px solid #e6f7ff;
  font-size: 14px;
  font-weight: 500;
}

.node-header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.error-icon {
  color: #ff4d4f;
  font-size: 18px;
  cursor: pointer;
}

.error-icon:hover {
  color: #ff7875;
}

.workflow-node.selected .node-header {
  background: #e6f7ff;
}

.node-header .el-icon {
  color: #1890ff;
  /* margin-right: 6px; */
  font-size: 16px;
}

.node-header span {
  flex: 1;
}

.node-content {
  padding: 8px 10px;
  font-size: 12px;
  color: #666;
}

.node-type {
  font-size: 11px;
  color: #999;
  margin-top: 2px;
}

/* 连接点样式 */
.node-ports {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.port {
  position: absolute;
  width: 16px;
  height: 16px;
  background: #fff;
  border: 2px solid #1890ff;
  border-radius: 50%;
  pointer-events: all;
  cursor: pointer;
  transition: all 0.2s;
  z-index: 11;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #1890ff;
  font-weight: bold;
}

.port::before {
  content: '+';
  display: block;
  line-height: 1;
}

/* .port:hover {
  transform: scale(1.2);
  background: #1890ff;
  color: #fff;
} */

.port-input {
  left: 0px;
  top: 50%;
  transform: translateY(-50%);
}

.port-output {
  right: 0px;
  top: 50%;
  transform: translateY(-50%);
}

.workflow-edges {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

/* 箭头标记 */
.workflow-edges defs marker#arrow {
  viewbox: "0 0 10 10";
  refX: 8;
  refY: 5;
  markerWidth: 6;
  markerHeight: 6;
  orient: auto;
}

.workflow-edges defs marker#arrow path {
  d: M 0 0 L 10 5 L 0 10 z;
  fill: #1890ff;
}

.workflow-edges line {
  marker-end: url(#arrow);
  stroke: #1890ff;
  stroke-width: 2;
  stroke-dasharray: none;
  transition: all 0.2s;
}

.property-panel {
  background: white;
  border-left: 1px solid #e6e6e6;
  padding: 20px;
  overflow-y: auto;
}

.property-content h3 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #333;
}

.no-selection {
  text-align: center;
  color: #999;
  padding: 40px 0;
}

/* 变量标签样式 */
.prompt-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  min-height: 120px;
  max-height: 300px;
  overflow-y: auto;
  outline: none;
  font-family: inherit;
  font-size: 14px;
  line-height: 1.5;
  color: #303133;
}

.prompt-editor:empty:before {
  content: attr(placeholder);
  color: #c0c4cc;
}

.prompt-editor:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 回复编辑器样式 */
.reply-editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
  min-height: 120px;
  max-height: 300px;
  overflow-y: auto;
  outline: none;
  font-family: inherit;
  font-size: 14px;
  line-height: 1.5;
  color: #303133;
}

.reply-editor:empty:before {
  content: attr(placeholder);
  color: #c0c4cc;
}

.reply-editor:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}



/* 节点选择菜单样式 */
.node-menu {
  position: absolute;
  transform: translate(-50%, -50%);
  z-index: 1000;
  min-width: 200px;
}

.node-menu-card {
  padding: 0;
  margin: 0;
}

.node-menu-list {
  max-height: 300px;
  overflow-y: auto;
}

.node-menu-item {
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.node-menu-item:hover {
  background-color: #ecf5ff;
  color: #409eff;
}

/* 确保SVG中的文本元素能被正确渲染 */
.workflow-edges text {
  pointer-events: none;
  font-family: Arial, sans-serif;
}

/* 变量配置区域样式 */
.variable-section {
  margin-bottom: 20px;
}

.no-data {
  text-align: center;
  color: #999;
  padding: 20px 0;
  font-size: 14px;
}

/* 美化el-divider样式 */
:deep(.el-divider) {
  margin: 20px 0 15px 0;
}

/* 美化el-table样式 */
:deep(.el-table) {
  margin-bottom: 10px;
}

:deep(.el-table__header-wrapper) {
  background-color: #fafafa;
}

:deep(.el-table__body-wrapper) {
  min-height: 80px;
}

/* 美化按钮样式 */
:deep(.el-button--small) {
  padding: 6px 12px;
}

/* 美化输入框样式 */
:deep(.el-input__inner) {
  border-radius: 4px;
}

/* 美化选择器样式 */
:deep(.el-select) {
  width: 100%;
}

/* 移除el-card的hover效果 */
:deep(.el-card) {
  transition: none !important;
  box-shadow: none !important;
}

:deep(.el-card:hover),
:deep(.el-card.is-hover-shadow:hover) {
  box-shadow: none !important;
  border-color: #dcdfe6 !important;
  transform: none !important;
}

/* 输出变量区域样式 */
.output-variables-section {
  margin-bottom: 20px;
}

.output-variable-item {
  margin-bottom: 15px;
  padding: 10px;
  background-color: #fafafa;
  border-radius: 4px;
}

.variable-header {
  display: flex;
  align-items: center;
  font-weight: 500;
  margin-bottom: 8px;
}

.variable-name {
  margin-right: 10px;
  font-weight: 600;
  color: #333;
}

.variable-type {
  font-size: 12px;
  color: #666;
  background-color: #e6f7ff;
  padding: 2px 6px;
  border-radius: 3px;
}

.variable-description {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
  margin-left: 20px;
}

.variable-children {
  margin-left: 30px;
}

.child-variable {
  margin-bottom: 8px;
  padding: 8px;
  background-color: #f0f5ff;
  border-radius: 3px;
}

.child-variable-name {
  font-weight: 500;
  margin-right: 8px;
  color: #409eff;
}

.child-variable-type {
  font-size: 11px;
  color: #666;
  background-color: #ecf5ff;
  padding: 1px 4px;
  border-radius: 2px;
}

.child-variable-description {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
  margin-left: 0;
}

/* 美化折叠面板样式 */
:deep(.el-collapse) {
  border: none;
}

:deep(.el-collapse-item) {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  margin-bottom: 10px;
  overflow: hidden;
}

:deep(.el-collapse-item__header) {
  background-color: #fafafa;
  border-bottom: 1px solid #ebeef5;
  padding: 12px 15px;
}

:deep(.el-collapse-item__content) {
  padding: 15px;
  background-color: white;
}

/* 美化折叠面板箭头样式 */
:deep(.el-collapse-item__header__arrow) {
  font-size: 14px;
}

/* 调试面板样式 */
.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.debug-legend {
  display: flex;
  gap: 15px;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  margin-bottom: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 3px;
  border: 1px solid #dcdfe6;
}

.legend-pending {
  background: #f4f4f5;
  border-color: #909399;
}

.legend-running {
  background: #f3e5f5;
  border-color: #9c27b0;
}

.legend-success {
  background: #f6ffed;
  border-color: #52c41a;
}

.legend-failed {
  background: #fff1f0;
  border-color: #ff4d4f;
}

/* 执行成功消息样式 */
.execution-success-message {
  background: linear-gradient(135deg, #e8f5e9 0%, #f6ffed 100%);
  border: 1px solid #52c41a;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 10px;
}

.execution-success-message .message-content {
  background: white;
  border: none;
  box-shadow: 0 2px 8px rgba(82, 196, 26, 0.15);
}

.expand-button {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  margin-top: 10px;
  background: #f0f9ff;
  border: 1px solid #409eff;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  color: #409eff;
  font-size: 13px;
}

.expand-button:hover {
  background: #409eff;
  color: white;
}

/* 执行详情样式 */
.execution-details {
  margin-top: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 6px;
  border: 1px solid #e6f7ff;
}

.execution-flow {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.execution-step {
  background: white;
  border-radius: 6px;
  padding: 12px;
  border-left: 4px solid #dcdfe6;
  transition: all 0.3s;
}

.execution-step.step-success {
  border-left-color: #52c41a;
  background: linear-gradient(to right, #f6ffed, #ffffff);
}

.execution-step.step-failed {
  border-left-color: #ff4d4f;
  background: linear-gradient(to right, #fff1f0, #ffffff);
}

.step-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.step-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.step-label {
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.step-type {
  font-size: 12px;
  color: #909399;
  background: #f4f4f5;
  padding: 2px 8px;
  border-radius: 3px;
}

.step-content {
  margin-top: 10px;
}

.step-output h4 {
  margin: 0 0 8px 0;
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

.step-output pre {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  font-size: 12px;
  color: #303133;
  overflow-x: auto;
  margin: 0;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.debug-chat-container {
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  background: #ededed;
  display: flex;
  flex-direction: column;
}

.chat-message {
  margin-bottom: 8px;
  animation: fadeIn 0.3s ease-in;
  display: flex;
  flex-direction: column;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-wrapper {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  max-width: 75%;
  margin-bottom: 12px;
}

.message-user {
  /* flex-direction: row-reverse; */
  align-self: flex-end;
  margin-left: auto;
}

.message-assistant {
  flex-direction: row;
  align-self: flex-start;
  margin-right: auto;
}

.message-system {
  justify-content: center;
  align-self: center;
  margin: 0 auto;
  max-width: 100%;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  flex-shrink: 0;
  overflow: hidden;
  border: none;
}

.message-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar {
  order: 2;
}

.ai-avatar {
  order: 0;
}

.message-content {
  padding: 8px 12px;
  position: relative;
  max-width: 100%;
  word-wrap: break-word;
  line-height: 1.4;
}

.message-user .message-content {
  background: #95ec69;
  color: #fff;
  border: none;
  box-shadow: none;
  /* 微信风格：右下角小圆角（靠近头像），其他角大圆角 */
  border-radius: 8px 8px 2px 8px;
  order: 1;
}

.message-assistant .message-content {
  background: #fff;
  color: #191919;
  border: none;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
  /* 微信风格：左下角小圆角（靠近头像），其他角大圆角 */
  border-radius: 8px 8px 8px 2px;
  order: 1;
}

.message-system .message-content {
  background: rgba(0, 0, 0, 0.05);
  color: #999;
  border: none;
  border-radius: 4px;
  padding: 6px 12px;
  font-size: 13px;
  text-align: center;
}

.message-text {
  font-size: 15px;
  line-height: 1.4;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message-user .message-text {
  color: #fff;
}

.message-assistant .message-text {
  color: #191919;
}

.loading-text {
  display: flex;
  align-items: center;
  gap: 8px;
}

.chat-input-area {
  border-top: 1px solid #ebeef5;
  padding-top: 10px;
}

.chat-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.hint {
  font-size: 12px;
  color: #909399;
}

</style>
