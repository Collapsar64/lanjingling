<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">{{ isLogin ? '用户登录' : '用户注册' }}</h2>

      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label>用户名</label>
          <input
              type="text"
              v-model="form.username"
              placeholder="请输入用户名"
              required
          />
        </div>

        <div class="form-group">
          <label>密码</label>
          <input
              type="password"
              v-model="form.password"
              placeholder="请输入密码"
              required
          />
        </div>

        <div v-if="!isLogin" class="form-group">
          <label>确认密码</label>
          <input
              type="password"
              v-model="form.confirmPassword"
              placeholder="请再次输入密码"
              required
          />
        </div>

        <button type="submit" class="submit-btn">
          {{ isLogin ? '登录' : '注册' }}
        </button>
      </form>

      <div class="switch-mode">
        <span @click="toggleMode">
          {{ isLogin ? '没有账号？立即注册' : '已有账号？立即登录' }}
        </span>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'LoginView',
  data() {
    return {
      isLogin: true, // 默认显示登录界面
      form: {
        username: '',
        password: '',
        confirmPassword: ''
      }
    }
  },
  methods: {
    toggleMode() {
      this.isLogin = !this.isLogin;
      // 切换模式时清空表单
      this.form = {
        username: '',
        password: '',
        confirmPassword: ''
      };
    },
    handleSubmit() {
      if (this.isLogin) {
        this.handleLogin();
      } else {
        this.handleRegister();
      }
    },
    async handleLogin() {
      try {
        const params = new URLSearchParams();
        params.append('loginId', this.form.username);
        params.append('password', this.form.password);

        const res = await request.post('/seeker/login', params, {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
          }
        });

        if (res.code === '200') {
          localStorage.setItem("xm-user", JSON.stringify({ token: res.data }));
          alert('登录成功');
          setTimeout(() => {
            let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
            console.log("token=" + user.token)
            location.href = '/front/home'// 跳转到首页
          }, 500);
        } else {
          alert(res.msg);
        }
      } catch (error) {
        console.error('登录失败:', error);
        alert('请求异常: ' + (error.response?.data?.msg || error.message));
      }
    },
    async handleRegister() {
      // 验证两次密码是否一致
      if (this.form.password !== this.form.confirmPassword) {
        alert('两次输入的密码不一致！');
        return;
      }

      try {
        const params = new URLSearchParams();
        params.append('loginId', this.form.username);
        params.append('password', this.form.password);

        const res = await request.post('/seeker/register', params, {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
          }
        });

        if (res.code === '200') {
          alert('注册成功！请登录');
          this.toggleMode(); // 切换到登录界面
          this.form.password = '';
          this.form.confirmPassword = '';
        } else {
          alert(res.msg);
        }
      } catch (error) {
        console.error('注册失败:', error);
        alert('请求异常: ' + (error.response?.data?.msg || error.message));
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 20px; /* 添加内边距确保在小屏幕上也有空间 */
}

.login-box {
  width: 90%; /* 改为百分比宽度，适应不同屏幕 */
  max-width: 500px; /* 设置最大宽度 */
  padding: 40px; /* 增加内边距 */
  background: #fff;
  border-radius: 12px; /* 增大圆角 */
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.15); /* 增强阴影效果 */
  margin: 20px auto; /* 添加外边距 */
}

.login-title {
  text-align: center;
  margin-bottom: 40px; /* 增大标题下边距 */
  color: #233a8b; /* 使用主题色 */
  font-size: 28px; /* 增大字体 */
  font-weight: bold;
}

.form-group {
  margin-bottom: 30px; /* 增大表单项间距 */
}

.form-group label {
  display: block;
  margin-bottom: 12px; /* 增大标签下边距 */
  font-weight: 600; /* 加粗标签 */
  font-size: 16px;
  color: #555;
}

.form-group input {
  width: 100%;
  padding: 15px; /* 增大输入框内边距 */
  border: 2px solid #ddd; /* 加粗边框 */
  border-radius: 8px; /* 增大圆角 */
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  border-color: #233a8b; /* 聚焦时改变边框颜色 */
  outline: none;
}

.submit-btn {
  width: 100%;
  padding: 16px; /* 增大按钮内边距 */
  background-color: #233a8b;
  color: white;
  border: none;
  border-radius: 8px; /* 增大圆角 */
  font-size: 18px; /* 增大字体 */
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s;
  margin-top: 10px; /* 添加上边距 */
}

.submit-btn:hover {
  background-color: #1c2e6e;
}

.switch-mode {
  margin-top: 30px; /* 增大上边距 */
  text-align: center;
  font-size: 16px; /* 增大字体 */
}

.switch-mode span {
  color: #233a8b;
  cursor: pointer;
  font-weight: 600; /* 加粗字体 */
  transition: color 0.3s;
}

.switch-mode span:hover {
  color: #1c2e6e;
  text-decoration: underline;
}

/* 响应式调整 */
@media (max-width: 600px) {
  .login-box {
    width: 95%;
    padding: 30px 20px;
  }

  .login-title {
    font-size: 24px;
    margin-bottom: 30px;
  }

  .form-group input {
    padding: 12px;
  }

  .submit-btn {
    padding: 14px;
  }
}
</style>



