import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

import HtmlTestView from "@/views/HtmlTestView.vue";
import LoginView from "@/views/LoginView.vue";
import EmployerView from "@/views/EmployerView.vue";

import AppliedView from "@/views/front/AppliedView.vue";
import ManageJobView from "@/views/ManageJobView.vue";
import ManageApplicationView from "@/views/employer/ManageApplicationView.vue";
import TestDialog from "@/views/test/TestDialog.vue";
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
      path: '/test',
      name: 'test',
      component: TestDialog,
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
        {
          path: 'applied',
          name: 'applied',
          meta:{
            name: '我的投递',
            title: '我的投递',
          },
          component: AppliedView,
        },
        {
          path: 'resume',
          name: 'Resume',
          meta:{
            name: '我的简历',
            title: '我的简历',
          },
          component: () => import('../views/front/ResumeView.vue')
        },

      ]
    },
    {
      path: '/employer',
      name: 'employer',
      component: EmployerView,
      redirect: '/employer/manageJob',
      children: [
        { path: 'manageJob', name: 'Manage', meta: { name: '招聘职位管理' }, component: () => import('../views/employer/ManageJobView.vue') },
        { path: 'manageApplication', name: 'ManageApplication', meta: { name: '申请管理' }, component: () => import('../views/employer/ManageApplicationView.vue') },
        { path: 'postJob', name: 'PostJob', meta: { name: '发出招聘' }, component: () => import('../views/employer/PostJobView.vue') },
        { path: 'manageFirm', name: 'ManageFirm', meta: { name: '管理公司信息' }, component: () => import('../views/employer/ManageFirmView.vue') },
        { path: 'person', name: 'Person', meta: { name: '个人信息' }, component: () => import('../views/employer/PersonView.vue') },

      ]
    },
    {
      path: '/ManageJob',
      name: 'ManageJob',
      component: ManageJobView,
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
      path: '/ManageApplication',
      name: 'ManageApplication',
      component: ManageApplicationView,
    },
    {
      path: '/employer',
      name: 'employer',
      component: EmployerView,
      redirect: '/employer/manageJob',
      children: [
        { path: 'manageJob', name: 'Manage', meta: { name: '招聘职位管理' }, component: () => import('../views/employer/ManageJobView.vue') },
        { path: 'manageApplication', name: 'ManageApplication', meta: { name: '申请管理' }, component: () => import('../views/employer/ManageApplicationView.vue') },
        { path: 'postJob', name: 'PostJob', meta: { name: '发出招聘' }, component: () => import('../views/employer/PostJobView.vue') },
        { path: 'person', name: 'Person', meta: { name: '个人信息' }, component: () => import('../views/employer/PersonView.vue') },

      ]
    },

  ],
})

router.beforeEach((to, from, next) => {
  if (to.meta.title) {
    document.title = to.meta.title || "未命名";
  }
  next();
});

export default router
