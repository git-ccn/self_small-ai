<template>
  <div class="ai-chat">
    <el-container>
      <!-- 头部导航 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>AI智能助手</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="showFeatureDialog">
            <el-icon><Magic /></el-icon>
            AI功能
          </el-button>
          <el-button @click="clearChat">
            <el-icon><Delete /></el-icon>
            清空对话
          </el-button>
        </div>
      </el-header>

      <el-container>
        <!-- 侧边栏 - AI功能 -->
        <el-aside width="300px" class="chat-sidebar">
          <el-card class="feature-card">
            <template #header>
              <span>AI功能</span>
            </template>
            
            <div class="feature-list">
              <div class="feature-item" @click="showSummarizeDialog">
                <el-icon><Document /></el-icon>
                <span>文本总结</span>
              </div>
              <div class="feature-item" @click="showTranslateDialog">
                <el-icon><Translation /></el-icon>
                <span>文本翻译</span>
              </div>
              <div class="feature-item" @click="showCodeGenDialog">
                <el-icon><Code /></el-icon>
                <span>代码生成</span>
              </div>
              <div class="feature-item" @click="showAnalyzeDialog">
                <el-icon><DataAnalysis /></el-icon>
                <span>文本分析</span>
              </div>
            </div>
          </el-card>

          <!-- 聊天历史 -->
          <el-card class="history-card">
            <template #header>
              <div class="card-header">
                <span>聊天历史</span>
                <el-button size="small" @click="loadChatHistory">
                  <el-icon><Refresh /></el-icon>
                </el-button>
              </div>
            </template>
            
            <div class="history-list">
              <div 
                v-for="session in chatSessions" 
                :key="session.id"
                class="history-item"
                :class="{ active: currentSessionId === session.id }"
                @click="switchSession(session.id)"
              >
                <div class="session-title">{{ session.title }}</div>
                <div class="session-time">{{ formatTime(session.lastMessageTime) }}</div>
              </div>
            </div>
          </el-card>
        </el-aside>

        <!-- 主聊天区域 -->
        <el-main class="chat-main">
          <!-- 返回按钮 -->
          <BackButton />
          <!-- 聊天消息列表 -->
          <div class="chat-messages" ref="messagesContainer">
            <div 
              v-for="message in messages" 
              :key="message.id"
              class="message-item"
              :class="{ 'user-message': message.role === 'user', 'ai-message': message.role === 'assistant' }"
            >
              <div class="message-avatar">
                <el-icon v-if="message.role === 'user'"><User /></el-icon>
                <el-icon v-else><Robot /></el-icon>
              </div>
              <div class="message-content">
                <div v-if="message.role === 'user'" class="message-text">
                  {{ message.content }}
                </div>
                <div v-else class="markdown-body message-text">
                  <v-md-preview :text="message.content" :highlight-lines="false" />
                </div>
                <div class="message-time">{{ formatTime(message.createdAt) }}</div>
              </div>
            </div>
            
            <!-- 加载中提示 -->
            <div v-if="isLoading" class="message-item ai-message">
              <div class="message-avatar">
                <el-icon><Robot /></el-icon>
              </div>
              <div class="message-content">
                <div class="message-text">
                  <el-icon class="loading-icon"><Loading /></el-icon>
                  AI正在思考中...
                </div>
              </div>
            </div>
          </div>

          <!-- 固定输入区域 -->
          <div class="chat-input-fixed">
            <el-card class="input-card">
              <el-input
                v-model="inputMessage"
                type="textarea"
                :rows="3"
                placeholder="请输入您的问题..."
                @keydown.ctrl.enter="sendMessage"
                :disabled="isLoading"
                resize="none"
              />
              <div class="input-actions">
                <el-button 
                  type="primary" 
                  @click="sendMessage"
                  :disabled="!inputMessage.trim()"
                >
                  <el-icon><Promotion /></el-icon>
                  发送
                </el-button>
                <span class="input-tip">Ctrl+Enter 发送</span>
              </div>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 文本总结对话框 -->
    <el-dialog
      v-model="summarizeDialogVisible"
      title="文本总结"
      width="600px"
    >
      <el-input
        v-model="summarizeInput"
        type="textarea"
        :rows="6"
        placeholder="请输入需要总结的文本..."
      />
      <template #footer>
        <el-button @click="summarizeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSummarize" :loading="isProcessing">
          总结
        </el-button>
      </template>
    </el-dialog>

    <!-- 文本翻译对话框 -->
    <el-dialog
      v-model="translateDialogVisible"
      title="文本翻译"
      width="600px"
    >
      <el-form :model="translateForm" label-width="80px">
        <el-form-item label="目标语言">
          <el-select v-model="translateForm.targetLanguage" placeholder="选择目标语言">
            <el-option label="英语" value="英语" />
            <el-option label="日语" value="日语" />
            <el-option label="韩语" value="韩语" />
            <el-option label="法语" value="法语" />
            <el-option label="德语" value="德语" />
            <el-option label="西班牙语" value="西班牙语" />
          </el-select>
        </el-form-item>
        <el-form-item label="原文">
          <el-input
            v-model="translateForm.text"
            type="textarea"
            :rows="4"
            placeholder="请输入需要翻译的文本..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="translateDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleTranslate" :loading="isProcessing">
          翻译
        </el-button>
      </template>
    </el-dialog>

    <!-- 代码生成对话框 -->
    <el-dialog
      v-model="codeGenDialogVisible"
      title="代码生成"
      width="700px"
    >
      <el-form :model="codeGenForm" label-width="80px">
        <el-form-item label="编程语言">
          <el-select v-model="codeGenForm.language" placeholder="选择编程语言">
            <el-option label="Java" value="Java" />
            <el-option label="Python" value="Python" />
            <el-option label="JavaScript" value="JavaScript" />
            <el-option label="TypeScript" value="TypeScript" />
            <el-option label="C++" value="C++" />
            <el-option label="Go" value="Go" />
          </el-select>
        </el-form-item>
        <el-form-item label="功能描述">
          <el-input
            v-model="codeGenForm.description"
            type="textarea"
            :rows="4"
            placeholder="请描述需要实现的功能..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="codeGenDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCodeGen" :loading="isProcessing">
          生成代码
        </el-button>
      </template>
    </el-dialog>

    <!-- 文本分析对话框 -->
    <el-dialog
      v-model="analyzeDialogVisible"
      title="文本分析"
      width="600px"
    >
      <el-input
        v-model="analyzeInput"
        type="textarea"
        :rows="6"
        placeholder="请输入需要分析的文本..."
      />
      <template #footer>
        <el-button @click="analyzeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAnalyze" :loading="isProcessing">
          分析
        </el-button>
      </template>
    </el-dialog>

    <!-- 功能展示对话框 -->
    <el-dialog
      v-model="featureDialogVisible"
      title="AI功能展示"
      width="800px"
    >
      <div class="feature-showcase">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="showcase-card">
              <template #header>
                <div class="card-header">
                  <el-icon><Document /></el-icon>
                  <span>文本总结</span>
                </div>
              </template>
              <p>自动提取文本关键信息，生成简洁明了的总结</p>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="showcase-card">
              <template #header>
                <div class="card-header">
                  <el-icon><Translation /></el-icon>
                  <span>文本翻译</span>
                </div>
              </template>
              <p>支持多种语言之间的准确翻译</p>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="showcase-card">
              <template #header>
                <div class="card-header">
                  <el-icon><Code /></el-icon>
                  <span>代码生成</span>
                </div>
              </template>
              <p>根据功能描述生成高质量的代码</p>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="showcase-card">
              <template #header>
                <div class="card-header">
                  <el-icon><DataAnalysis /></el-icon>
                  <span>文本分析</span>
                </div>
              </template>
              <p>进行情感分析、主题分析、关键词提取等</p>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Magic, Delete, Document, Translation, Code, DataAnalysis, 
  Refresh, User, Robot, Loading, Promotion
} from '@element-plus/icons-vue'
import BackButton from '@/components/BackButton.vue'
import { 
  chatAi, 
  chatAiStream, 
  summarizeText, 
  summarizeTextStream,
  translateText, 
  translateTextStream,
  generateCode, 
  generateCodeStream,
  analyzeText,
  analyzeTextStream,
  getChatHistory,
  clearChatHistory
} from '@/api/ai'


