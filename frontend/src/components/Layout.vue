<template>
  <div class="app-layout">
    <!-- Left Sidebar -->
    <aside class="sidebar">
      <div class="profile-card">
        <div class="avatar-container">
          <el-avatar :size="100" :src="avatarUrl" class="avatar" @click="store.isAdmin ? showAvatarDialog = true : null" />
          <div v-if="store.isAdmin" class="edit-avatar-hint" @click="showAvatarDialog = true"><el-icon><Edit /></el-icon></div>
        </div>
        <h2 class="name">ZXH</h2>
        <p class="bio">前端开发 / 摄影爱好者</p>
        <div class="info">
          <p>城市: 广州</p>
          <p>tianzaisgui@gmail.com</p>
          <p>GitHub：TianZaiShuiZhong</p>
        </div>
        <div class="social-links">
          <a class="social-link" href="https://space.bilibili.com/3546660351249205" target="_blank" rel="noreferrer">
            <span class="icon">
              <svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                <path fill="#00A1D6" d="M341.3 224 238.4 130.8a42.7 42.7 0 1 0-57 64L298.8 288H160c-70.7 0-128 57.3-128 128v256c0 70.7 57.3 128 128 128h704c70.7 0 128-57.3 128-128V416c0-70.7-57.3-128-128-128H725.2l117.4-93.2a42.7 42.7 0 1 0-53.2-67.2L682.7 224H341.3Zm-63.8 160a42.7 42.7 0 0 1 42.6 42.7v106.6a42.7 42.7 0 1 1-85.4 0V426.7A42.7 42.7 0 0 1 277.5 384Zm469 0a42.7 42.7 0 0 1 42.6 42.7v106.6a42.7 42.7 0 1 1-85.3 0V426.7A42.7 42.7 0 0 1 746.6 384Zm-418 236.8a42.7 42.7 0 0 1 55.8-25l64 25.6a85.3 85.3 0 0 0 62.8 0l64-25.6a42.7 42.7 0 1 1 30.8 80l-64 24.6a170.7 170.7 0 0 1-125.6 0l-64-24.6a42.7 42.7 0 0 1-24.6-55Z"/>
              </svg>
            </span>
            <span>Bilibili</span>
          </a>
          <a class="social-link" href="https://github.com/TianZaiShuiZhong" target="_blank" rel="noreferrer">
            <span class="icon">
              <svg viewBox="0 0 24 24" aria-hidden="true" xmlns="http://www.w3.org/2000/svg">
                <path fill="currentColor" d="M12 .5C5.65.5.5 5.65.5 12a11.5 11.5 0 0 0 7.86 10.93c.58.1.79-.25.79-.55v-2.05c-3.2.7-3.88-1.39-3.88-1.39-.52-1.32-1.28-1.67-1.28-1.67-1.05-.72.08-.7.08-.7 1.16.08 1.77 1.2 1.77 1.2 1.03 1.76 2.7 1.25 3.36.95.1-.75.4-1.25.73-1.54-2.55-.29-5.23-1.28-5.23-5.69 0-1.26.45-2.29 1.2-3.1-.12-.29-.52-1.46.12-3.05 0 0 .98-.32 3.2 1.18a11 11 0 0 1 5.82 0c2.22-1.5 3.2-1.18 3.2-1.18.64 1.59.24 2.76.12 3.05.75.81 1.2 1.84 1.2 3.1 0 4.43-2.69 5.39-5.25 5.68.41.35.78 1.05.78 2.13v3.15c0 .3.21.66.8.55A11.5 11.5 0 0 0 23.5 12C23.5 5.65 18.35.5 12 .5Z"/>
              </svg>
            </span>
            <span>GitHub</span>
          </a>
        </div>
      </div>
      
      <nav class="side-nav">
        <router-link to="/" class="nav-item" active-class="active">
          <el-icon><House /></el-icon> 首页
        </router-link>
        <router-link to="/toolbox" class="nav-item" active-class="active">
          <el-icon><Tools /></el-icon> 工具箱
        </router-link>
        <router-link to="/photography" class="nav-item" active-class="active">
          <el-icon><Camera /></el-icon> 摄影集
        </router-link>
        <router-link to="/blog" class="nav-item" active-class="active">
          <el-icon><Document /></el-icon> 博客
        </router-link>
      </nav>
    </aside>

    <!-- Main Content Area -->
    <div class="main-container">
      <!-- Top Navbar -->
      <header class="top-navbar">
        <div class="logo">我的个人空间</div>
        <div class="nav-actions">
          <el-input
            v-model="searchTerm"
            placeholder="搜索..."
            prefix-icon="Search"
            class="search-input"
            clearable
            @keyup.enter="handleSearch"
          />
          <el-button circle :icon="isDark ? Sunny : Moon" @click="toggleTheme" />
          <el-button v-if="!store.user" type="primary" round @click="showLoginDialog = true">登录</el-button>
          <el-dropdown v-else @command="handleCommand">
            <span class="el-dropdown-link">
              {{ store.user.username }}<el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- Page Content -->
      <main class="content-area">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>

    <!-- Login Dialog -->
    <el-dialog v-model="showLoginDialog" title="管理员登录" width="300px">
      <el-form :model="loginForm" label-width="0">
        <el-form-item>
          <el-input v-model="loginForm.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showLoginDialog = false">取消</el-button>
          <el-button type="primary" @click="handleLogin" :loading="loginLoading">登录</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- Edit Avatar Dialog -->
    <el-dialog v-model="showAvatarDialog" title="修改头像" width="420px">
      <el-form label-position="top">
        <el-form-item label="网络图片地址">
          <el-input v-model="newAvatarUrl" placeholder="请输入新头像URL" />
        </el-form-item>
        <el-form-item label="或本地上传">
          <el-upload
            :show-file-list="false"
            :auto-upload="false"
            accept="image/*"
            @change="handleAvatarFile"
          >
            <el-button>选择文件</el-button>
            <span class="upload-hint">选择后自动上传并填充地址</span>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAvatarDialog = false">取消</el-button>
        <el-button type="primary" @click="updateAvatar" :loading="avatarUploading">保存</el-button>
      </template>
    </el-dialog>

    <!-- Search Results -->
    <el-dialog v-model="showSearchDialog" title="搜索结果" width="520px">
      <div v-loading="searchLoading">
        <div class="search-block">
          <h4>文章</h4>
          <div v-if="searchResults.posts.length === 0" class="search-empty">暂无结果</div>
          <ul v-else class="search-list">
            <li v-for="item in searchResults.posts" :key="item.id">
              <el-link type="primary" @click="goPost(item.id)">{{ item.title }}</el-link>
            </li>
          </ul>
        </div>
        <div class="search-block">
          <h4>摄影</h4>
          <div v-if="searchResults.photos.length === 0" class="search-empty">暂无结果</div>
          <ul v-else class="search-list">
            <li v-for="item in searchResults.photos" :key="item.id">
              <el-link type="success" @click="goPhoto(item.id)">{{ item.title || '未命名' }}</el-link>
            </li>
          </ul>
        </div>
      </div>
      <template #footer>
        <el-button @click="showSearchDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { House, Tools, Camera, Document, Search, Moon, Sunny, User, Lock, ArrowDown, Edit } from '@element-plus/icons-vue'
