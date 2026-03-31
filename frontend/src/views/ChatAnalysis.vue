<template>
  <div class="chat-analysis">
    <el-container>
      <!-- 头部导航 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>聊天记录分析</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="showUploadDialog">
            <el-icon><Upload /></el-icon>
            上传聊天记录
          </el-button>
        </div>
      </el-header>

      <el-container>
        <!-- 侧边栏 - 聊天记录列表 -->
        <el-aside width="300px" class="analysis-sidebar">
          <el-card class="records-card">
            <template #header>
              <div class="card-header">
                <span>聊天记录</span>
                <el-button size="small" @click="loadChatRecords">
                  <el-icon><Refresh /></el-icon>
                </el-button>
              </div>
            </template>
            
            <div class="records-list">
              <div 
                v-for="record in chatRecords" 
                :key="record.id"
                class="record-item"
                :class="{ active: selectedRecord?.id === record.id }"
                @click="selectRecord(record)"
              >
                <div class="record-title">{{ record.name }}</div>
                <div class="record-info">
                  <span class="target-person">{{ record.targetPerson }}</span>
                  <span class="chat-type">{{ record.chatType }}</span>
                </div>
                <div class="record-status">
                  <el-tag :type="getStatusType(record.status)" size="small">
                    {{ getStatusText(record.status) }}
                  </el-tag>
                </div>
              </div>
            </div>
          </el-card>
        </el-aside>

        <!-- 主内容区 -->
        <el-main class="analysis-main">
          <!-- 返回按钮 -->
          <BackButton />
          <div v-if="!selectedRecord && !isLoadingRecord" class="empty-state">
            <el-empty description="请选择一个聊天记录进行分析" />
          </div>
          
          <div v-else-if="isLoadingRecord" class="loading-state">
            <el-skeleton :rows="5" animated />
            <div style="text-align: center; margin-top: 20px;">
              <el-icon class="loading-icon"><Loading /></el-icon>
              <span>正在加载记录详情...</span>
            </div>
          </div>
          
          <div v-else class="analysis-content">
            <!-- 记录信息 -->
            <el-card class="info-card">
              <template #header>
                <span>记录信息</span>
                <div class="card-actions">
                  <el-button type="primary" @click="handleAnalyzeTone" :loading="isAnalyzing">
                    <el-icon><DataAnalysis /></el-icon>
                    分析语气
                  </el-button>
                  <el-button @click="startPractice" :disabled="!selectedRecord.toneAnalysis">
                    <el-icon><ChatDotRound /></el-icon>
                    开始练习
                  </el-button>
                </div>
              </template>
              
              <el-descriptions :column="2" border>
                <el-descriptions-item label="记录名称">{{ selectedRecord.name }}</el-descriptions-item>
                <el-descriptions-item label="目标人物">{{ selectedRecord.targetPerson }}</el-descriptions-item>
                <el-descriptions-item label="聊天类型">{{ selectedRecord.chatType }}</el-descriptions-item>
                <el-descriptions-item label="分析状态">
                  <el-tag :type="getStatusType(selectedRecord.status)">
                    {{ getStatusText(selectedRecord.status) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间" :span="2">
                  {{ formatTime(selectedRecord.createdAt) }}
                </el-descriptions-item>
              </el-descriptions>
            </el-card>

            <!-- 语气分析结果 -->
            <el-card v-if="selectedRecord.toneAnalysis" class="tone-analysis-card">
              <template #header>
                <span>语气分析结果</span>
              </template>
              
              <div class="tone-analysis">
                <el-row :gutter="20">
                  <el-col :span="12">
                    <div class="analysis-item">
                      <label>语气特征：</label>
                      <span>{{ selectedRecord.toneAnalysis.tone }}</span>
                    </div>
                    <div class="analysis-item">
                      <label>语言风格：</label>
                      <span>{{ selectedRecord.toneAnalysis.languageStyle }}</span>
                    </div>
                    <div class="analysis-item">
                      <label>回复习惯：</label>
                      <span>{{ selectedRecord.toneAnalysis.replyHabit }}</span>
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="analysis-item">
                      <label>置信度：</label>
                      <el-progress 
                        :percentage="Math.round(selectedRecord.toneAnalysis.confidence * 100)"
                        :color="getConfidenceColor(selectedRecord.toneAnalysis.confidence)"
                      />
                    </div>
                    <div class="analysis-item" v-if="selectedRecord.toneAnalysis.commonWords?.length">
                      <label>常用词汇：</label>
                      <div class="tags">
                        <el-tag v-for="word in selectedRecord.toneAnalysis.commonWords" :key="word" size="small">
                          {{ word }}
                        </el-tag>
                      </div>
                    </div>
                    <div class="analysis-item" v-if="selectedRecord.toneAnalysis.commonEmojis?.length">
                      <label>常用表情：</label>
                      <div class="emojis">
                        <span v-for="emoji in selectedRecord.toneAnalysis.commonEmojis" :key="emoji" class="emoji">
                          {{ emoji }}
                        </span>
                      </div>
                    </div>
                  </el-col>
                </el-row>
                
                <div class="detailed-analysis" v-if="selectedRecord.toneAnalysis.detailedAnalysis">
                  <h4>详细分析：</h4>
                  <div class="markdown-content" v-html="formatMessage(selectedRecord.toneAnalysis.detailedAnalysis)"></div>
                </div>
              </div>
            </el-card>

            <!-- 对话练习区域 -->
            <el-card v-if="showPractice" class="practice-card">
              <template #header>
                <span>对话练习</span>
                <el-button @click="showPractice = false">
                  <el-icon><Close /></el-icon>
                  关闭练习
                </el-button>
              </template>
              
              <div class="practice-content">
                <div class="practice-messages" ref="practiceMessagesContainer">
                  <div 
                    v-for="message in practiceMessages" 
                    :key="message.id"
                    class="practice-message"
                    :class="{ 'user-message': message.isUser, 'ai-message': !message.isUser }"
                  >
                    <div class="message-avatar">
                      <el-icon v-if="message.isUser"><User /></el-icon>
                      <el-icon v-else><Robot /></el-icon>
                    </div>
                    <div class="message-content">
                      <div class="message-text" v-html="formatMessage(message.content)"></div>
                      <div class="message-time">{{ formatTime(message.timestamp) }}</div>
                    </div>
                  </div>
                  
                  <!-- 加载中提示 -->
                  <div v-if="isGenerating" class="practice-message ai-message">
                    <div class="message-avatar">
                      <el-icon><Robot /></el-icon>
                    </div>
                    <div class="message-content">
                      <div class="message-text">
                        <el-icon class="loading-icon"><Loading /></el-icon>
                        {{ selectedRecord.targetPerson }}正在思考中...
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 练习输入区域 -->
                <div class="practice-input">
                  <el-input
                    v-model="practiceInput"
                    type="textarea"
                    :rows="3"
                    placeholder="输入你想说的话..."
                    @keydown.ctrl.enter="sendPracticeMessage"
                    :disabled="isGenerating"
                  />
                  <div class="input-actions">
                    <el-button 
                      type="primary" 
                      @click="sendPracticeMessage"
                      :loading="isGenerating"
                      :disabled="!practiceInput.trim()"
                    >
                      <el-icon><Promotion /></el-icon>
                      发送
                    </el-button>
                    <span class="input-tip">Ctrl+Enter 发送</span>
                  </div>
                </div>
              </div>
            </el-card>
          </div>
        </el-main>
      </el-container>
    </el-container>

    <!-- 上传对话框 -->
    <el-dialog
      v-model="uploadDialogVisible"
      title="上传聊天记录"
      width="600px"
    >
      <el-form :model="uploadForm" label-width="100px">
        <el-form-item label="记录名称" required>
          <el-input v-model="uploadForm.name" placeholder="请输入记录名称" />
        </el-form-item>
        <el-form-item label="目标人物" required>
          <el-input v-model="uploadForm.targetPerson" placeholder="请输入要分析的人物名称" />
        </el-form-item>
        <el-form-item label="聊天类型" required>
          <el-select v-model="uploadForm.chatType" placeholder="选择聊天类型">
            <el-option label="微信" value="wechat" />
            <el-option label="QQ" value="qq" />
          </el-select>
        </el-form-item>
        <el-form-item label="聊天记录" required>
          <el-input
            v-model="uploadForm.content"
            type="textarea"
            :rows="10"
            placeholder="请粘贴聊天记录内容..."
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="uploadDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="uploadChatRecordFn" :loading="isUploading">
          上传
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Upload, Refresh, DataAnalysis, ChatDotRound, Close,
  User, Robot, Loading, Promotion
} from '@element-plus/icons-vue'
import BackButton from '@/components/BackButton.vue'
import { 
  uploadChatRecord, 
  analyzeTone, 
  generateSimulatedReply,
  getChatRecords,
  getChatRecord,
  deleteChatRecord
} from '@/api/chatAnalysis'
import { marked } from 'marked'
import hljs from 'highlight.js'
import 'highlight.js/styles/github.css'

export default {
  name: 'ChatAnalysis',
  components: {
    Upload, Refresh, DataAnalysis, ChatDotRound, Close,
    User, Robot, Loading, Promotion,
    BackButton
  },
  setup() {
    // 配置marked
    marked.setOptions({
      highlight: function(code, lang) {
        if (lang && hljs.getLanguage(lang)) {
          try {
            return hljs.highlight(code, { language: lang }).value
          } catch (err) {
            console.error('代码高亮失败:', err)
          }
        }
        return hljs.highlightAuto(code).value
      },
      breaks: true,
      gfm: true
    })

    // 响应式数据
    const chatRecords = ref([])
    const selectedRecord = ref(null)
    const showPractice = ref(false)
    const practiceMessages = ref([])
    const practiceInput = ref('')
    const isAnalyzing = ref(false)
    const isGenerating = ref(false)
    const isUploading = ref(false)
    const isLoadingRecord = ref(false)
    const uploadDialogVisible = ref(false)
    
    const uploadForm = reactive({
      name: '',
      targetPerson: '',
      chatType: 'wechat',
      content: ''
    })

    const practiceMessagesContainer = ref()

    // 方法
    const loadChatRecords = async () => {
      try {
        const response = await getChatRecords()
        if (response.data.success) {
          chatRecords.value = response.data.data
        }
      } catch (error) {
        console.error('加载聊天记录失败:', error)
        ElMessage.error('加载聊天记录失败')
      }
    }

    const selectRecord = async (record) => {
      try {
        isLoadingRecord.value = true
        // 重新从服务器获取完整的记录数据，确保包含最新的分析结果
        const response = await getChatRecord(record.id)
        if (response.data.success) {
          selectedRecord.value = response.data.data
          showPractice.value = false
          practiceMessages.value = []
          
          console.log('选中记录:', selectedRecord.value)
          console.log('分析结果:', selectedRecord.value.toneAnalysis)
          
          // 如果记录有分析结果，显示提示
          if (selectedRecord.value.toneAnalysis) {
            console.log('记录已包含分析结果，可以直接开始练习')
          }
        } else {
          ElMessage.error('获取记录详情失败')
        }
      } catch (error) {
        console.error('获取记录详情失败:', error)
        ElMessage.error('获取记录详情失败')
        // 如果获取失败，仍然使用列表中的数据
        selectedRecord.value = record
        showPractice.value = false
        practiceMessages.value = []
      } finally {
        isLoadingRecord.value = false
      }
    }

    const uploadChatRecordFn = async () => {
      if (!uploadForm.name.trim() || !uploadForm.targetPerson.trim() || !uploadForm.content.trim()) {
        ElMessage.warning('请填写完整信息')
        return
      }

      try {
        isUploading.value = true
        const response = await uploadChatRecord(uploadForm)
        
        if (response.data.success) {
          ElMessage.success('上传成功')
          uploadDialogVisible.value = false
          resetUploadForm()
          loadChatRecords()
        } else {
          ElMessage.error(response.data.message || '上传失败')
        }
      } catch (error) {
        console.error('上传失败:', error)
        ElMessage.error('上传失败')
      } finally {
        isUploading.value = false
      }
    }

    const handleAnalyzeTone = async () => {
      if (!selectedRecord.value) return

      try {
        isAnalyzing.value = true
        const response = await analyzeTone(selectedRecord.value.id)
        
        if (response.data.success) {
          ElMessage.success('分析完成')
          // 更新选中的记录
          selectedRecord.value.toneAnalysis = response.data.data
          selectedRecord.value.status = 'COMPLETED'
          
          // 同时更新列表中的记录状态
          const recordIndex = chatRecords.value.findIndex(r => r.id === selectedRecord.value.id)
          if (recordIndex !== -1) {
            chatRecords.value[recordIndex].toneAnalysis = response.data.data
            chatRecords.value[recordIndex].status = 'COMPLETED'
          }
          
          console.log('分析完成，更新后的记录:', selectedRecord.value)
        } else {
          ElMessage.error(response.data.message || '分析失败')
        }
      } catch (error) {
        console.error('分析失败:', error)
        ElMessage.error('分析失败')
      } finally {
        isAnalyzing.value = false
      }
    }

    const startPractice = () => {
      if (!selectedRecord.value?.toneAnalysis) {
        ElMessage.warning('请先分析语气特征')
        return
      }
      
      showPractice.value = true
      practiceMessages.value = []
      practiceInput.value = ''
      

      // 添加欢迎消息
      practiceMessages.value.push({
        id: Date.now().toString(),
        content: `你好！我是${selectedRecord.value.targetPerson}，让我们开始对话练习吧！`,
        isUser: false,
        timestamp: new Date()
      })

      console.log('practiceMessages==',practiceMessages.value);
      

    }

    const sendPracticeMessage = async () => {
      if (!practiceInput.value.trim() || isGenerating.value) return

      const userMessage = practiceInput.value.trim()
      practiceInput.value = ''



      // 添加用户消息
      practiceMessages.value.push({
        id: Date.now().toString(),
        content: userMessage,
        isUser: true,
        timestamp: new Date()
      })

      scrollToBottom()

      try {
        isGenerating.value = true

        const response = await generateSimulatedReply({
          chatRecordId: selectedRecord.value.id,
          userMessage: userMessage
        })

        if (response.data.success) {
          const reply = response.data.data.reply
          practiceMessages.value.push({
            id: (Date.now() + 1).toString(),
            content: reply,
            isUser: false,
            timestamp: new Date()
          })
        } else {
          ElMessage.error(response.data.message || '生成回复失败')
        }
      } catch (error) {
        console.error('生成回复失败:', error)
        ElMessage.error('生成回复失败')
      } finally {
        isGenerating.value = false
        scrollToBottom()
      }
    }

    const showUploadDialog = () => {
      uploadDialogVisible.value = true
    }

    const resetUploadForm = () => {
      uploadForm.name = ''
      uploadForm.targetPerson = ''
      uploadForm.chatType = 'wechat'
      uploadForm.content = ''
    }

    const scrollToBottom = () => {
      nextTick(() => {
        if (practiceMessagesContainer.value) {
          practiceMessagesContainer.value.scrollTop = practiceMessagesContainer.value.scrollHeight
        }
      })
    }

    // 格式化方法
    const formatMessage = (content) => {
      try {
        if (!content) return ''
        
        // 预处理内容，处理转义字符和特殊格式
        let processedContent = preprocessMarkdown(content)
        
        // 使用 marked 解析
        return marked(processedContent)
      } catch (error) {
        console.error('Markdown渲染失败:', error)
        return content.replace(/\n/g, '<br>')
      }
    }
    
    // 预处理 Markdown 内容
    const preprocessMarkdown = (content) => {
      if (!content) return ''
      
      // 处理转义的换行符
      let processed = content.replace(/\\n/g, '\n')
      
      // 处理转义的反斜杠
      processed = processed.replace(/\\\\/g, '\\')
      
      // 处理中文引号，保持原样但添加样式类
      processed = processed.replace(/「([^」]+)」/g, '<span class="chinese-quote">「$1」</span>')
      
      // 处理方括号表情符号
      processed = processed.replace(/【([^】]+)】/g, (match, emoji) => {
        const emojiMap = {
          '捂脸': '🤭',
          '破涕为笑': '😂',
          '笑哭': '😂',
          '微笑': '😊',
          '点赞': '👍',
          '思考': '🤔',
          '惊讶': '😮',
          '无奈': '😅'
        }
        return emojiMap[emoji] || match
      })
      
      // 处理方括号表情符号（英文方括号）
      processed = processed.replace(/\[([^\]]+)\]/g, (match, emoji) => {
        const emojiMap = {
          '捂脸': '🤭',
          '破涕为笑': '😂',
          '笑哭': '😂',
          '微笑': '😊',
          '点赞': '👍',
          '思考': '🤔',
          '惊讶': '😮',
          '无奈': '😅'
        }
        return emojiMap[emoji] || match
      })
      
      // 处理箭头符号
      processed = processed.replace(/→/g, '<span class="arrow">→</span>')
      processed = processed.replace(/←/g, '<span class="arrow">←</span>')
      
      // 处理时间锚点（如：6点半/8点）
      processed = processed.replace(/(\d+点半?|\d+点)/g, '<span class="time-anchor">$1</span>')
      
      // 处理软化词
      processed = processed.replace(/(好像|不过|可能|似乎|大概)/g, '<span class="soft-word">$1</span>')
      
      // 处理矛盾修辞（既...又...）
      processed = processed.replace(/(既.*?又.*?)/g, '<span class="contradiction">$1</span>')
      
      // 处理特殊符号
      processed = processed.replace(/（/g, '(').replace(/）/g, ')')
      
      // 处理强调文本（用**包围的文本）
      processed = processed.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
      
      return processed
    }

    const formatTime = (date) => {
      if (!date) return ''
      const d = new Date(date)
      return d.toLocaleString('zh-CN')
    }

    const getStatusType = (status) => {
      switch (status) {
        case 'PENDING': return 'info'
        case 'ANALYZING': return 'warning'
        case 'COMPLETED': return 'success'
        case 'FAILED': return 'danger'
        default: return 'info'
      }
    }

    const getStatusText = (status) => {
      switch (status) {
        case 'PENDING': return '待分析'
        case 'ANALYZING': return '分析中'
        case 'COMPLETED': return '已完成'
        case 'FAILED': return '失败'
        default: return '未知'
      }
    }

    const getConfidenceColor = (confidence) => {
      if (confidence >= 0.8) return '#67c23a'
      if (confidence >= 0.6) return '#e6a23c'
      return '#f56c6c'
    }

    // 生命周期
    onMounted(() => {
      loadChatRecords()
    })

    return {
      chatRecords,
      selectedRecord,
      showPractice,
      practiceMessages,
      practiceInput,
      isAnalyzing,
      isGenerating,
      isUploading,
      isLoadingRecord,
      uploadDialogVisible,
      uploadForm,
      practiceMessagesContainer,
      loadChatRecords,
      selectRecord,
      uploadChatRecordFn,
      handleAnalyzeTone,
      startPractice,
      sendPracticeMessage,
      showUploadDialog,
      formatMessage,
      formatTime,
      getStatusType,
      getStatusText,
      getConfidenceColor
    }
  }
}
</script>