export default {
  name: 'AiChat',
  components: {
    Magic, Delete, Document, Translation, Code, DataAnalysis,
    Refresh, User, Robot, Loading, Promotion,
    BackButton
  },
  setup() {

    // 响应式数据
    const isLoading = ref(false)
    const isProcessing = ref(false)
    const inputMessage = ref('')
    const currentSessionId = ref('')
    const messages = ref([])
    const chatSessions = ref([])

    // 对话框状态
    const summarizeDialogVisible = ref(false)
    const translateDialogVisible = ref(false)
    const codeGenDialogVisible = ref(false)
    const analyzeDialogVisible = ref(false)
    const featureDialogVisible = ref(false)

    // 表单数据
    const summarizeInput = ref('')
    const analyzeInput = ref('')
    const translateForm = reactive({
      text: '',
      targetLanguage: '英语'
    })
    const codeGenForm = reactive({
      description: '',
      language: 'Java'
    })

    const messagesContainer = ref()

    // 方法
    const generateSessionId = () => {
      return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    }

    const initChat = () => {
      if (!currentSessionId.value) {
        currentSessionId.value = generateSessionId()
        messages.value = []
        addSystemMessage('您好！我是AI智能助手，有什么可以帮助您的吗？')
      }
    }

    const addSystemMessage = (content) => {
      messages.value.push({
        id: Date.now().toString(),
        content,
        role: 'assistant',
        createdAt: new Date()
      })
    }

    const sendMessage = async () => {
      if (!inputMessage.value.trim() || isLoading.value) return

      const userMessage = inputMessage.value.trim()
      inputMessage.value = ''

      // 添加用户消息
      messages.value.push({
        id: Date.now().toString(),
        content: userMessage,
        role: 'user',
        createdAt: new Date()
      })

      scrollToBottom()

      try {
        // isLoading.value = true

        // 创建临时AI消息对象，用于实时更新流式内容
        const aiMessageId = Date.now().toString()
        const aiMessage = {
          id: aiMessageId,
          content: '', // 初始内容为空，后续通过流式更新
          role: 'assistant',
          createdAt: new Date()
        }
        messages.value.push(aiMessage)

        // 使用流式接口
        chatAiStream(
          {
            message: userMessage,
            sessionId: currentSessionId.value,
            history: messages.value.slice(0, -2) // 排除刚添加的用户消息和临时AI消息
          },
          (chunk) => {
            // 更新AI消息内容
            aiMessage.content += chunk
            // 强制更新视图
            messages.value = [...messages.value]
            scrollToBottom()
          },
          (error) => {
            console.error('流式请求错误:', error)
            ElMessage.error('AI回复失败，请稍后重试')
            // 移除临时AI消息
            const index = messages.value.findIndex(msg => msg.id === aiMessageId)
            if (index > -1) {
              messages.value.splice(index, 1)
            }
          },
          () => {
            // 流式结束
            // 更新会话历史
            updateChatSessions()
          }
        )

      } catch (error) {
        console.error('发送消息失败:', error)
        ElMessage.error('发送消息失败，请稍后重试')
      } finally {
        isLoading.value = false
        scrollToBottom()
      }
    }

    const updateChatSessions = () => {
      const existingSession = chatSessions.value.find(s => s.id === currentSessionId.value)
      if (existingSession) {
        existingSession.lastMessageTime = new Date()
        existingSession.title = messages.value.find(m => m.role === 'user')?.content?.substring(0, 20) + '...' || '新对话'
      } else {
        chatSessions.value.unshift({
          id: currentSessionId.value,
          title: messages.value.find(m => m.role === 'user')?.content?.substring(0, 20) + '...' || '新对话',
          lastMessageTime: new Date()
        })
      }
    }

    const switchSession = (sessionId) => {
      currentSessionId.value = sessionId
      loadChatHistory()
    }

    const loadChatHistory = async () => {
      if (!currentSessionId.value) return

      try {
        const response = await getChatHistory(currentSessionId.value)
        if (response.data.success) {
          messages.value = response.data.data || []
        }
      } catch (error) {
        console.error('加载聊天历史失败:', error)
      }
    }

    const clearChat = async () => {
      try {
        await ElMessageBox.confirm('确定要清空当前对话吗？', '确认清空', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        if (currentSessionId.value) {
          await clearChatHistory(currentSessionId.value)
        }
        
        messages.value = []
        addSystemMessage('对话已清空，有什么可以帮助您的吗？')
        ElMessage.success('对话已清空')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('清空对话失败:', error)
          ElMessage.error('清空对话失败')
        }
      }
    }

    const scrollToBottom = () => {
      nextTick(() => {
        if (messagesContainer.value) {
          messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
        }
      })
    }

    // AI功能处理
    const handleSummarize = () => {
      if (!summarizeInput.value.trim()) {
        ElMessage.warning('请输入需要总结的文本')
        return
      }

      try {
        isProcessing.value = true
        const textToSummarize = summarizeInput.value.trim() // 保存要总结的文本
        const userMessage = `📝 请求文本总结：\n\n${textToSummarize}`
        
        // 添加用户请求消息
        messages.value.push({
          id: Date.now().toString(),
          content: userMessage,
          role: 'user',
          createdAt: new Date()
        })
        
        // 创建临时AI消息对象，用于实时更新流式内容
        const aiMessageId = Date.now().toString()
        const aiMessage = {
          id: aiMessageId,
          content: '## 📝 文本总结结果\n\n', // 初始内容带标题
          role: 'assistant',
          createdAt: new Date()
        }
        messages.value.push(aiMessage)
        
        summarizeDialogVisible.value = false
        summarizeInput.value = '' // 清空输入框
        scrollToBottom()
        
        // 使用流式API，传入保存的文本
        summarizeTextStream(
          { text: textToSummarize },
          (chunk) => {
            // 更新AI消息内容
            aiMessage.content += chunk
            // 强制更新视图
            messages.value = [...messages.value]
            scrollToBottom()
          },
          (error) => {
            console.error('文本总结失败:', error)
            ElMessage.error('文本总结失败')
            // 移除临时AI消息
            const index = messages.value.findIndex(msg => msg.id === aiMessageId)
            if (index > -1) {
              messages.value.splice(index, 1)
            }
            isProcessing.value = false
          },
          () => {
            // 流式结束
            isProcessing.value = false
            // 更新会话历史
            updateChatSessions()
          }
        )
      } catch (error) {
        console.error('文本总结失败:', error)
        ElMessage.error('文本总结失败')
        isProcessing.value = false
      }
    }

    const handleTranslate = () => {
      if (!translateForm.text.trim()) {
        ElMessage.warning('请输入需要翻译的文本')
        return
      }

      try {
        isProcessing.value = true
        const userMessage = `🌐 请求文本翻译：\n\n原文：${translateForm.text}\n目标语言：${translateForm.targetLanguage}`
        
        // 添加用户请求消息
        messages.value.push({
          id: Date.now().toString(),
          content: userMessage,
          role: 'user',
          createdAt: new Date()
        })
        
        // 创建临时AI消息对象，用于实时更新流式内容
        const aiMessageId = Date.now().toString()
        const aiMessage = {
          id: aiMessageId,
          content: `## 🌐 翻译结果（${translateForm.targetLanguage}）\n\n`, // 初始内容带标题
          role: 'assistant',
          createdAt: new Date()
        }
        messages.value.push(aiMessage)
        
        translateDialogVisible.value = false
        const text = translateForm.text
        const targetLanguage = translateForm.targetLanguage
        translateForm.text = ''
        scrollToBottom()
        
        // 使用流式API
        translateTextStream(
          { text, targetLanguage },
          (chunk) => {
            // 更新AI消息内容
            aiMessage.content += chunk
            // 强制更新视图
            messages.value = [...messages.value]
            scrollToBottom()
          },
          (error) => {
            console.error('文本翻译失败:', error)
            ElMessage.error('文本翻译失败')
            // 移除临时AI消息
            const index = messages.value.findIndex(msg => msg.id === aiMessageId)
            if (index > -1) {
              messages.value.splice(index, 1)
            }
          },
          () => {
            // 流式结束
            isProcessing.value = false
            // 更新会话历史
            updateChatSessions()
          }
        )
      } catch (error) {
        console.error('文本翻译失败:', error)
        ElMessage.error('文本翻译失败')
        isProcessing.value = false
      }
    }

    const handleCodeGen = () => {
      if (!codeGenForm.description.trim()) {
        ElMessage.warning('请输入功能描述')
        return
      }

      try {
        isProcessing.value = true
        const userMessage = `💻 请求代码生成：\n\n功能描述：${codeGenForm.description}\n编程语言：${codeGenForm.language}`
        
        // 添加用户请求消息
        messages.value.push({
          id: Date.now().toString(),
          content: userMessage,
          role: 'user',
          createdAt: new Date()
        })
        
        // 创建临时AI消息对象，用于实时更新流式内容
        const aiMessageId = Date.now().toString()
        const aiMessage = {
          id: aiMessageId,
          content: `## 💻 生成的${codeGenForm.language}代码\n\n\`\`\`${codeGenForm.language.toLowerCase()}\n`, // 初始内容带标题和代码块开始
          role: 'assistant',
          createdAt: new Date()
        }
        messages.value.push(aiMessage)
        
        codeGenDialogVisible.value = false
        const description = codeGenForm.description
        const language = codeGenForm.language
        codeGenForm.description = ''
        scrollToBottom()
        
        // 使用流式API
        generateCodeStream(
          { description, language },
          (chunk) => {
            // 更新AI消息内容
            aiMessage.content += chunk
            // 强制更新视图
            messages.value = [...messages.value]
            scrollToBottom()
          },
          (error) => {
            console.error('代码生成失败:', error)
            ElMessage.error('代码生成失败')
            // 移除临时AI消息
            const index = messages.value.findIndex(msg => msg.id === aiMessageId)
            if (index > -1) {
              messages.value.splice(index, 1)
            }
          },
          () => {
            // 流式结束，添加代码块结束标记
            aiMessage.content += '\n```'
            // 强制更新视图
            messages.value = [...messages.value]
            scrollToBottom()
            isProcessing.value = false
            // 更新会话历史
            updateChatSessions()
          }
        )
      } catch (error) {
        console.error('代码生成失败:', error)
        ElMessage.error('代码生成失败')
        isProcessing.value = false
      }
    }

    const handleAnalyze = () => {
      if (!analyzeInput.value.trim()) {
        ElMessage.warning('请输入需要分析的文本')
        return
      }

      try {
        isProcessing.value = true
        const userMessage = `📊 请求文本分析：\n\n${analyzeInput.value}`
        const text = analyzeInput.value
        
        // 添加用户请求消息
        messages.value.push({
          id: Date.now().toString(),
          content: userMessage,
          role: 'user',
          createdAt: new Date()
        })
        
        // 创建临时AI消息对象，用于实时更新流式内容
        const aiMessageId = Date.now().toString()
        const aiMessage = {
          id: aiMessageId,
          content: '## 📊 文本分析结果\n\n', // 初始内容带标题
          role: 'assistant',
          createdAt: new Date()
        }
        messages.value.push(aiMessage)
        
        analyzeDialogVisible.value = false
        analyzeInput.value = ''
        scrollToBottom()
        
        // 使用流式API
        analyzeTextStream(
          { text },
          (chunk) => {
            // 更新AI消息内容
            aiMessage.content += chunk
            // 强制更新视图
            messages.value = [...messages.value]
            scrollToBottom()
          },
          (error) => {
            console.error('文本分析失败:', error)
            ElMessage.error('文本分析失败')
            // 移除临时AI消息
            const index = messages.value.findIndex(msg => msg.id === aiMessageId)
            if (index > -1) {
              messages.value.splice(index, 1)
            }
          },
          () => {
            // 流式结束
            isProcessing.value = false
            // 更新会话历史
            updateChatSessions()
          }
        )
      } catch (error) {
        console.error('文本分析失败:', error)
        ElMessage.error('文本分析失败')
        isProcessing.value = false
      }
    }

    // 对话框显示方法
    const showSummarizeDialog = () => {
      summarizeDialogVisible.value = true
    }

    const showTranslateDialog = () => {
      translateDialogVisible.value = true
    }

    const showCodeGenDialog = () => {
      codeGenDialogVisible.value = true
    }

    const showAnalyzeDialog = () => {
      analyzeDialogVisible.value = true
    }

    const showFeatureDialog = () => {
      featureDialogVisible.value = true
    }



    const formatTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }

    // 生命周期
    onMounted(() => {
      initChat()
    })

    return {
      isLoading,
      isProcessing,
      inputMessage,
      currentSessionId,
      messages,
      chatSessions,
      summarizeDialogVisible,
      translateDialogVisible,
      codeGenDialogVisible,
      analyzeDialogVisible,
      featureDialogVisible,
      summarizeText,
      analyzeText,
      translateForm,
      codeGenForm,
      messagesContainer,
      sendMessage,
      clearChat,
      loadChatHistory,
      switchSession,
      handleSummarize,
      handleTranslate,
      handleCodeGen,
      handleAnalyze,
      showSummarizeDialog,
      showTranslateDialog,
      showCodeGenDialog,
      showAnalyzeDialog,
      showFeatureDialog,
      formatTime
    }
  }
}
</script>