import { store } from '@/store'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const showLoginDialog = ref(false)
const loginLoading = ref(false)
const loginForm = ref({
  username: '',
  password: ''
})

const showAvatarDialog = ref(false)
const newAvatarUrl = ref('')
const avatarUploading = ref(false)
const isDark = ref(localStorage.getItem('theme') === 'dark')
const searchTerm = ref('')
const searchLoading = ref(false)
const showSearchDialog = ref(false)
const searchResults = ref({
  posts: [],
  photos: []
})
// 缓存头像，未登录时也能显示
const defaultAvatar = 'data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTUwIiBoZWlnaHQ9IjE1MCIgdmlld0JveD0iMCAwIDE1MCAxNTAiIHhtbG5zPSJodHRwOi8vd3d3LnczLm9yZy8yMDAwL3N2ZyI+PHJlY3Qgd2lkdGg9IjE1MCIgaGVpZ2h0PSIxNTAiIGZpbGw9IiNmNWY2ZjgiIHJ4PSIyMCIvPjxjaXJjbGUgY3g9Ijc1IiBjeT0iNTUiIHI9IjMyIiBmaWxsPSIjZTBlNGViIi8+PGNpcmNsZSBjeD0iNzUiIGN5PSI1MCIgcj0iMjQiIGZpbGw9IiNmZmYiLz48cGF0aCBkPSJNNzUgODRjLTIzLjUgMC00MyAxNS40LTQ4LjQgMzYuMmEyIDIgMCAwIDAgMS45IDIuN2g5Mi45YTIgMiAwIDAgMCAxLjktMi43QTEyLjYgMTIuNiAwIDAgMCAxMjMuNiA4NC43QzExNy45IDY0LjUgOTguNSw4NCA3NSw4NCIgZmlsbD0iI2UxZWVlOSIvPjwvc3ZnPg=='
const cachedAvatar = ref(localStorage.getItem('avatar') || '')
const avatarUrl = computed(() => {
  return store.user?.avatar || cachedAvatar.value || defaultAvatar
})

