<template>
  <div class="home-view">
    <!-- Welcome Section -->
    <section class="welcome-section">
      <h1 class="title">欢迎来到我的空间</h1>
      <p class="subtitle">记录生活，分享技术，探索未知。</p>
      <div class="hero-bg"></div>
    </section>

    <!-- Photography Section -->
    <section class="photo-section">
      <div class="section-header">
        <h2>📷 我的摄影作品</h2>
        <el-button link>查看更多 <el-icon><ArrowRight /></el-icon></el-button>
      </div>
      
      <div class="photo-grid">
        <div v-for="photo in photos" :key="photo.id" class="photo-card">
          <img v-if="photo.url" :src="photo.url" class="photo-img" />
          <div v-else class="photo-placeholder">Photo {{ photo.id }}</div>
          <div class="photo-info">
            <span>{{ photo.title || '未命名' }}</span>
          </div>
        </div>
      </div>
      <div v-if="photos.length === 0" class="empty-photos">
           <el-empty description="暂无照片" />
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ArrowRight } from '@element-plus/icons-vue'
import request from '@/utils/request'

const photos = ref([])

onMounted(async () => {
  try {
    const res = await request.get('/photos')
    photos.value = res.slice(0, 6)
  } catch (e) {
    console.error(e)
  }
})
</script>

<style scoped>
.home-view {
  animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.welcome-section {
  height: 350px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  border-radius: 24px;
  margin-bottom: 3rem;
  color: #fff;
  text-shadow: 0 4px 8px rgba(0,0,0,0.1);
  box-shadow: 0 10px 30px rgba(161, 140, 209, 0.3);
  position: relative;
  overflow: hidden;
}

.welcome-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MCIgaGVpZ2h0PSI0MCIgdmlld0JveD0iMCAwIDQwIDQwIj48ZyBmaWxsLXJ1bGU9ImV2ZW5vZGQiPjxwYXRoIGQ9Ik0wIDQwaDQwVjBIMHY0MHptMjAgMjBoMjB2MjBIMjBWNjB6TTAgODBocjB2MjBIMFY4MHptNDAgNDBoMjB2MjBINDB2LTIwek0wIDE2MGgyMHYyMEgwdi0yMHptNDAgNDBoMjB2MjBINDB2LTIwek0wIDI0MGgyMHYyMEgwdi0yMHptNDAgNDBoMjB2MjBINDB2LTIwek0wIDMyMGgyMHYyMEgwdi0yMHptNDAgNDBoMjB2MjBINDB2LTIwek0wIDQwMGgyMHYyMEgwdi0yMHptNDAgNDBoMjB2MjBINDB2LTIweiIgZmlsbD0iI2ZmZiIgZmlsbC1vcGFjaXR5PSIwLjEiLz48L2c+PC9zdmc+');
  opacity: 0.3;
}

.title {
  font-size: 3.5rem;
  margin: 0 0 1rem 0;
  font-weight: 800;
  letter-spacing: -1px;
}

.subtitle {
  font-size: 1.4rem;
  opacity: 0.95;
  font-weight: 300;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 2rem;
  padding-bottom: 1rem;
  border-bottom: 2px solid #f0f2f5;
}

.section-header h2 {
  font-size: 1.8rem;
  color: #2c3e50;
  margin: 0;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.photo-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0,0,0,0.05);
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  cursor: pointer;
  position: relative;
}

.photo-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(0,0,0,0.1);
}

.photo-img {
  width: 100%;
  height: 220px;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.photo-card:hover .photo-img {
  transform: scale(1.05);
}

.photo-info {
  padding: 1rem;
  background: #fff;
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  transform: translateY(100%);
  transition: transform 0.3s ease;
}

.photo-card:hover .photo-info {
  transform: translateY(0);
}

.empty-photos {
  padding: 4rem 0;
  text-align: center;
}
</style>
