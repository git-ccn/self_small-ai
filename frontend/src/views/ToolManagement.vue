<template>
  <div class="tool-management">
    <el-container>
      <!-- 头部导航 -->
      <el-header class="page-header">
        <div class="header-left">
          <h1>工具管理</h1>
        </div>
        <div class="header-right">
          <el-button type="primary" @click="clearAllTools">
            <el-icon><Delete /></el-icon>
            清空所有
          </el-button>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="page-main">
        <!-- 返回按钮 -->
        <BackButton />
        
        <!-- 工具卡片区域 -->
        <el-row :gutter="20" class="tools-row">
          <!-- JSON工具 -->
          <el-col :span="12">
            <el-card class="tool-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <el-icon class="tool-icon"><Document /></el-icon>
                  <span>JSON工具</span>
                </div>
              </template>
              
              <el-tabs v-model="activeJsonTab" class="tool-tabs">
                <!-- JSON格式化 -->
                <el-tab-pane label="JSON格式化" name="format">
                  <div class="tool-content">
                    <el-input
                      v-model="jsonInput"
                      type="textarea"
                      :rows="8"
                      placeholder="请输入JSON字符串..."
                      class="tool-input"
                    />
                    <div class="tool-actions">
                      <el-button type="primary" @click="formatJson" :loading="jsonLoading">
                        <el-icon><Magic /></el-icon>
                        格式化
                      </el-button>
                      <el-button @click="clearJsonInput">
                        <el-icon><Delete /></el-icon>
                        清空
                      </el-button>
                    </div>
                    <el-input
                      v-model="jsonOutput"
                      type="textarea"
                      :rows="8"
                      placeholder="格式化后的JSON..."
                      readonly
                      class="tool-output"
                    />
                  </div>
                </el-tab-pane>
                
                <!-- JSON压缩 -->
                <el-tab-pane label="JSON压缩" name="compress">
                  <div class="tool-content">
                    <el-input
                      v-model="jsonCompressInput"
                      type="textarea"
                      :rows="8"
                      placeholder="请输入JSON字符串..."
                      class="tool-input"
                    />
                    <div class="tool-actions">
                      <el-button type="primary" @click="compressJson" :loading="jsonLoading">
                        <el-icon><Minus /></el-icon>
                        压缩
                      </el-button>
                      <el-button @click="clearJsonCompressInput">
                        <el-icon><Delete /></el-icon>
                        清空
                      </el-button>
                    </div>
                    <el-input
                      v-model="jsonCompressOutput"
                      type="textarea"
                      :rows="8"
                      placeholder="压缩后的JSON..."
                      readonly
                      class="tool-output"
                    />
                  </div>
                </el-tab-pane>
                
                <!-- JSON生成器 -->
                <el-tab-pane label="JSON生成器" name="generator">
                  <div class="tool-content">
                    <el-input
                      v-model="jsonGeneratorInput"
                      type="textarea"
                      :rows="6"
                      placeholder="请输入字段名，每行一个，格式：字段名:类型，例如：name:string,age:number"
                      class="tool-input"
                    />
                    <div class="tool-actions">
                      <el-button type="primary" @click="generateJson" :loading="jsonLoading">
                        <el-icon><Plus /></el-icon>
                        生成JSON
                      </el-button>
                      <el-button @click="clearJsonGeneratorInput">
                        <el-icon><Delete /></el-icon>
                        清空
                      </el-button>
                    </div>
                    <el-input
                      v-model="jsonGeneratorOutput"
                      type="textarea"
                      :rows="8"
                      placeholder="生成的JSON数据..."
                      readonly
                      class="tool-output"
                    />
                  </div>
                </el-tab-pane>
              </el-tabs>
            </el-card>
          </el-col>
          
          <!-- 编码工具 -->
          <el-col :span="12">
            <el-card class="tool-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <el-icon class="tool-icon"><Key /></el-icon>
                  <span>编码工具</span>
                </div>
              </template>
              
              <el-tabs v-model="activeEncodeTab" class="tool-tabs">
                <!-- Base64编码 -->
                <el-tab-pane label="Base64编码" name="base64">
                  <div class="tool-content">
                    <el-input
                      v-model="base64Input"
                      type="textarea"
                      :rows="6"
                      placeholder="请输入要编码的文本..."
                      class="tool-input"
                    />
                    <div class="tool-actions">
                      <el-button type="primary" @click="encodeBase64" :loading="encodeLoading">
                        <el-icon><ArrowUp /></el-icon>
                        编码
                      </el-button>
                      <el-button @click="decodeBase64" :loading="encodeLoading">
                        <el-icon><ArrowDown /></el-icon>
                        解码
                      </el-button>
                      <el-button @click="clearBase64Input">
                        <el-icon><Delete /></el-icon>
                        清空
                      </el-button>
                    </div>
                    <el-input
                      v-model="base64Output"
                      type="textarea"
                      :rows="6"
                      placeholder="编码/解码结果..."
                      readonly
                      class="tool-output"
                    />
                  </div>
                </el-tab-pane>
                
                <!-- URL编码 -->
                <el-tab-pane label="URL编码" name="url">
                  <div class="tool-content">
                    <el-input
                      v-model="urlInput"
                      type="textarea"
                      :rows="6"
                      placeholder="请输入要编码的URL..."
                      class="tool-input"
                    />
                    <div class="tool-actions">
                      <el-button type="primary" @click="encodeUrl" :loading="encodeLoading">
                        <el-icon><ArrowUp /></el-icon>
                        编码
                      </el-button>
                      <el-button @click="decodeUrl" :loading="encodeLoading">
                        <el-icon><ArrowDown /></el-icon>
                        解码
                      </el-button>
                      <el-button @click="clearUrlInput">
                        <el-icon><Delete /></el-icon>
                        清空
                      </el-button>
                    </div>
                    <el-input
                      v-model="urlOutput"
                      type="textarea"
                      :rows="6"
                      placeholder="编码/解码结果..."
                      readonly
                      class="tool-output"
                    />
                  </div>
                </el-tab-pane>
              </el-tabs>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 其他工具 -->
        <el-row :gutter="20" class="tools-row">
          <!-- 时间戳工具 -->
          <el-col :span="12">
            <el-card class="tool-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <el-icon class="tool-icon"><Timer /></el-icon>
                  <span>时间戳工具</span>
                </div>
              </template>
              
              <div class="tool-content">
                <el-input
                  v-model="timestampInput"
                  placeholder="请输入时间戳或日期时间..."
                  class="tool-input"
                />
                <div class="tool-actions">
                  <el-button type="primary" @click="convertTimestamp" :loading="timestampLoading">
                    <el-icon><Refresh /></el-icon>
                    转换
                  </el-button>
                  <el-button @click="getCurrentTimestamp">
                    <el-icon><Timer /></el-icon>
                    当前时间戳
                  </el-button>
                  <el-button @click="clearTimestampInput">
                    <el-icon><Delete /></el-icon>
                    清空
                  </el-button>
                </div>
                <el-input
                  v-model="timestampOutput"
                  type="textarea"
                  :rows="4"
                  placeholder="转换结果..."
                  readonly
                  class="tool-output"
                />
              </div>
            </el-card>
          </el-col>
          
          <!-- 哈希工具 -->
          <el-col :span="12">
            <el-card class="tool-card" shadow="hover">
              <template #header>
                <div class="card-header">
                  <el-icon class="tool-icon"><Lock /></el-icon>
                  <span>哈希工具</span>
                </div>
              </template>
              
              <div class="tool-content">
                <el-input
                  v-model="hashInput"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入要计算哈希的文本..."
                  class="tool-input"
                />
                <div class="tool-actions">
                  <el-button type="primary" @click="calculateHash" :loading="hashLoading">
                    <el-icon><Key /></el-icon>
                    计算哈希
                  </el-button>
                  <el-button @click="clearHashInput">
                    <el-icon><Delete /></el-icon>
                    清空
                  </el-button>
                </div>
                <el-input
                  v-model="hashOutput"
                  type="textarea"
                  :rows="6"
                  placeholder="哈希计算结果..."
                  readonly
                  class="tool-output"
                />
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Delete, Document, Magic, Minus, Plus, Key, ArrowUp, ArrowDown,
  Timer, Refresh, Lock
} from '@element-plus/icons-vue'
import BackButton from '@/components/BackButton.vue'
import CryptoJS from 'crypto-js'

