<template>
  <div class="manager-container">
    <!-- 头部 -->
    <div class="manager-header">
      <div class="manager-header-left">
        <img src="@/assets/imgs/logo.png" />
        <div class="title">后台管理系统</div>
      </div>

      <div class="manager-header-right" style="margin-left: auto">
        <el-dropdown placement="bottom">
          <div class="avatar">
            <img :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
            <div>{{ user.name || '管理员' }}</div>
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="goToPerson">个人信息</el-dropdown-item>
            <el-dropdown-item @click.native="$router.push('/password')">修改密码</el-dropdown-item>
            <el-dropdown-item @click.native="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>

    <!-- 主体 -->
    <div class="manager-main">
      <!-- 侧边栏 -->
      <div class="manager-main-left">
        <el-menu
            :default-openeds="['1', '2']"
            router
            style="border: none"
            :default-active="$route.path"
            active-text-color="#ffd04b"
            background-color="#545c64"
            text-color="#fff"
        >
          <el-menu-item index="/home">
            <i class="el-icon-s-home"></i>
            <span slot="title">系统首页</span>
          </el-menu-item>

          <el-sub-menu index="1">
            <template #title>
              <el-icon><location /></el-icon>
              <span>企业信息</span>
            </template>
            <el-menu-item index="/admin/firmmanage">企业管理</el-menu-item>
            <el-menu-item index="/admin/firmapplication">企业申请</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="2">
            <template #title>
              <el-icon><location /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin/seekermanage">求职者管理</el-menu-item>
            <el-menu-item index="/admin/employermanage">招聘者管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>

      <!-- 数据表格 -->
      <div class="manager-main-right">
        <router-view @update:user="updateUser" />
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "Admin",
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
    };
  },
  created() {
    let user = JSON.parse(localStorage.getItem("xm-user") || '{}');
    let accountId = user?.accountId || null;

    if (accountId) {
      this.$request.get(`/admin/getByAccountId?accountId=${accountId}`).then(res => {
        if (res.code === '200') {
          if (!res.data || !res.data.adminId) {
            this.$message.error("非管理员访问!");
            this.$router.replace("/adminlogin");
          } else {
            this.currentAdminId = res.data.adminId;
            this.load();  // 只有是管理员时才加载
          }
        } else {
          this.$message.error("获取管理员信息失败：" + res.msg);
          this.$router.replace("/adminlogin");
        }
      });
    } else {
      this.$message.error("未找到登录用户，请重新登录");
      this.$router.replace("/adminlogin");
    }
  },
  methods: {
    updateUser() {
      this.user = JSON.parse(localStorage.getItem('xm-user') || '{}');
    },
    goToPerson() {
      if (this.user.role === 'ADMIN') {
        this.$router.push('/adminPerson');
      }
    },
    logout() {
      localStorage.removeItem('xm-user');
      this.$router.push('/login');
    }
  }
};
</script>

<style scoped>
@import "@/assets/css/manager.css";
</style>
