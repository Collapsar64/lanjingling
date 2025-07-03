<template>
  <div class="manager-container">
    <!--  头部  -->
    <div class="manager-header">
      <div class="manager-header-left">
        <img src="@/assets/imgs/logo.png"/>
        <div class="title">蓝精领招聘</div>
      </div>

<!--      <div class="manager-header-center">-->
<!--        <el-breadcrumb separator-class="el-icon-arrow-right">-->
<!--          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>-->
<!--          <el-breadcrumb-item :to="{ path: $route.path }">{{ $route.meta.name }}</el-breadcrumb-item>-->
<!--        </el-breadcrumb>-->
<!--      </div>-->

<!--      <div class="manager-header-right">-->
<!--        <el-dropdown placement="bottom">-->
<!--          <div class="avatar">-->
<!--            <img :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"/>-->
<!--            <div>{{ user.name || '管理员' }}</div>-->
<!--          </div>-->
<!--          <el-dropdown-menu slot="dropdown">-->
<!--            <el-dropdown-item @click.native="goToPerson">个人信息</el-dropdown-item>-->
<!--            <el-dropdown-item @click.native="$router.push('/password')">修改密码</el-dropdown-item>-->
<!--            <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>-->
<!--          </el-dropdown-menu>-->
<!--        </el-dropdown>-->
<!--      </div>-->
    </div>

    <!--  主体  -->
    <div class="manager-main">
      <!--  侧边栏  -->
      <div class="manager-main-left">
        <el-menu
            :default-openeds="['job']"
            router
            style="border: none"
            :default-active="$route.path"
            active-text-color="#ffd04b"
            background-color="#545c64"
            text-color="#fff"
        >

          <el-sub-menu index="recruit">
            <template #title>
              <el-icon>
                <Search/>
              </el-icon>
              <span>招聘信息</span>
            </template>
            <el-menu-item index="/employer/postJob">发出招聘</el-menu-item>
            <el-menu-item index="/employer/manageJob">招聘管理</el-menu-item>
            <el-menu-item index="/employer/manageApplication">申请管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu v-if="user.level === 0" index="firm">
            <template #title>
              <el-icon>
                <OfficeBuilding/>
              </el-icon>
              <span>公司信息</span>
            </template>
            <el-menu-item index="/employer/manageFirm">内容管理</el-menu-item>
            <el-menu-item index="/employer/staff">员工管理</el-menu-item>
            <el-menu-item index="/employer/staff/application">入职申请</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="person">
            <template #title>
              <el-icon>
                <User />
              </el-icon>
              <span>个人信息</span>
            </template>
            <el-menu-item index="/employer/person">个人信息</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>

      <!--  数据表格  -->
      <div class="manager-main-right">
        <router-view @update:user="updateUser"/>
      </div>
    </div>

  </div>
</template>

<script>
import request from '@/utils/request';
export default {
  name: "Manager",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
    }
  },
  created() {
     if (!this.user.employerId || this.user.role === 'SEEKER') {
       this.$router.push('/login')
     } //限制用户访问后台
    this.updateUser();
  },
  methods: {
    async updateUser() {
      let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
      let userInfo = await request.get('/employer/get');
      // 3. 扁平化存储用户数据（一级访问）
      const userData = {
        ...userInfo.data,  // 展开用户信息
        token: user.token
      };
      localStorage.setItem("xm-user", JSON.stringify(userData));
      this.user = JSON.parse(localStorage.getItem('xm-user') || '{}')   // 重新获取下用户的最新信息
    },
  }
}
</script>

<style scoped>
@import "@/assets/css/manager.css";
</style>