<style scoped>
.ai-chat {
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

.chat-sidebar {
  background: #f5f5f5;
  border-right: 1px solid #e6e6e6;
  padding: 20px;
}

.feature-card, .history-card {
  margin-bottom: 20px;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.feature-item:hover {
  background: #e6f7ff;
}

.feature-item .el-icon {
  font-size: 18px;
  color: #409eff;
}

.history-list {
  max-height: 300px;
  overflow-y: auto;
}

.history-item {
  padding: 10px;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.3s;
  margin-bottom: 5px;
}

.history-item:hover {
  background: #f0f0f0;
}

.history-item.active {
  background: #e6f7ff;
  border: 1px solid #409eff;
}

.session-title {
  font-size: 14px;
  color: #333;
  margin-bottom: 4px;
}

.session-time {
  font-size: 12px;
  color: #999;
}

.chat-main {
  padding: 0;
  background: #fafafa;
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px 20px 40px 20px;
  background: white;
  margin: 20px 20px 0 20px;
  border-radius: 8px 8px 0 0;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
  align-items: flex-start;
}

.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 10px;
  font-size: 18px;
}

.user-message .message-avatar {
  background: #409eff;
  color: white;
}

.ai-message .message-avatar {
  background: #67c23a;
  color: white;
}

.message-content {
  max-width: 70%;
  background: #f5f5f5;
  padding: 12px 16px;
  border-radius: 12px;
  position: relative;
}

.user-message .message-content {
  background: #409eff;
  color: white;
}

.message-text {
  line-height: 1.5;
  word-wrap: break-word;
}

/* Markdown样式 */
.message-text h1, .message-text h2, .message-text h3, 
.message-text h4, .message-text h5, .message-text h6 {
  margin: 10px 0 5px 0;
  font-weight: 600;
}

.message-text h1 { font-size: 1.5em; }
.message-text h2 { font-size: 1.3em; }
.message-text h3 { font-size: 1.1em; }

.message-text p {
  margin: 8px 0;
  line-height: 1.6;
}

::v-deep .github-markdown-body{
  padding: 0;
}

.message-text ul, .message-text ol {
  margin: 8px 0;
  padding-left: 20px;
}

.message-text li {
  margin: 4px 0;
}

.message-text blockquote {
  margin: 10px 0;
  padding: 10px 15px;
  border-left: 4px solid #409eff;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 0 4px 4px 0;
}

.message-text table {
  border-collapse: collapse;
  width: 100%;
  margin: 10px 0;
}

.message-text th, .message-text td {
  border: 1px solid #ddd;
  padding: 8px 12px;
  text-align: left;
}

.message-text th {
  background: #f5f5f5;
  font-weight: 600;
}

.message-text code {
  background: rgba(0, 0, 0, 0.1);
  padding: 2px 4px;
  border-radius: 3px;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
}

.message-text pre {
  background: #f8f8f8;
  border: 1px solid #e1e1e1;
  border-radius: 6px;
  padding: 12px;
  margin: 10px 0;
  overflow-x: auto;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
  line-height: 1.4;
}

.message-text pre code {
  background: none;
  padding: 0;
  border-radius: 0;
  font-size: inherit;
}

.user-message .message-text code {
  background: rgba(255, 255, 255, 0.2);
}

.user-message .message-text pre {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
}

.user-message .message-text blockquote {
  border-left-color: rgba(255, 255, 255, 0.5);
  background: rgba(255, 255, 255, 0.1);
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.user-message .message-time {
  color: rgba(255, 255, 255, 0.7);
}

.loading-icon {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.chat-input-fixed {
  position: sticky;
  bottom: 0;
  background: white;
  border-top: 1px solid #e6e6e6;
  z-index: 100;
}

.input-card {
  margin: 0;
  border-radius: 0;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
}

.input-card .el-card__body {
  padding: 20px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;
}

.input-tip {
  font-size: 12px;
  color: #999;
}

.feature-showcase {
  padding: 20px 0;
}

.showcase-card {
  margin-bottom: 20px;
}

.showcase-card .card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.showcase-card .el-icon {
  color: #409eff;
}

.el-dialog .el-form {
  padding: 0 20px;
}

.el-dialog .el-form-item {
  margin-bottom: 20px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .chat-sidebar {
    width: 250px !important;
  }
  
  .chat-main {
    height: calc(100vh - 60px);
  }
  
  .chat-messages {
    margin: 10px 10px 0 10px;
    padding: 15px 15px 30px 15px;
  }
  
  .input-card .el-card__body {
    padding: 15px;
  }
  
  .message-content {
    max-width: 85%;
  }
}

@media (max-width: 480px) {
  .chat-sidebar {
    display: none;
  }
  
  .page-header {
    padding: 0 10px;
  }
  
  .header-left h1 {
    font-size: 16px;
  }
  
  .chat-messages {
    margin: 5px 5px 0 5px;
    padding: 10px 10px 20px 10px;
  }
  
  .input-card .el-card__body {
    padding: 10px;
  }
  
  .message-content {
    max-width: 90%;
  }
  
  .input-actions {
    flex-direction: column;
    gap: 10px;
    align-items: stretch;
  }
  
  .input-tip {
    text-align: center;
  }
}
</style>
