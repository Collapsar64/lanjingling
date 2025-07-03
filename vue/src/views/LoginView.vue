<template>
  <div class="login-container">
    <div class="login-box">
      <div class="header">
        <h2 class="login-title">{{ isLogin ? (isRecruiter ? '招聘方登录' : '用户登录') : (isRecruiter ? '招聘方注册' : '用户注册') }}</h2>
        <div class="switch-type">
          <span @click="toggleType">
            {{ isRecruiter ? '切换到用户登录/注册' : '切换到招聘方登录/注册' }}
          </span>
        </div>
      </div>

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
      isRecruiter: false, // 默认为求职者登录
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
    toggleType() {
      this.isRecruiter = !this.isRecruiter;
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

        // 1. 发送登录请求
        const loginRes = await request.post(
            this.isRecruiter ? '/employer/login' : '/seeker/login',
            params,
            {
              headers: {
                'Content-Type': 'application/x-www-form-urlencoded'
              }
            }
        );

        if (loginRes.code !== '200') {

          alert(loginRes.msg);
          return;
        }
        localStorage.setItem("xm-user", JSON.stringify({ token: loginRes.data }));
        // 2. 登录成功后获取用户详细信息
        let userInfoRes;
        if (this.isRecruiter) {
          userInfoRes = await request.get('/employer/get', {
            headers: {
              'Authorization': `Bearer ${loginRes.data}`
            }
          });
        } else {
          userInfoRes = await request.get('/seeker/get', {
            headers: {
              'Authorization': `Bearer ${loginRes.data}`
            }
          });
        }

        if (userInfoRes.code !== '200') {
          alert('获取用户信息失败: ' + userInfoRes.msg);
          return;
        }

        // 3. 扁平化存储用户数据（一级访问）
        const userData = {
          ...userInfoRes.data,  // 展开用户信息
          token: loginRes.data,
        };
        localStorage.setItem("xm-user", JSON.stringify(userData));

        // 4. 提示并跳转
        alert('登录成功');
        setTimeout(() => {
          console.log(userData)
          if (this.isRecruiter) {
            if(userData.status === 'TREATED')
              this.$router.push('/employer');
            else if (userData.phone === null)
              this.$router.push('/employerInfo');
            else
              this.$router.push('/firmSelect');
          } else {
            this.$router.push('/front/home');
          }
        }, 500);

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

        const res = await request.post(this.isRecruiter ? '/employer/register' : '/seeker/register', params, {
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
  position: relative; /* 相对定位，用于子元素绝对定位 */
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px; /* 增大标题下边距 */
}

.login-title {
  color: #233a8b; /* 使用主题色 */
  font-size: 28px; /* 增大字体 */
  font-weight: bold;
}

.switch-type {
  text-align: right;
}

.switch-type span {
  color: #233a8b;
  cursor: pointer;
  font-weight: 600; /* 加粗字体 */
  transition: color 0.3s;
}

.switch-type span:hover {
  color: #1c2e6e;
  text-decoration: underline;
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
</style>