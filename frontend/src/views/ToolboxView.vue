<template>
  <div class="toolbox-view">
    <div v-if="!isLoggedIn" class="login-banner">
      <el-alert
        title="未登录状态下可体验下载，上传请先登录管理员账号"
        type="info"
        show-icon
        :closable="false"
      />
      <el-button type="primary" link @click="handleLogin">去登录</el-button>
    </div>

    <!-- Main Content -->
    <div class="toolbox-content">
      <div class="header">
        <h2>🧰 我的工具箱</h2>
        <p>实用工具集合，提升效率。</p>
      </div>

      <el-tabs v-model="activeTab" class="tool-tabs">
        <el-tab-pane label="文件分享" name="share">
          <div class="tool-panel">
            <el-row :gutter="20">
              <!-- Upload Section -->
              <el-col :span="12">
                <el-card class="tool-card">
                  <template #header>
                    <div class="card-header">
                      <span>📤 上传文件</span>
                    </div>
                  </template>
                  
                  <el-upload
                    class="upload-area"
                    drag
                    action="#"
                    :auto-upload="false"
                    :on-change="handleFileChange"
                    :limit="1"
                    v-model:file-list="fileList"
                  >
                    <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                    <div class="el-upload__text">
                      拖拽文件到此处或 <em>点击上传</em>
                    </div>
                  </el-upload>

                  <div class="settings-form" v-if="fileList.length > 0">
                    <el-form label-position="top">
                      <el-form-item label="有效期">
                        <el-select v-model="uploadForm.hours" placeholder="选择有效期">
                          <el-option label="1小时" :value="1" />
                          <el-option label="24小时" :value="24" />
                          <el-option label="7天" :value="168" />
                        </el-select>
                      </el-form-item>
                      <el-form-item label="下载次数限制">
                        <el-select v-model="uploadForm.limit" placeholder="选择限制">
                          <el-option label="不限" :value="-1" />
                          <el-option label="1次" :value="1" />
                          <el-option label="5次" :value="5" />
                          <el-option label="10次" :value="10" />
                        </el-select>
                      </el-form-item>
                      <el-button type="primary" @click="submitUpload" :loading="uploading" class="full-width">
                        生成分享码
                      </el-button>
                    </el-form>
                  </div>

                  <!-- Result -->
                  <div v-if="uploadResult" class="result-box">
                    <el-alert title="生成成功" type="success" :closable="false" show-icon />
                    <div class="code-display">
                      <span class="label">提取码：</span>
                      <span class="code">{{ uploadResult.code }}</span>
                    </div>
                    <div class="link-display">
                      <el-input v-model="shareLink" readonly>
                        <template #append>
                          <el-button @click="copyLink">复制</el-button>
                        </template>
                      </el-input>
                    </div>
                  </div>
                </el-card>
              </el-col>

              <!-- Download Section -->
              <el-col :span="12">
                <el-card class="tool-card">
                  <template #header>
                    <div class="card-header">
                      <span>📥 提取文件</span>
                    </div>
                  </template>
                  
                  <div class="download-form">
                    <p>请输入6位提取码：</p>
                    <div class="code-input-container">
                      <el-input 
                        v-model="downloadCode" 
                        maxlength="6" 
                        placeholder="XXXXXX"
                        class="code-input"
                        @input="downloadCode = downloadCode.toUpperCase()"
                      >
                        <template #prefix>
                          <el-icon><Key /></el-icon>
                        </template>
                      </el-input>
                    </div>
                    
                    <el-button type="success" @click="fetchFileInfo" :loading="checking" class="full-width mt-4">
                      查看文件
                    </el-button>

                    <!-- File Info Preview -->
                    <div v-if="fileInfo" class="file-info-card">
                      <div class="file-icon">📄</div>
                      <div class="file-details">
                        <div class="filename">{{ fileInfo.fileName }}</div>
                        <div class="meta">
                          <span>过期时间: {{ formatDate(fileInfo.expiresAt) }}</span>
                          <span v-if="fileInfo.downloadLimit !== -1">
                            剩余次数: {{ fileInfo.downloadLimit - fileInfo.downloadCount }}
                          </span>
                        </div>
                      </div>
                      <el-button type="primary" @click="downloadFile">下载</el-button>
                    </div>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="文档转换" name="convert">
          <div class="convert-panel">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-card class="tool-card">
                  <template #header>
                    <div class="card-header">
                      <span>📝 文档输入</span>
                    </div>
                  </template>
                  <el-form label-position="top" class="convert-form">
                    <el-form-item label="文件名">
                      <el-input v-model="convertForm.filename" placeholder="输出文件名，不带后缀" />
                    </el-form-item>
                    <el-form-item label="内容类型">
                      <el-radio-group v-model="convertForm.format">
                        <el-radio label="markdown">Markdown</el-radio>
                        <el-radio label="plain">纯文本</el-radio>
                      </el-radio-group>
                    </el-form-item>
                    <el-form-item label="内容">
                      <el-input
                        v-model="convertForm.content"
                        type="textarea"
                        :rows="12"
                        placeholder="粘贴 Markdown 或纯文本，支持中文"
                      />
                    </el-form-item>
                    <div class="convert-actions">
                      <el-button type="primary" @click="downloadPdf">导出 PDF</el-button>
                      <el-button @click="downloadTxt">导出 TXT</el-button>
                    </div>
                  </el-form>
                </el-card>
              </el-col>

              <el-col :span="12">
                <el-card class="tool-card">
                  <template #header>
                    <div class="card-header">
                      <span>👀 预览</span>
                    </div>
                  </template>
                  <div class="preview markdown-body" v-html="previewHtml"></div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { UploadFilled, Key } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { store } from '@/store'