const router = useRouter()

watch(
  () => store.user,
  (user) => {
    if (user?.avatar) {
      cachedAvatar.value = user.avatar
      localStorage.setItem('avatar', user.avatar)
    }
  },
  { immediate: true }
)

const applyTheme = (theme) => {
  const root = document.documentElement
  if (theme === 'dark') {
    root.setAttribute('data-theme', 'dark')
    localStorage.setItem('theme', 'dark')
    isDark.value = true
  } else {
    root.setAttribute('data-theme', 'light')
    localStorage.setItem('theme', 'light')
    isDark.value = false
  }
}

const toggleTheme = () => {
  applyTheme(isDark.value ? 'light' : 'dark')
}

const handleSearch = async () => {
  const keyword = searchTerm.value.trim()
  if (!keyword) {
    ElMessage.warning('请输入搜索关键字')
    return
  }
  searchLoading.value = true
  try {
    const [posts, photos] = await Promise.all([
      request.get('/blog'),
      request.get('/photos')
    ])
    const lower = keyword.toLowerCase()
    searchResults.value = {
      posts: posts.filter(p => (p.title || '').toLowerCase().includes(lower)),
      photos: photos.filter(p => (p.title || '').toLowerCase().includes(lower))
    }
    showSearchDialog.value = true
    if (!searchResults.value.posts.length && !searchResults.value.photos.length) {
      ElMessage.info('未找到匹配结果')
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    searchLoading.value = false
  }
}

const goPost = (id) => {
  showSearchDialog.value = false
  router.push({ name: 'blog-post', params: { id } })
}

const goPhoto = (id) => {
  showSearchDialog.value = false
  router.push({ name: 'photography', query: { photoId: id } })
}

const handleLogin = async () => {
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loginLoading.value = true
  try {
    const user = await request.post('/auth/login', loginForm.value)
    store.login(user)
    if (user?.avatar) {
      cachedAvatar.value = user.avatar
      localStorage.setItem('avatar', user.avatar)
    }
    ElMessage.success('登录成功')
    showLoginDialog.value = false
  } catch (error) {
    ElMessage.error('登录失败：用户名或密码错误')
  } finally {
    loginLoading.value = false
  }
}

const handleCommand = (command) => {
  if (command === 'logout') {
    store.logout()
    ElMessage.success('已退出登录')
  }
}

const updateAvatar = async () => {
    if(!newAvatarUrl.value) return;
    try {
      if (store.user && store.user.id) {
        await request.put(`/users/${store.user.id}`, { avatar: newAvatarUrl.value })
        store.user.avatar = newAvatarUrl.value
        store.login(store.user) // Update local storage
        cachedAvatar.value = newAvatarUrl.value
        localStorage.setItem('avatar', newAvatarUrl.value)
        ElMessage.success('头像已更新')
      }
    } catch (error) {
      ElMessage.error('更新头像失败')
    }
    showAvatarDialog.value = false;
}

const handleAvatarFile = async (file) => {
  if (!file?.raw) return
  const form = new FormData()
  form.append('file', file.raw)
  avatarUploading.value = true
  try {
    const res = await request.post('/upload/image', form, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res?.url) {
      newAvatarUrl.value = res.url
      ElMessage.success('上传成功，已填充地址')
    }
  } catch (error) {
    ElMessage.error('上传失败')
  } finally {
    avatarUploading.value = false
  }
}

applyTheme(isDark.value ? 'dark' : 'light')

</script>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
  background-color: transparent; /* 让背景图透出 */
}

