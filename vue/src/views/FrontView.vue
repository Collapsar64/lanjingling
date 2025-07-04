<template>
  <div class="main-wrapper">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="logo-title">
        <img src="@/assets/imgs/logo.png" class="logo">
        <span class="brand">蓝精领</span>
      </div>
      <nav class="nav-menu">
        <router-link
            to="/front/home"
            class="nav-item"
            :class="{ active: $route.path === '/front/home' }"
        >首页</router-link>

        <router-link
            to="/front/selectView"
            class="nav-item"
            :class="{ active: $route.path === '/front/selectView' }"
        >职位搜索</router-link>

        <router-link
            to="/front/applied"
            class="nav-item"
            :class="{ active: $route.path === '/front/applied' }"
        >我的投递</router-link>

        <router-link
            to="/front/resume"
            class="nav-item"
            :class="{ active: $route.path === '/front/resume' }"
        >我的简历</router-link>
      </nav>
<!--      <nav class="nav-menu">-->
<!--        <span class="nav-item active">首页</span>-->
<!--        <span class="nav-item">职位搜索</span>-->
<!--        <span class="nav-item">我的投递</span>-->
<!--        <span class="nav-item">我的简历</span>-->
<!--      </nav>-->
    </header>

    <div style="display: flex; justify-content: center; background-color: #f5f6f8; padding-top: 64px; /* 等于header高度 */">
      <router-view ref="child"/>
    </div>

    <footer>
      <div class="footer-content">
        <div class="footer-section">
          <h3 class="footer-title">关于我们</h3>
          <ul class="footer-links">
            <li><a href="#">公司简介</a></li>
            <li><a href="#">发展历程</a></li>
            <li><a href="#">招贤纳士</a></li>
            <li><a href="#">联系我们</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h3 class="footer-title">帮助中心</h3>
          <ul class="footer-links">
            <li><a href="#">常见问题</a></li>
            <li><a href="#">用户协议</a></li>
            <li><a href="#">隐私政策</a></li>
            <li><a href="#">使用指南</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h3 class="footer-title">联系我们</h3>
          <ul class="footer-links">
            <li>客服电话：400-123-4567</li>
            <li>邮箱：contact@lanjingling.com</li>
            <li>地址：北京市朝阳区科技园区88号</li>
          </ul>
        </div>
      </div>
      <div class="copyright">
        © 2023 蓝精领 版权所有 | 京ICP备12345678号
      </div>
    </footer>
  </div>
</template>

<script>

</script>


<style scoped>
/* 确保 router-link 样式正确 */
.nav-menu a {
  text-decoration: none;
  color: inherit;
}
.main-wrapper {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
  flex: 1;
}
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  /* 原有样式保持不变 */
  background: #233a8b;
  color: #fff;
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 32px;
  justify-content: space-between;
}
.logo-title {
  display: flex;
  align-items: center;
}
.logo {
  width: 48px;
  height: 48px;
  margin-right: 12px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233a8b;
  font-weight: bold;
  font-size: 20px;
}
.brand {
  font-size: 32px;
  font-weight: bold;
  letter-spacing: 2px;
}
.nav-menu {
  display: flex;
  align-items: center;
}
.nav-item {
  font-size: 18px;
  margin-left: 32px;
  cursor: pointer;
  opacity: 0.8;
  transition: opacity 0.3s;
}
.nav-item:hover {
  opacity: 0.9;
}
.nav-item.active {
  font-weight: bold;
  opacity: 1;
  position: relative;
}
.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 0;
  width: 100%;
  height: 3px;
  background: #fff;
  border-radius: 2px;
}
.search-bar {
  display: flex;
  align-items: center;
  margin: 32px auto 0 auto;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  padding: 24px 32px;
}
.search-input {
  flex: 1;
  height: 40px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 0 16px;
  font-size: 16px;
  margin-right: 16px;
  transition: border-color 0.3s;
}
.search-input:focus {
  border-color: #233a8b;
  outline: none;
}
.search-btn {
  background: #233a8b;
  color: #fff;
  border: none;
  border-radius: 4px;
  height: 40px;
  width: 80px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}