<style scoped>
.chat-analysis {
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

.analysis-sidebar {
  background: #f5f5f5;
  border-right: 1px solid #e6e6e6;
  padding: 20px;
}

.records-card {
  margin-bottom: 20px;
}

.records-list {
  max-height: 600px;
  overflow-y: auto;
}

.record-item {
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 10px;
  background: white;
  border: 1px solid #e6e6e6;
}

.record-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.record-item.active {
  border-color: #409eff;
  background: #e6f7ff;
}

.record-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.record-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.target-person {
  color: #409eff;
  font-weight: 500;
}

.chat-type {
  color: #666;
  font-size: 12px;
}

.analysis-main {
  padding: 20px;
  background: #fafafa;
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 400px;
}

.loading-state {
  padding: 20px;
  background: white;
  border-radius: 8px;
  margin: 20px 0;
}

.loading-state .loading-icon {
  animation: rotate 1s linear infinite;
  margin-right: 8px;
}

.analysis-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card, .tone-analysis-card, .practice-card {
  background: white;
}

.card-actions {
  display: flex;
  gap: 10px;
}

.tone-analysis {
  padding: 20px 0;
}

.analysis-item {
  margin-bottom: 20px;
}

.analysis-item label {
  display: block;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.emojis {
  display: flex;
  gap: 5px;
}

.emoji {
  font-size: 20px;
}

.detailed-analysis {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e6e6e6;
}

.detailed-analysis h4 {
  margin: 0 0 10px 0;
  color: #333;
}

/* Markdown 内容样式 */
.markdown-content {
  line-height: 1.6;
  color: #333;
}

.markdown-content h1,
.markdown-content h2,
.markdown-content h3,
.markdown-content h4,
.markdown-content h5,
.markdown-content h6 {
  margin: 16px 0 8px 0;
  color: #333;
  font-weight: 600;
}

.markdown-content h1 { font-size: 1.5em; }
.markdown-content h2 { font-size: 1.3em; }
.markdown-content h3 { font-size: 1.2em; }
.markdown-content h4 { font-size: 1.1em; }

.markdown-content p {
  margin: 8px 0;
}

.markdown-content ul,
.markdown-content ol {
  margin: 8px 0;
  padding-left: 20px;
}

.markdown-content li {
  margin: 4px 0;
}

.markdown-content blockquote {
  margin: 12px 0;
  padding: 8px 16px;
  background: #f5f5f5;
  border-left: 4px solid #409eff;
  color: #666;
}

.markdown-content code {
  background: #f5f5f5;
  padding: 2px 4px;
  border-radius: 3px;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
}

.markdown-content pre {
  background: #f8f8f8;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
  margin: 12px 0;
}

.markdown-content pre code {
  background: none;
  padding: 0;
}

.markdown-content table {
  border-collapse: collapse;
  width: 100%;
  margin: 12px 0;
}

.markdown-content th,
.markdown-content td {
  border: 1px solid #ddd;
  padding: 8px 12px;
  text-align: left;
}

.markdown-content th {
  background: #f5f5f5;
  font-weight: 600;
}

.markdown-content strong {
  font-weight: 600;
  color: #333;
}

.markdown-content em {
  font-style: italic;
  color: #666;
}

/* 特殊样式优化 */
.markdown-content hr {
  border: none;
  border-top: 2px solid #e6e6e6;
  margin: 20px 0;
}

.markdown-content .emoji {
  font-size: 1.2em;
  margin: 0 2px;
}

/* 性格分析特殊样式 */
.markdown-content h2:has-text("性格分析") {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 10px 15px;
  border-radius: 8px;
  margin: 20px 0 15px 0;
}

/* 评分星星样式 */
.markdown-content .stars {
  color: #ffc107;
  font-size: 1.1em;
}

/* 引用块特殊样式 */
.markdown-content blockquote {
  position: relative;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-left: 4px solid #667eea;
  border-radius: 0 8px 8px 0;
  padding: 15px 20px;
  margin: 15px 0;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.markdown-content blockquote::before {
  content: "💡";
  position: absolute;
  top: -5px;
  left: 10px;
  background: white;
  padding: 0 5px;
  font-size: 1.2em;
}

/* 列表项特殊样式 */
.markdown-content li {
  position: relative;
  padding-left: 5px;
}

.markdown-content ul li::marker {
  content: "✨ ";
}

.markdown-content ol li::marker {
  content: counter(list-item) "️⃣ ";
}

/* 代码块特殊样式 */
.markdown-content pre {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border: 1px solid #dee2e6;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

/* 表格特殊样式 */
.markdown-content table {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.markdown-content th {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

.markdown-content td {
  background: #f8f9fa;
}

.markdown-content tr:nth-child(even) td {
  background: #ffffff;
}

/* 特殊格式支持 */
.markdown-content .emoji-inline {
  font-size: 1.2em;
  margin: 0 2px;
}

.markdown-content .arrow {
  color: #409eff;
  font-weight: bold;
}

.markdown-content .highlight {
  background: linear-gradient(120deg, #a8edea 0%, #fed6e3 100%);
  padding: 2px 4px;
  border-radius: 3px;
  font-weight: 500;
}

.markdown-content .quote-text {
  color: #666;
  font-style: italic;
  border-left: 3px solid #409eff;
  padding-left: 10px;
  margin: 8px 0;
}

/* 中文引号样式 */
.markdown-content .chinese-quote {
  color: #409eff;
  font-weight: 500;
}

/* 时间锚点样式 */
.markdown-content .time-anchor {
  background: #e6f7ff;
  color: #1890ff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 0.9em;
  font-weight: 500;
}

/* 软化词样式 */
.markdown-content .soft-word {
  color: #8c8c8c;
  font-style: italic;
}

/* 矛盾修辞样式 */
.markdown-content .contradiction {
  background: linear-gradient(90deg, #ff6b6b 0%, #4ecdc4 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 600;
}

.practice-content {
  display: flex;
  flex-direction: column;
  height: 500px;
}

.practice-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.practice-message {
  display: flex;
  margin-bottom: 20px;
  align-items: flex-start;
}

.practice-message.user-message {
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
  background: white;
  padding: 12px 16px;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.user-message .message-content {
  background: #409eff;
  color: white;
}

.message-text {
  line-height: 1.5;
  word-wrap: break-word;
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

.practice-input {
  background: white;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e6e6e6;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .analysis-sidebar {
    width: 250px !important;
  }
  
  .analysis-main {
    padding: 10px;
  }
  
  .message-content {
    max-width: 85%;
  }
}

@media (max-width: 480px) {
  .analysis-sidebar {
    display: none;
  }
  
  .page-header {
    padding: 0 10px;
  }
  
  .header-left h1 {
    font-size: 16px;
  }
  
  .message-content {
    max-width: 90%;
  }
}
</style>
