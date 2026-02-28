import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'

const routes = [
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: 'Dashboard' } },
      { path: 'ingredients', name: 'Ingredients', component: () => import('../views/IngredientsView.vue'), meta: { title: 'Raw Materials' } },
      { path: 'products', name: 'Products', component: () => import('../views/ProductsView.vue'), meta: { title: 'Products' } },
      { path: 'planning', name: 'Planning', component: () => import('../views/PlanningView.vue'), meta: { title: 'Planning' } },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.afterEach((to) => {
  document.title = to.meta?.title ? `${to.meta.title} | Industrial Production Optimizer` : 'Industrial Production Optimizer'
})

export default router
