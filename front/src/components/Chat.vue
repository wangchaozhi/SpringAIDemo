<template>
  <div class="chat-container">
    <!-- 系统提示词设置区域 -->
    <div class="settings-panel" v-if="showSettings">
      <div class="settings-header">
        <h3>系统提示词设置</h3>
        <button @click="toggleSettings" class="close-btn">×</button>
      </div>
      <textarea
        v-model="systemPrompt"
        class="system-prompt-input"
        placeholder="输入系统提示词..."
        rows="6"
      ></textarea>
      <div class="settings-actions">
        <button @click="saveSystemPrompt" class="save-btn">保存</button>
        <button @click="loadDefaultPrompt" class="reset-btn">重置为默认</button>
      </div>
    </div>

    <!-- 主聊天区域 -->
    <div class="chat-main">
      <!-- 顶部工具栏 -->
      <div class="chat-header">
        <h1>Spring AI 聊天助手</h1>
        <button @click="toggleSettings" class="settings-btn" title="设置系统提示词">
          ⚙️
        </button>
        <button @click="clearChat" class="clear-btn" title="清空聊天">🗑️</button>
      </div>

      <!-- 消息列表 -->
      <div class="messages-container" ref="messagesContainer">
        <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message', message.role]"
        >
          <div class="message-avatar">
            <span v-if="message.role === 'user'">👤</span>
            <span v-else>🤖</span>
          </div>
          <div class="message-content">
            <div class="message-text">
              <MdPreview 
                v-if="message.role === 'assistant' && message.content"
                :id="`preview-${index}`"
                :modelValue="message.content"
                previewTheme="default"
                :noMermaid="false"
                :noHighlight="false"
              />
              <div v-else-if="message.role === 'user'" class="user-message-text">
                {{ message.content }}
              </div>
            </div>
            <div class="message-time">{{ formatTime(message.timestamp) }}</div>
          </div>
        </div>
        <div v-if="isLoading" class="message assistant">
          <div class="message-avatar">🤖</div>
          <div class="message-content">
            <div class="message-text typing-indicator">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-container">
        <textarea
          v-model="inputMessage"
          @keydown.enter.exact.prevent="sendMessage"
          @keydown.shift.enter.exact="inputMessage += '\n'"
          class="message-input"
          placeholder="输入消息... (Enter发送, Shift+Enter换行)"
          rows="3"
          :disabled="isLoading"
        ></textarea>
        <button
          @click="sendMessage"
          class="send-btn"
          :disabled="!inputMessage.trim() || isLoading"
        >
          {{ isLoading ? '发送中...' : '发送' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, watch, onUnmounted } from 'vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'

// 响应式数据
const messages = ref([])
const inputMessage = ref('')
const isLoading = ref(false)
const showSettings = ref(false)
const systemPrompt = ref('')
const messagesContainer = ref(null)
const eventSource = ref(null)

// 获取默认系统提示词
const loadDefaultPrompt = async () => {
  try {
    const response = await fetch('/api/chat/prompt')
    const data = await response.json()
    systemPrompt.value = data.systemPrompt || ''
  } catch (error) {
    console.error('加载默认提示词失败:', error)
  }
}

// 保存系统提示词
const saveSystemPrompt = async () => {
  try {
    const response = await fetch('/api/chat/prompt', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ systemPrompt: systemPrompt.value })
    })
    const data = await response.json()
    if (data.message) {
      alert(data.message)
    }
  } catch (error) {
    console.error('保存提示词失败:', error)
    alert('保存失败: ' + error.message)
  }
}

// 切换设置面板
const toggleSettings = () => {
  showSettings.value = !showSettings.value
  if (showSettings.value) {
    loadDefaultPrompt()
  }
}

// 清空聊天
const clearChat = () => {
  if (confirm('确定要清空所有聊天记录吗？')) {
    messages.value = []
  }
}

// 发送消息
const sendMessage = async () => {
  if (!inputMessage.value.trim() || isLoading.value) {
    return
  }

  const userMessage = inputMessage.value.trim()
  inputMessage.value = ''

  // 添加用户消息
  messages.value.push({
    role: 'user',
    content: userMessage,
    timestamp: new Date()
  })

  // 添加空的助手消息占位符
  const assistantMessageIndex = messages.value.length
  messages.value.push({
    role: 'assistant',
    content: '',
    timestamp: new Date()
  })

  isLoading.value = true
  scrollToBottom()

  // 关闭之前的连接
  if (eventSource.value) {
    eventSource.value.close()
  }

  // 构建请求 URL
  const url = new URL('/api/chat/stream', window.location.origin)
  url.searchParams.append('message', userMessage)
  if (systemPrompt.value && systemPrompt.value.trim()) {
    url.searchParams.append('systemPrompt', systemPrompt.value.trim())
  }

  // 创建 SSE 连接
  eventSource.value = new EventSource(url.toString())

  eventSource.value.addEventListener('message', (event) => {
    if (event.data === '[DONE]') {
      isLoading.value = false
      eventSource.value.close()
      eventSource.value = null
      return
    }
    
    // 追加内容到助手消息
    messages.value[assistantMessageIndex].content += event.data
    scrollToBottom()
  })

  eventSource.value.addEventListener('error', (event) => {
    console.error('SSE 错误:', event)
    messages.value[assistantMessageIndex].content += '\n\n❌ 发生错误，请重试。'
    isLoading.value = false
    if (eventSource.value) {
      eventSource.value.close()
      eventSource.value = null
    }
  })

  eventSource.value.addEventListener('done', () => {
    isLoading.value = false
    if (eventSource.value) {
      eventSource.value.close()
      eventSource.value = null
    }
  })
}

