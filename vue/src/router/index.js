import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

import HtmlTestView from "@/views/HtmlTestView.vue";
import LoginView from "@/views/LoginView.vue";
import EmployerView from "@/views/EmployerView.vue";

import AppliedView from "@/views/front/AppliedView.vue";
import ManageFirmApplicationView from "@/views/employer/indentification/ManageFirmApplicationView.vue";
import CreateFirmApplicationView from "@/views/employer/indentification/CreateFirmApplicationView.vue";
import EmployerInfo from "@/views/employer/indentification/EmployerInfo.vue";
import FirmSelectView from "@/views/employer/indentification/FirmSelectView.vue";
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
      path: '/admin',
      name: 'admin',
      component: () => import('../views/admin/Home.vue'),
      children: [
        {
          path: 'seekermanage',
          name: 'Seeker',
          component: () => import('@/views/admin/SeekerManage.vue')
        },
        {
          path: 'employermanage',
          name: 'Employer',
          component: () => import('@/views/admin/EmployerManage.vue')
        },
        {
          path: 'firmmanage',
          name: 'Firm',
          component: () => import('@/views/admin/FirmManage.vue')
        },
        {
          path: 'firmapplication',
          name: 'FirmApplication',
          component: () => import('@/views/admin/FirmApplication.vue')
        },
      ]
    },
    {
      path: '/adminlogin',
      name: 'adminLogin',
      component: () => import('@/views/admin/AdminLogin.vue')
    },
    {
      path: '/front',
      name: 'Front',
      component: () => import('../views/FrontView.vue'),
      children: [
        { path: 'home', meta: {name: '首页', title: '首页'}, component: () => import('../views/front/HomeView.vue')},
        { path: 'job', name: 'JobDetail', meta: { name: '工作详情' }, component: () => import('../views/front/JobView.vue') },
        {
          path: 'selectView',
          name: 'SelectView',
          meta:{
            name: '筛选页',
            title: '筛选',
          },
          component: () => import('../views/front/SelectView.vue')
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
        { path: 'manageJob', name: 'Manage', meta: { name: '招聘职位管理', title: '招聘职位管理'}, component: () => import('../views/employer/ManageJobView.vue') },
        { path: 'manageApplication', name: 'ManageApplication', meta: { name: '申请管理', title: '申请管理' }, component: () => import('../views/employer/ManageApplicationView.vue') },
        { path: 'postJob', name: 'PostJob', meta: { name: '发出招聘', title: '发出招聘'}, component: () => import('../views/employer/PostJobView.vue') },
        { path: 'manageFirm', name: 'ManageFirm', meta: { name: '管理公司信息', title: '管理公司信息' }, component: () => import('../views/employer/ManageFirmView.vue') },
        { path: 'person', name: 'Person', meta: { name: '个人信息', title: '个人信息' }, component: () => import('../views/employer/PersonView.vue') },
        { path: 'staff', name: 'Staff', meta: { name: '员工管理' , title: '公司员工管理'}, component: () => import('../views/employer/StaffView.vue') },
        { path: 'staff/application', name: 'StaffApplication', meta: { name: '员工申请', title: '员工认证管理'}, component: () => import('../views/employer/StaffApplicationView.vue') },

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
      path: '/firmApply',
      name: 'ManageA',
      component: ManageFirmApplicationView,
    },
    {
      path: '/createFirmApply',
      name: 'CreatFirmApply',
      component: CreateFirmApplicationView,
    },
    {
      path: '/employerInfo',
      name: 'EmployerInfo',
      component: EmployerInfo,
    },
    {
      path: '/firmSelect',
      name: 'EmployerInfo',
      component: FirmSelectView,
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