export default {
  name: 'ToolManagement',
  components: {
    Delete, Document, Magic, Minus, Plus, Key, ArrowUp, ArrowDown,
    Timer, Refresh, Lock,
    BackButton
  },
  setup() {
    // 响应式数据
    const activeJsonTab = ref('format')
    const activeEncodeTab = ref('base64')
    
    // JSON工具数据
    const jsonInput = ref('')
    const jsonOutput = ref('')
    const jsonCompressInput = ref('')
    const jsonCompressOutput = ref('')
    const jsonGeneratorInput = ref('')
    const jsonGeneratorOutput = ref('')
    const jsonLoading = ref(false)
    
    // 编码工具数据
    const base64Input = ref('')
    const base64Output = ref('')
    const urlInput = ref('')
    const urlOutput = ref('')
    const encodeLoading = ref(false)
    
    // 时间戳工具数据
    const timestampInput = ref('')
    const timestampOutput = ref('')
    const timestampLoading = ref(false)
    
    // 哈希工具数据
    const hashInput = ref('')
    const hashOutput = ref('')
    const hashLoading = ref(false)
    
    // JSON格式化
    const formatJson = () => {
      if (!jsonInput.value.trim()) {
        ElMessage.warning('请输入JSON字符串')
        return
      }
      
      jsonLoading.value = true
      try {
        const parsed = JSON.parse(jsonInput.value)
        jsonOutput.value = JSON.stringify(parsed, null, 2)
        ElMessage.success('JSON格式化成功')
      } catch (error) {
        ElMessage.error('JSON格式错误: ' + error.message)
        jsonOutput.value = ''
      } finally {
        jsonLoading.value = false
      }
    }
    
    // JSON压缩
    const compressJson = () => {
      if (!jsonCompressInput.value.trim()) {
        ElMessage.warning('请输入JSON字符串')
        return
      }
      
      jsonLoading.value = true
      try {
        const parsed = JSON.parse(jsonCompressInput.value)
        jsonCompressOutput.value = JSON.stringify(parsed)
        ElMessage.success('JSON压缩成功')
      } catch (error) {
        ElMessage.error('JSON格式错误: ' + error.message)
        jsonCompressOutput.value = ''
      } finally {
        jsonLoading.value = false
      }
    }
    
    // JSON生成器
    const generateJson = () => {
      if (!jsonGeneratorInput.value.trim()) {
        ElMessage.warning('请输入字段定义')
        return
      }
      
      jsonLoading.value = true
      try {
        const fields = jsonGeneratorInput.value.split('\n').filter(line => line.trim())
        const jsonObj = {}
        
        fields.forEach(field => {
          const [name, type] = field.split(':').map(s => s.trim())
          if (name && type) {
            switch (type.toLowerCase()) {
              case 'string':
                jsonObj[name] = `示例${name}`
                break
              case 'number':
                jsonObj[name] = Math.floor(Math.random() * 100)
                break
              case 'boolean':
                jsonObj[name] = Math.random() > 0.5
                break
              case 'array':
                jsonObj[name] = []
                break
              case 'object':
                jsonObj[name] = {}
                break
              default:
                jsonObj[name] = `示例${name}`
            }
          }
        })
        
        jsonGeneratorOutput.value = JSON.stringify(jsonObj, null, 2)
        ElMessage.success('JSON生成成功')
      } catch (error) {
        ElMessage.error('生成失败: ' + error.message)
        jsonGeneratorOutput.value = ''
      } finally {
        jsonLoading.value = false
      }
    }
    
    // Base64编码
    const encodeBase64 = () => {
      if (!base64Input.value.trim()) {
        ElMessage.warning('请输入要编码的文本')
        return
      }
      
      encodeLoading.value = true
      try {
        base64Output.value = btoa(unescape(encodeURIComponent(base64Input.value)))
        ElMessage.success('Base64编码成功')
      } catch (error) {
        ElMessage.error('编码失败: ' + error.message)
        base64Output.value = ''
      } finally {
        encodeLoading.value = false
      }
    }
    
    // Base64解码
    const decodeBase64 = () => {
      if (!base64Input.value.trim()) {
        ElMessage.warning('请输入要解码的Base64字符串')
        return
      }
      
      encodeLoading.value = true
      try {
        base64Output.value = decodeURIComponent(escape(atob(base64Input.value)))
        ElMessage.success('Base64解码成功')
      } catch (error) {
        ElMessage.error('解码失败: ' + error.message)
        base64Output.value = ''
      } finally {
        encodeLoading.value = false
      }
    }
    
    // URL编码
    const encodeUrl = () => {
      if (!urlInput.value.trim()) {
        ElMessage.warning('请输入要编码的URL')
        return
      }
      
      encodeLoading.value = true
      try {
        urlOutput.value = encodeURIComponent(urlInput.value)
        ElMessage.success('URL编码成功')
      } catch (error) {
        ElMessage.error('编码失败: ' + error.message)
        urlOutput.value = ''
      } finally {
        encodeLoading.value = false
      }
    }
    
    // URL解码
    const decodeUrl = () => {
      if (!urlInput.value.trim()) {
        ElMessage.warning('请输入要解码的URL')
        return
      }
      
      encodeLoading.value = true
      try {
        urlOutput.value = decodeURIComponent(urlInput.value)
        ElMessage.success('URL解码成功')
      } catch (error) {
        ElMessage.error('解码失败: ' + error.message)
        urlOutput.value = ''
      } finally {
        encodeLoading.value = false
      }
    }
    
    // 时间戳转换
    const convertTimestamp = () => {
      if (!timestampInput.value.trim()) {
        ElMessage.warning('请输入时间戳或日期时间')
        return
      }
      
      timestampLoading.value = true
      try {
        const input = timestampInput.value.trim()
        let result = ''
        
        // 判断是时间戳还是日期时间
        if (/^\d+$/.test(input)) {
          // 时间戳
          const timestamp = parseInt(input)
          const date = new Date(timestamp)
          result = `时间戳: ${timestamp}\n`
          result += `日期时间: ${date.toLocaleString()}\n`
          result += `ISO格式: ${date.toISOString()}\n`
          result += `UTC时间: ${date.toUTCString()}`
        } else {
          // 日期时间
          const date = new Date(input)
          if (isNaN(date.getTime())) {
            throw new Error('无效的日期时间格式')
          }
          result = `日期时间: ${date.toLocaleString()}\n`
          result += `时间戳: ${date.getTime()}\n`
          result += `ISO格式: ${date.toISOString()}\n`
          result += `UTC时间: ${date.toUTCString()}`
        }
        
        timestampOutput.value = result
        ElMessage.success('时间戳转换成功')
      } catch (error) {
        ElMessage.error('转换失败: ' + error.message)
        timestampOutput.value = ''
      } finally {
        timestampLoading.value = false
      }
    }
    
    // 获取当前时间戳
    const getCurrentTimestamp = () => {
      const now = new Date()
      timestampInput.value = now.getTime().toString()
      convertTimestamp()
    }
    
    // 计算哈希
    const calculateHash = () => {
      if (!hashInput.value.trim()) {
        ElMessage.warning('请输入要计算哈希的文本')
        return
      }
      
      hashLoading.value = true
      try {
        const text = hashInput.value
        let result = ''
        
        result += `MD5: ${CryptoJS.MD5(text).toString()}\n`
        result += `SHA1: ${CryptoJS.SHA1(text).toString()}\n`
        result += `SHA256: ${CryptoJS.SHA256(text).toString()}\n`
        result += `SHA512: ${CryptoJS.SHA512(text).toString()}`
        
        hashOutput.value = result
        ElMessage.success('哈希计算成功')
      } catch (error) {
        ElMessage.error('计算失败: ' + error.message)
        hashOutput.value = ''
      } finally {
        hashLoading.value = false
      }
    }
    
    // 清空函数
    const clearJsonInput = () => {
      jsonInput.value = ''
      jsonOutput.value = ''
    }
    
    const clearJsonCompressInput = () => {
      jsonCompressInput.value = ''
      jsonCompressOutput.value = ''
    }
    
    const clearJsonGeneratorInput = () => {
      jsonGeneratorInput.value = ''
      jsonGeneratorOutput.value = ''
    }
    
    const clearBase64Input = () => {
      base64Input.value = ''
      base64Output.value = ''
    }
    
    const clearUrlInput = () => {
      urlInput.value = ''
      urlOutput.value = ''
    }
    
    const clearTimestampInput = () => {
      timestampInput.value = ''
      timestampOutput.value = ''
    }
    
    const clearHashInput = () => {
      hashInput.value = ''
      hashOutput.value = ''
    }
    
    const clearAllTools = () => {
      clearJsonInput()
      clearJsonCompressInput()
      clearJsonGeneratorInput()
      clearBase64Input()
      clearUrlInput()
      clearTimestampInput()
      clearHashInput()
      ElMessage.success('已清空所有工具数据')
    }
    
    return {
      // 数据
      activeJsonTab,
      activeEncodeTab,
      jsonInput,
      jsonOutput,
      jsonCompressInput,
      jsonCompressOutput,
      jsonGeneratorInput,
      jsonGeneratorOutput,
      jsonLoading,
      base64Input,
      base64Output,
      urlInput,
      urlOutput,
      encodeLoading,
      timestampInput,
      timestampOutput,
      timestampLoading,
      hashInput,
      hashOutput,
      hashLoading,
      
      // 方法
      formatJson,
      compressJson,
      generateJson,
      encodeBase64,
      decodeBase64,
      encodeUrl,
      decodeUrl,
      convertTimestamp,
      getCurrentTimestamp,
      calculateHash,
      clearJsonInput,
      clearJsonCompressInput,
      clearJsonGeneratorInput,
      clearBase64Input,
      clearUrlInput,
      clearTimestampInput,
      clearHashInput,
      clearAllTools
    }
  }
}
</script>

<style scoped>
.tool-management {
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
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-left h1 {
  color: #333;
  font-size: 20px;
  margin: 0;
}

.page-main {
  padding: 20px;
  background: #f5f5f5;
}

.tools-row {
  margin-bottom: 20px;
}

.tool-card {
  border-radius: 8px;
  border: 1px solid #e6e6e6;
}

.tool-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #333;
}

.tool-icon {
  margin-right: 8px;
  font-size: 18px;
  color: #409eff;
}

.tool-tabs {
  margin-top: 10px;
}

.tool-content {
  padding: 10px 0;
}

.tool-input {
  margin-bottom: 15px;
}

.tool-output {
  margin-top: 15px;
}

.tool-actions {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.tool-actions .el-button {
  border-radius: 6px;
}

.tool-actions .el-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .tools-row .el-col {
    margin-bottom: 20px;
  }
  
  .tool-actions {
    flex-direction: column;
  }
  
  .tool-actions .el-button {
    width: 100%;
  }
}
</style>