.sidebar {
  width: var(--sidebar-width);
  background: var(--card-bg);
  border-right: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  padding: 2rem;
  position: fixed;
  height: 100vh;
  overflow-y: auto;
  z-index: 10;
  box-shadow: 4px 0 24px rgba(0,0,0,0.02);
  transition: all 0.3s ease;
}

.profile-card {
  text-align: center;
  margin-bottom: 3rem;
}

.avatar-container {
  position: relative;
  display: inline-block;
  margin-bottom: 1rem;
}

.avatar {
  transition: transform 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  cursor: pointer;
  border: 4px solid #fff;
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
}

.avatar:hover {
  transform: scale(1.05);
}

.edit-avatar-hint {
  position: absolute;
  bottom: 0;
  right: 0;
  background: var(--primary-color);
  color: white;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.name {
  font-size: 1.5rem;
  font-weight: 700;
  margin: 0.5rem 0;
  color: #2c3e50;
}

.bio {
  color: #909399;
  font-size: 0.9rem;
  margin-bottom: 1.5rem;
  line-height: 1.5;
}

.info p {
  margin: 0.5rem 0;
  color: #606266;
  font-size: 0.9rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}

.social-links {
  margin-top: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.social-link {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 10px 12px;
  border-radius: 12px;
  background: color-mix(in srgb, var(--card-bg) 90%, transparent);
  border: 1px solid var(--border-color);
  color: var(--text-color);
  transition: all 0.2s ease;
}

.social-link:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(0,0,0,0.08);
}

.social-link .icon {
  width: 24px;
  height: 24px;
  display: inline-flex;
}

.side-nav {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.nav-item {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  color: #606266;
  border-radius: 12px;
  transition: all 0.3s;
  font-weight: 500;
}

.nav-item .el-icon {
  margin-right: 12px;
  font-size: 1.2rem;
}

.nav-item:hover {
  background-color: #f5f7fa;
  color: var(--primary-color);
  transform: translateX(5px);
}

.nav-item.active {
  background-color: rgba(64, 158, 255, 0.12);
  color: var(--primary-color);
  font-weight: 600;
}

.main-container {
  flex: 1;
  margin-left: var(--sidebar-width);
  display: flex;
  flex-direction: column;
  min-width: 0; /* Prevent flex item overflow */
  background: transparent;
}

.top-navbar {
  height: var(--header-height);
  background: color-mix(in srgb, var(--card-bg) 90%, transparent);
  backdrop-filter: blur(10px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
  position: sticky;
  top: 0;
  z-index: 9;
  border-bottom: 1px solid rgba(0,0,0,0.05);
}

.logo {
  font-weight: 700;
  font-size: 1.1rem;
  color: #2c3e50;
  opacity: 0; /* Hidden on desktop as sidebar has info */
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-left: auto;
}

.search-input {
  width: 200px;
  transition: width 0.3s;
}

.search-input:focus-within {
  width: 300px;
}

.content-area {
  padding: 2rem;
  flex: 1;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

@media (max-width: 768px) {
  .sidebar {
    transform: translateX(-100%);
  }
  
  .main-container {
    margin-left: 0;
  }
  
  .logo {
    opacity: 1;
  }
}

.upload-hint {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}

.search-block {
  margin-bottom: 1rem;
}

.search-list {
  list-style: none;
  padding: 0;
  margin: 0.5rem 0 0;
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.search-empty {
  color: #909399;
  font-size: 0.9rem;
}
</style>
