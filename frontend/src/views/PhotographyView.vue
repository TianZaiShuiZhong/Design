<template>
  <div class="photography-view">
    <div class="header">
      <h1>📷 摄影集</h1>
      <el-button type="primary" @click="uploadPhoto">上传照片</el-button>
    </div>

    <div v-if="loading" class="loading">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="photos.length === 0" class="empty">
      <el-empty description="暂无照片" />
    </div>

    <div v-else class="photo-grid">
      <div v-for="photo in photos" :key="photo.id" class="photo-card" @click="viewPhoto(photo)">
        <img v-if="photo.url" :src="photo.url" class="photo-img" loading="lazy" />
        <div v-else class="photo-placeholder">Photo {{ photo.id }}</div>
        <div class="photo-overlay">
          <span class="photo-title">{{ photo.title || '未命名' }}</span>
          <div v-if="store.isAdmin" class="photo-actions">
            <el-popconfirm
              title="确认删除这张照片吗？"
              confirm-button-text="删除"
              cancel-button-text="取消"
              confirm-button-type="danger"
              @confirm.stop="deletePhoto(photo.id)"
            >
              <template #reference>
                <el-button size="small" type="danger" @click.stop>删除</el-button>
              </template>
            </el-popconfirm>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="照片详情" width="80%">
      <img v-if="currentPhoto" :src="currentPhoto.url" style="width: 100%;" />
      <template #footer>
        <span>{{ currentPhoto?.description }}</span>
      </template>
    </el-dialog>

    <el-dialog v-model="showUploadDialog" title="添加照片" width="500px">
      <el-form :model="newPhoto" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="newPhoto.title" placeholder="照片标题" />
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="newPhoto.url" placeholder="请输入图片URL" />
        </el-form-item>
        <el-form-item label="或本地上传">
          <el-upload
            :show-file-list="false"
            :auto-upload="false"
            accept="image/*"
            @change="handlePhotoFile"
          >
            <el-button :loading="uploadingPhoto">选择文件</el-button>
            <span class="upload-hint">选择后自动上传并填充URL</span>
          </el-upload>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="newPhoto.description" type="textarea" placeholder="照片描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showUploadDialog = false">取消</el-button>
          <el-button type="primary" @click="submitPhoto">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { store } from '@/store'

const photos = ref([])
const loading = ref(true)
const dialogVisible = ref(false)
const currentPhoto = ref(null)
const showUploadDialog = ref(false)
const uploadingPhoto = ref(false)
const newPhoto = ref({
  title: '',
  url: '',
  description: '',
  category: 'default'
})
const route = useRoute()

const fetchPhotos = async () => {
  try {
    const data = await request.get('/photos')
    photos.value = data
    if (route.query.photoId) {
      openPhotoById(route.query.photoId)
    }
  } catch (error) {
    console.error('Failed to fetch photos:', error)
    ElMessage.error('获取照片列表失败')
  } finally {
    loading.value = false
  }
}

const uploadPhoto = () => {
  if (!store.isAdmin) {
    ElMessage.warning('只有管理员可以上传照片')
    return
  }
  showUploadDialog.value = true
}

const submitPhoto = async () => {
  if (!newPhoto.value.url) {
    ElMessage.warning('请输入图片URL')
    return
  }
  
  try {
    await request.post('/photos', newPhoto.value)
    ElMessage.success('上传成功')
    showUploadDialog.value = false
    newPhoto.value = { title: '', url: '', description: '', category: 'default' }
    fetchPhotos()
  } catch (error) {
    ElMessage.error('上传失败')
  }
}

const viewPhoto = (photo) => {
  currentPhoto.value = photo
  dialogVisible.value = true
}

const deletePhoto = async (id) => {
  try {
    await request.delete(`/photos/${id}`)
    ElMessage.success('已删除')
    fetchPhotos()
  } catch (error) {
    ElMessage.error('删除失败')
  }
}

const openPhotoById = (id) => {
  const target = photos.value.find(p => String(p.id) === String(id))
  if (target) {
    viewPhoto(target)
  }
}

watch(
  () => route.query.photoId,
  (val) => {
    if (val) {
      openPhotoById(val)
    }
  }
)

const handlePhotoFile = async (file) => {
  if (!file?.raw) return
  const form = new FormData()
  form.append('file', file.raw)
  uploadingPhoto.value = true
  try {
    const res = await request.post('/upload/image', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res?.url) {
      newPhoto.value.url = res.url
      ElMessage.success('上传成功，URL已填充')
    }
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    uploadingPhoto.value = false
  }
}

onMounted(() => {
  fetchPhotos()
})
</script>

<style scoped>
.photography-view {
  max-width: 1200px;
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

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 32px;
}

.photo-card {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  aspect-ratio: 4/3;
  background: #fff;
}

.photo-card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow: 0 15px 35px rgba(0,0,0,0.15);
  z-index: 1;
}

.photo-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s ease;
}

.photo-card:hover .photo-img {
  transform: scale(1.1);
}

.photo-placeholder {
  width: 100%;
  height: 100%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 1.2rem;
}

.photo-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(to top, rgba(0,0,0,0.8) 0%, rgba(0,0,0,0) 100%);
  padding: 30px 20px 20px;
  color: #fff;
  opacity: 0;
  transform: translateY(20px);
  transition: all 0.3s ease;
}

.photo-card:hover .photo-overlay {
  opacity: 1;
  transform: translateY(0);
}

.photo-title {
  font-weight: 600;
  font-size: 1.2rem;
  display: block;
  margin-bottom: 0.5rem;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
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