import { jsPDF } from 'jspdf'
import { marked } from 'marked'

// State
const activeTab = ref('share')
const fileList = ref([])
const uploading = ref(false)
const checking = ref(false)
const uploadForm = ref({
  hours: 24,
  limit: -1
})
const uploadResult = ref(null)

const downloadCode = ref('')
const fileInfo = ref(null)
const route = useRoute()

const isLoggedIn = computed(() => !!store.user)
const convertForm = ref({
  content: '',
  filename: '文档',
  format: 'markdown'
})

const previewHtml = computed(() => {
  if (!convertForm.value.content) return '<p style="color:#999">输入内容后可实时预览</p>'
  return convertForm.value.format === 'markdown'
    ? marked.parse(convertForm.value.content)
    : convertForm.value.content.replace(/\n/g, '<br/>')
})

// Computed
const shareLink = computed(() => {
  if (!uploadResult.value) return ''
  // 拼出完整下载链接，便于分享
  const downloadUrl = uploadResult.value.downloadUrl || `/api/toolbox/download/${uploadResult.value.code}`
  return `${window.location.origin}${downloadUrl}`
})

// Methods
const handleLogin = () => {
  ElMessage.info('请点击右上角“登录”按钮先登录管理员账户')
}

const handleFileChange = (file) => {
  fileList.value = [file]
  uploadResult.value = null
}

