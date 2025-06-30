import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

import HtmlTestView from "@/views/HtmlTestView.vue";
import LoginView from "@/views/LoginView.vue";
import ResumeView from "@/views/front/ResumeView.vue";

import AppliedView from "@/views/front/AppliedView.vue";
import ManageApplicationView from "@/views/ManageApplicationView.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login' // 或者重定向到你想要的默认页面，比如 '/front/job'
    },
    {
      path: '/home',
      name: 'home',
      component: HomeView,
    },

    {
      path: '/front',
      name: 'Front',
      component: () => import('../views/FrontView.vue'),
      children: [
          { path: 'job', name: 'FHome', meta: { name: '系统首页' }, component: () => import('../views/front/JobView.vue') },
        {
          path: 'home',
          name: 'frontHome',
          meta:{
            name: '求职者首页',
            title: '求职者首页',
          },
          component: () => import('../views/front/HomeView.vue')
        },
      ]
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
    {
      path: '/resume',
      name: 'resume',
      component: ResumeView,
    },

    {
      path: '/applied',
      name: 'applied',
      component: AppliedView,
    },

    {
      path: '/ManageApplication',
      name: 'ManageApplication',
      component: ManageApplicationView,
    }

  ],
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title || "未命名";
  }
  next();
});

export default router