// 格式化时间
const formatTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 监听消息变化，自动滚动
watch(messages, () => {
  scrollToBottom()
}, { deep: true })

// 组件挂载时加载默认提示词
onMounted(() => {
  loadDefaultPrompt()
})

// 组件卸载时关闭连接
onUnmounted(() => {
  if (eventSource.value) {
    eventSource.value.close()
  }
})
</script>

<style scoped>
.chat-container {
  width: 100%;
  max-width: 1200px;
  height: 90vh;
  max-height: 800px;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  position: relative;
}

.settings-panel {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.98);
  z-index: 100;
  padding: 20px;
  display: flex;
  flex-direction: column;
  border-radius: 20px;
}

.settings-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.settings-header h3 {
  margin: 0;
  color: #333;
}

.close-btn {
  background: none;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #666;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.2s;
}

.close-btn:hover {
  background: #f0f0f0;
  color: #333;
}

.system-prompt-input {
  flex: 1;
  padding: 12px;
  border: 2px solid #e0e0e0;
  border-radius: 8px;
  font-size: 14px;
  font-family: inherit;
  resize: none;
  margin-bottom: 15px;
  transition: border-color 0.2s;
}

.system-prompt-input:focus {
  outline: none;
  border-color: #667eea;
}

.settings-actions {
  display: flex;
  gap: 10px;
}

.save-btn,
.reset-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
}

.save-btn {
  background: #667eea;
  color: white;
  flex: 1;
}

.save-btn:hover {
  background: #5568d3;
}

.reset-btn {
  background: #f0f0f0;
  color: #333;
  flex: 1;
}

.reset-btn:hover {
  background: #e0e0e0;
}

.chat-main {
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.chat-header {
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.chat-header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.settings-btn,
.clear-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 8px 12px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 18px;
  transition: all 0.2s;
  margin-left: 10px;
}

.settings-btn:hover,
.clear-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.messages-container::-webkit-scrollbar {
  width: 8px;
}

.messages-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.messages-container::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 4px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: #555;
}

.message {
  display: flex;
  gap: 12px;
  animation: fadeIn 0.3s ease-in;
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

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.message.user .message-avatar {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.message-content {
  flex: 1;
  max-width: 70%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message.user .message-content {
  align-items: flex-end;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  background: #f0f0f0;
  word-wrap: break-word;
  line-height: 1.6;
  min-width: 0;
}

.message.user .message-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.user-message-text {
  white-space: pre-wrap;
  word-wrap: break-word;
}

/* md-editor-v3 预览样式覆盖 */
.message-text :deep(.md-editor-preview) {
  background: transparent;
  padding: 0;
}

.message-text :deep(.md-editor-preview-wrapper) {
  background: transparent;
}

.message-text :deep(.md-editor-preview-wrapper .md-editor-preview) {
  color: inherit;
}

/* 助手消息的预览样式 */
.message.assistant .message-text :deep(.md-editor-preview) {
  color: #333;
}

.message.assistant .message-text :deep(.md-editor-preview h1),
.message.assistant .message-text :deep(.md-editor-preview h2),
.message.assistant .message-text :deep(.md-editor-preview h3),
.message.assistant .message-text :deep(.md-editor-preview h4),
.message.assistant .message-text :deep(.md-editor-preview h5),
.message.assistant .message-text :deep(.md-editor-preview h6) {
  color: #333;
  margin-top: 16px;
  margin-bottom: 8px;
}

.message.assistant .message-text :deep(.md-editor-preview p) {
  margin: 8px 0;
}

.message.assistant .message-text :deep(.md-editor-preview code) {
  background: rgba(0, 0, 0, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
}

.message.assistant .message-text :deep(.md-editor-preview pre) {
  background: #282c34;
  color: #abb2bf;
  padding: 16px;
  border-radius: 8px;
  overflow-x: auto;
  margin: 12px 0;
}

.message.assistant .message-text :deep(.md-editor-preview pre code) {
  background: none;
  padding: 0;
  color: inherit;
}

.message.assistant .message-text :deep(.md-editor-preview blockquote) {
  border-left: 4px solid #667eea;
  padding-left: 16px;
  margin: 12px 0;
  color: #666;
  font-style: italic;
}

.message.assistant .message-text :deep(.md-editor-preview table) {
  width: 100%;
  border-collapse: collapse;
  margin: 12px 0;
}

.message.assistant .message-text :deep(.md-editor-preview th),
.message.assistant .message-text :deep(.md-editor-preview td) {
  border: 1px solid #e0e0e0;
  padding: 8px 12px;
  text-align: left;
}

.message.assistant .message-text :deep(.md-editor-preview th) {
  background: #f5f5f5;
  font-weight: 600;
}

.message.assistant .message-text :deep(.md-editor-preview a) {
  color: #667eea;
  text-decoration: none;
}

.message.assistant .message-text :deep(.md-editor-preview a:hover) {
  text-decoration: underline;
}

.message-time {
  font-size: 12px;
  color: #999;
  padding: 0 4px;
}

.message.user .message-time {
  text-align: right;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #999;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.7;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.input-container {
  padding: 20px;
  background: #f8f9fa;
  border-top: 1px solid #e0e0e0;
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.message-input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  font-size: 14px;
  font-family: inherit;
  resize: none;
  transition: border-color 0.2s;
  background: white;
}

.message-input:focus {
  outline: none;
  border-color: #667eea;
}

.message-input:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}

.send-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.2s;
  white-space: nowrap;
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

@media (max-width: 768px) {
  .chat-container {
    height: 100vh;
    max-height: 100vh;
    border-radius: 0;
  }

  .chat-header h1 {
    font-size: 18px;
  }

  .message-content {
    max-width: 85%;
  }

  .input-container {
    padding: 15px;
  }
}
</style>