const submitUpload = async () => {
  if (fileList.value.length === 0) return
  
  uploading.value = true
  const formData = new FormData()
  formData.append('file', fileList.value[0].raw)
  formData.append('hours', uploadForm.value.hours)
  formData.append('limit', uploadForm.value.limit)

  try {
    const res = await request.post('/toolbox/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    uploadResult.value = res
    fileList.value = [] // Clear file
    ElMessage.success('文件上传成功！')
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

const copyLink = () => {
  const text = `下载链接：${shareLink.value} 提取码：${uploadResult.value.code}`
  navigator.clipboard.writeText(text)
  ElMessage.success('下载信息已复制')
}

const fetchFileInfo = async () => {
  if (downloadCode.value.length !== 6) {
    ElMessage.warning('请输入6位提取码')
    return
  }
  
  checking.value = true
  try {
    const res = await request.get(`/toolbox/info/${downloadCode.value}`)
    fileInfo.value = res
  } catch (error) {
    ElMessage.error('提取码无效或文件已过期')
    fileInfo.value = null
  } finally {
    checking.value = false
  }
}

const downloadFile = () => {
  if (!downloadCode.value) return
  const downloadUrl = fileInfo.value?.downloadUrl || `/api/toolbox/download/${downloadCode.value}`
  window.open(downloadUrl, '_blank')
}

const formatDate = (dateStr) => {
  return new Date(dateStr).toLocaleString()
}

// 文档转换
const getPlainTextFromContent = () => {
  if (convertForm.value.format === 'markdown') {
    const tmp = document.createElement('div')
    tmp.innerHTML = marked.parse(convertForm.value.content || '')
    return tmp.textContent || ''
  }
  return convertForm.value.content || ''
}

const downloadTxt = () => {
  const text = getPlainTextFromContent()
  const blob = new Blob([text], { type: 'text/plain;charset=utf-8' })
  const link = document.createElement('a')
  link.href = URL.createObjectURL(blob)
  link.download = `${convertForm.value.filename || 'document'}.txt`
  link.click()
  URL.revokeObjectURL(link.href)
}

const downloadPdf = () => {
  const doc = new jsPDF({ unit: 'pt', format: 'a4' })
  const margin = 40
  const pageWidth = doc.internal.pageSize.getWidth() - margin * 2
  const text = getPlainTextFromContent() || '（空内容）'
  const lines = doc.splitTextToSize(text, pageWidth)
  doc.text(lines, margin, margin + 20)
  doc.save(`${convertForm.value.filename || 'document'}.pdf`)
}

onMounted(() => {
  const codeFromQuery = route.query.code
  if (codeFromQuery) {
    downloadCode.value = String(codeFromQuery).toUpperCase()
    fetchFileInfo()
  }
})
</script>

<style scoped>
.toolbox-view {
  padding: 1rem;
  max-width: 1200px;
  margin: 0 auto;
}

.login-banner {
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.header {
  margin-bottom: 2rem;
}

.tool-card {
  min-height: 400px;
}

.upload-area {
  margin-bottom: 1.5rem;
}

.full-width {
  width: 100%;
}

.mt-4 {
  margin-top: 1rem;
}

.result-box {
  margin-top: 1.5rem;
  padding: 1rem;
  background: #f0f9eb;
  border-radius: 8px;
  border: 1px solid #e1f3d8;
}

.code-display {
  margin: 1rem 0;
  font-size: 1.2rem;
  text-align: center;
}

.code {
  font-weight: bold;
  color: #67c23a;
  font-family: monospace;
  font-size: 1.5rem;
  letter-spacing: 4px;
}

.code-input :deep(.el-input__inner) {
  text-align: center;
  font-size: 1.5rem;
  letter-spacing: 4px;
  font-family: monospace;
}

.file-info-card {
  margin-top: 1.5rem;
  padding: 1rem;
  border: 1px solid #eee;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 1rem;
}

.file-icon {
  font-size: 2rem;
}

.file-details {
  flex: 1;
  text-align: left;
}

.filename {
  font-weight: bold;
  margin-bottom: 0.5rem;
}

.meta {
  font-size: 0.8rem;
  color: #999;
  display: flex;
  flex-direction: column;
}

.convert-panel {
  margin-top: 1rem;
}

.convert-form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.convert-actions {
  display: flex;
  gap: 0.5rem;
}

.preview {
  min-height: 300px;
  max-height: 480px;
  overflow: auto;
  padding: 1rem;
  border: 1px dashed #e4e7ed;
  border-radius: 8px;
  background: #fafafa;
}
</style>
