<template>
  <div class="blog-post-view">
    <div class="page-hero">
      <div>
        <p class="section-label">文章</p>
        <h1 class="hero-title">{{ post?.title || '加载中...' }}</h1>
        <p class="hero-meta" v-if="post">
          发布于 {{ formatDate(post.createdAt) }}
        </p>
      </div>
      <div class="hero-cover" v-if="post?.coverImage">
        <img :src="post.coverImage" alt="封面图" />
      </div>
    </div>

    <el-card class="post-card" v-if="post && !loading" shadow="hover">
      <div class="post-content markdown-body" v-html="renderedContent"></div>
    </el-card>

    <div v-else-if="loading" class="loading">
      <el-skeleton :rows="10" animated />
    </div>

    <div v-else class="error">
      <el-empty description="文章不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'
import { marked } from 'marked'
import { ElMessage } from 'element-plus'

const route = useRoute()
const post = ref(null)
const loading = ref(true)

const renderedContent = computed(() => {
  if (post.value && post.value.content) {
    return marked.parse(post.value.content)
  }
  return ''
})

const fetchPost = async () => {
  try {
    const id = route.params.id
    const data = await request.get(`/blog/${id}`)
    post.value = data
  } catch (error) {
    console.error('Failed to fetch post:', error)
    ElMessage.error('获取文章详情失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString()
}

onMounted(() => {
  fetchPost()
})
</script>

<style scoped>
.blog-post-view {
  max-width: 960px;
  margin: 0 auto;
  padding: 2rem 1rem 3rem;
}

.page-hero {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 1.5rem;
  align-items: center;
  margin-bottom: 1.5rem;
}

.section-label {
  display: inline-block;
  padding: 6px 12px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 999px;
  font-size: 0.85rem;
  margin-bottom: 0.5rem;
}

.hero-title {
  font-size: 2.4rem;
  margin: 0 0 0.5rem;
  color: #1f2d3d;
}

.hero-meta {
  color: #909399;
  margin: 0;
}

.hero-cover {
  width: 100%;
  height: 240px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.12);
  background: #f5f7fa;
}

.hero-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.post-card {
  border: none;
  padding: 1.5rem;
  border-radius: 14px;
  box-shadow: 0 6px 24px rgba(0,0,0,0.06);
}

.post-content {
  line-height: 1.8;
  font-size: 1.08rem;
  color: #2f3b52;
}

/* Basic Markdown Styles */
:deep(.markdown-body h1), :deep(.markdown-body h2), :deep(.markdown-body h3) {
  margin-top: 1.4em;
  margin-bottom: 0.5em;
}

:deep(.markdown-body p) {
  margin-bottom: 1em;
}

:deep(.markdown-body img) {
  max-width: 100%;
  border-radius: 4px;
}

:deep(.markdown-body pre) {
  background-color: #f6f8fa;
  padding: 16px;
  border-radius: 6px;
  overflow: auto;
}

:deep(.markdown-body code) {
  font-family: monospace;
  background-color: rgba(175, 184, 193, 0.2);
  padding: 0.2em 0.4em;
  border-radius: 6px;
}

@media (max-width: 900px) {
  .page-hero {
    grid-template-columns: 1fr;
  }

  .hero-cover {
    height: 200px;
  }
}
</style>