.search-btn:hover {
  background: #1c2e6e;
}
.filters {
  margin: 16px auto 0 auto;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  padding: 16px 32px;
}
.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  flex-wrap: wrap;
}
.filter-label {
  color: #666;
  font-size: 16px;
  margin-right: 12px;
  min-width: 56px;
}
.filter-select {
  height: 32px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 0 8px;
  font-size: 15px;
  margin-right: 16px;
  cursor: pointer;
}
.filter-input {
  width: 48px;
  height: 28px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 0 8px;
  font-size: 15px;
  margin: 0 4px;
  text-align: center;
}
.filter-input.short {
  width: 36px;
}
.filter-tag {
  background: #f7f7fa;
  color: #666;
  border-radius: 4px;
  padding: 4px 12px;
  margin-right: 8px;
  font-size: 15px;
  cursor: pointer;
  margin-bottom: 4px;
  transition: all 0.3s;
}
.filter-tag:hover {
  background: #e0e0e8;
}
.filter-tag.active {
  background: #e23c3c;
  color: #fff;
}
.content-area {
  display: flex;
  margin: 24px auto;
  min-height: 600px;
}
.job-list {
  flex: 1;
  margin-right: 32px;
}
.job-card {
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  display: flex;
  align-items: flex-start;
  padding: 20px 24px;
  margin-bottom: 18px;
  transition: transform 0.3s, box-shadow 0.3s;
}
.job-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px #d0d0d8;
}
.job-card-left {
  margin-right: 18px;
}
.job-img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233a8b;
  font-weight: bold;
}
.job-card-main {
  flex: 1;
}
.job-title-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}
.job-title {
  font-size: 20px;
  font-weight: bold;
  color: #233a8b;
  margin-right: 12px;
}
.urgent {
  background: #e23c3c;
  color: #fff;
  border-radius: 4px;
  padding: 2px 8px;
  font-size: 14px;
  margin-left: 8px;
}
.job-info {
  color: #666;
  font-size: 15px;
  margin-bottom: 4px;
}
.job-tags {
  color: #999;
  font-size: 14px;
}
.job-card-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 110px;
  margin-left: 24px;
}
.boss-img-box {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f0f0f0;
  overflow: hidden;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233a8b;
  font-weight: bold;
  font-size: 14px;
}
.boss-name {
  font-size: 15px;
  color: #233a8b;
  margin-bottom: 8px;
  text-align: center;
}
.chat-btn {
  background: #233a8b;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 6px 18px;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.3s;
}
.chat-btn:hover {
  background: #1c2e6e;
}
.qrcode-box {
  width: 220px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0 16px 0;
  height: fit-content;
  text-align: center;
}
.qrcode-img {
  width: 140px;
  height: 140px;
  background: #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  color: #233a8b;
  font-weight: bold;
}
.qrcode-text {
  color: #333;
  font-size: 18px;
  line-height: 1.6;
}
.pagination-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding: 0 8px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  height: 50px;
}
.pagination {
  display: flex;
  align-items: center;
}
.page {
  display: inline-block;
  min-width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  border-radius: 4px;
  background: #f7f7fa;
  color: #233a8b;
  margin-right: 6px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
}
.page:hover {
  background: #e0e0e8;
}
.page.active {
  background: #233a8b;
  color: #fff;
}
.page-input {
  width: 36px;
  height: 24px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  margin: 0 4px;
  text-align: center;
}
footer {
  background: #233a8b;
  color: #fff;
  padding: 30px 0;
  margin-top: 50px;
}
.footer-content {
  display: flex;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}
.footer-section {
  flex: 1;
}
.footer-title {
  font-size: 18px;
  margin-bottom: 15px;
  font-weight: bold;
}
.footer-links {
  list-style: none;
}
.footer-links li {
  margin-bottom: 8px;
}
.footer-links a {
  color: #ddd;
  text-decoration: none;
  transition: color 0.3s;
}
.footer-links a:hover {
  color: #fff;
  text-decoration: underline;
}
.copyright {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #3a4d9c;
  color: #aaa;
  font-size: 14px;
}

@media (max-width: 768px) {
  .content-area {
    flex-direction: column;
  }
  .qrcode-box {
    width: 100%;
    margin-top: 20px;
  }
  .job-list {
    margin-right: 0;
  }
  .filter-row {
    flex-direction: column;
    align-items: flex-start;
  }
  .filter-label {
    margin-bottom: 8px;
  }
  .navbar {
    padding: 0 16px;
  }
  .brand {
    font-size: 24px;
  }
  .nav-item {
    margin-left: 16px;
    font-size: 16px;
  }
  .job-card {
    flex-direction: column;
  }
  .job-card-right {
    margin-left: 0;
    margin-top: 15px;
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }
  .boss-info {
    display: flex;
    align-items: center;
  }
  .boss-img-box {
    margin-right: 10px;
    margin-bottom: 0;
  }
  .pagination-row {
    flex-direction: column;
    height: auto;
    padding: 10px;
  }
  .pagination {
    margin-top: 10px;
    flex-wrap: wrap;
    justify-content: center;
  }
  .footer-content {
    flex-direction: column;
  }
  .footer-section {
    margin-bottom: 20px;
  }
  .modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
  }

  .modal-content {
    background: #fff;
    border-radius: 8px;
    padding: 24px;
    max-width: 800px;
    width: 90%;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    position: relative;
  }

  .close-modal {
    position: absolute;
    top: 10px;
    right: 10px;
    font-size: 24px;
    cursor: pointer;
    color: #666;
  }

  .close-modal:hover {
    color: #333;
  }

  .job-list-modal {
    max-height: 400px;
    overflow-y: auto;
  }

  .job-card-modal {
    border-bottom: 1px solid #e6e6e6;
    padding: 12px 0;
    cursor: pointer;
    transition: background 0.3s;
  }

  .job-card-modal:last-child {
    border-bottom: none;
  }

  .job-card-modal:hover {
    background: #f7f7fa;
  }
}
</style>