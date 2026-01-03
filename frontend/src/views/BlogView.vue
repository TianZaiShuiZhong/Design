<template>
  <div class="blog-view">
    <div class="header">
      <h1>📝 博客文章</h1>
      <el-button type="primary" @click="createPost">写文章</el-button>
    </div>

    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="posts.length === 0" class="empty">
      <el-empty description="暂无文章" />
    </div>

    <div v-else class="post-list">
      <el-card v-for="post in posts" :key="post.id" class="post-card" shadow="hover">
        <template #header>
          <div class="post-header">
            <span class="post-title">{{ post.title }}</span>
            <el-tag size="small">{{ formatDate(post.createdAt) }}</el-tag>
          </div>
        </template>
        <div class="post-content">
          {{ (post.summary || post.content || '').substring(0, 100) }}...
        </div>
        <div class="post-footer">
          <div class="actions">
            <el-button link type="primary" @click="readPost(post.id)">阅读全文</el-button>
            <el-button v-if="store.isAdmin" link type="warning" @click="editPost(post)">编辑</el-button>
            <el-popconfirm
              v-if="store.isAdmin"
              title="确认删除这篇文章吗？"
              confirm-button-text="删除"
              cancel-button-text="取消"
              confirm-button-type="danger"
              @confirm="deletePost(post.id)"
            >
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="showCreateDialog" :title="isEditing ? '编辑文章' : '发布新文章'" width="60%">
      <el-form :model="newPost" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="newPost.title" placeholder="请输入文章标题" />
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="newPost.summary" type="textarea" :rows="2" placeholder="请输入文章摘要" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="newPost.coverImage" placeholder="请输入封面图片URL" />
          <el-upload
            :show-file-list="false"
            :auto-upload="false"
            accept="image/*"
            @change="handleCoverFile"
          >
            <el-button :loading="coverUploading" class="mt-2">选择本地图片</el-button>
            <span class="upload-hint">选择后自动上传并填入封面URL</span>
          </el-upload>
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="newPost.content" type="textarea" :rows="10" placeholder="请输入文章内容 (Markdown)" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="submitPost">发布</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { store } from '@/store'
import { useRouter } from 'vue-router'

const router = useRouter()
const posts = ref([])
const loading = ref(true)
const showCreateDialog = ref(false)
const isEditing = ref(false)
const editingId = ref(null)
const newPost = ref({
  title: '',
  summary: '',
  content: '',
  coverImage: ''
})
const coverUploading = ref(false)

const fetchPosts = async () => {
  try {
    const data = await request.get('/blog')
    posts.value = data
  } catch (error) {
    console.error('Failed to fetch posts:', error)
    ElMessage.error('获取文章列表失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString()
}

const createPost = () => {
  if (!store.isAdmin) {
    ElMessage.warning('只有管理员可以发布文章')
    return
  }
  isEditing.value = false
  editingId.value = null
  showCreateDialog.value = true
}

const submitPost = async () => {
  if (!newPost.value.title || !newPost.value.content) {
    ElMessage.warning('标题和内容不能为空')
    return
  }
  
  try {
    if (isEditing.value && editingId.value) {
      await request.put(`/blog/${editingId.value}`, newPost.value)
      ElMessage.success('更新成功')
    } else {
      await request.post('/blog', newPost.value)
      ElMessage.success('发布成功')
    }
    showCreateDialog.value = false
    newPost.value = { title: '', summary: '', content: '', coverImage: '' }
    isEditing.value = false
    editingId.value = null
    fetchPosts()
  } catch (error) {
    ElMessage.error(isEditing.value ? '更新失败' : '发布失败')
  }
}

const readPost = (id) => {
  router.push({ name: 'blog-post', params: { id } })
}

const editPost = (post) => {
  if (!store.isAdmin) {
    ElMessage.warning('只有管理员可以编辑文章')
    return
  }
  isEditing.value = true
  editingId.value = post.id
  newPost.value = {
    title: post.title || '',
    summary: post.summary || '',
    content: post.content || '',
    coverImage: post.coverImage || ''
  }
  showCreateDialog.value = true
}

const deletePost = async (id) => {
  try {
    await request.delete(`/blog/${id}`)
    ElMessage.success('已删除文章')
    fetchPosts()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const handleCoverFile = async (file) => {
  if (!file?.raw) return
  const form = new FormData()
  form.append('file', file.raw)
  coverUploading.value = true
  try {
    const res = await request.post('/upload/image', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res?.url) {
      newPost.value.coverImage = res.url
      ElMessage.success('上传成功，封面已填充')
    }
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    coverUploading.value = false
  }
}

onMounted(() => {
  fetchPosts()
})
</script>


<style scoped>
.blog-view {
  max-width: 900px;
  margin: 0 auto;
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 3rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #f0f2f5;
}

.header h1 {
  font-size: 2rem;
  color: #2c3e50;
  margin: 0;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

.post-card {
  border: none;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.03);
  transition: all 0.3s ease;
  background: #fff;
  margin-bottom: 1.5rem;
}

.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 30px rgba(0,0,0,0.08);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
}

.post-title {
  font-size: 1.4rem;
  font-weight: 700;
  color: #2c3e50;
}

.post-content {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 1.5rem;
  font-size: 1rem;
}

.post-footer {
  display: flex;
  justify-content: flex-end;
  padding-top: 1rem;
  border-top: 1px solid #f5f7fa;
}

.empty {
  padding: 4rem 0;
}

.upload-hint {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>
