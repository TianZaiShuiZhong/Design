import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import Layout from '../components/Layout.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      component: Layout,
      children: [
        {
          path: '',
          name: 'home',
          component: HomeView
        },
        {
          path: 'toolbox',
          name: 'toolbox',
          component: () => import('../views/ToolboxView.vue')
        },
        {
          path: 'blog',
          name: 'blog',
          component: () => import('../views/BlogView.vue')
        },
        {
          path: 'blog/:id',
          name: 'blog-post',
          component: () => import('../views/BlogPostView.vue')
        },
        {
          path: 'photography',
          name: 'photography',
          component: () => import('../views/PhotographyView.vue')
        }
      ]
    }
  ]
})

export default router
