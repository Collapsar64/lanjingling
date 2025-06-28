import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

import HtmlTestView from "@/views/HtmlTestView.vue";
import LoginView from "@/views/LoginView.vue";


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: HomeView,
    },

    {
      path: '/front',
      name: 'Front',
      component: () => import('../views/FrontView.vue'),
      // children: [
      //   { path: 'detail', name: 'FHome', meta: { name: '系统首页' }, component: () => import('../views/front/Home') },
      //   ]
    },

    {
      path: '/htmlTest',
      name: 'htmlTest',
      component: HtmlTestView,
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
    },
  ],
})

export default router
