<template>
  <div class="login-container">
    <div class="login-box">
      <div class="header">
        <h2 class="login-title">管理员登录</h2>
      </div>

      <form @submit.prevent="handleLogin">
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

        <button type="submit" class="submit-btn">
          登录
        </button>
      </form>
    </div>
  </div>
</template>

<script>
import request from "@/utils/request";

export default {
  name: "AdminLoginView",
  data() {
    return {
      form: {
        username: '',
        password: ''
      }
    }
  },
  methods: {
    async handleLogin() {
      try {
        localStorage.removeItem("xm-user");

        const params = new URLSearchParams();
        params.append('loginId', this.form.username);
        params.append('password', this.form.password);

        // 调用管理员登录接口
        const loginRes = await request.post('/admin/login', params, {
          headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
        });

        if (loginRes.code !== '200') {
          console.warn('⚠️ 登录失败: ', loginRes.msg);
          alert(loginRes.msg);
          return;
        }
        localStorage.setItem("xm-user", JSON.stringify({ token: loginRes.data }));
        // 登录成功后获取管理员信息
        const adminInfoRes = await request.get('/admin/get', {
        });

        if (adminInfoRes.code !== '200') {
          console.warn('⚠️ 获取管理员信息失败: ', adminInfoRes.msg);
          alert('获取管理员信息失败: ' + adminInfoRes.msg);
          return;
        }

        // 存储信息
        const adminData = {
          ...adminInfoRes.data,
          token: loginRes.data
        };

        localStorage.setItem("xm-user", JSON.stringify(adminData));

        alert('登录成功');
        setTimeout(() => {
          this.$router.push('/admin');
        }, 500);

      } catch (error) {
        console.error('❌ 登录失败异常:', error);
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
  padding: 20px;
}

.login-box {
  width: 90%;
  max-width: 500px;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 0 30px rgba(0, 0, 0, 0.15);
  margin: 20px auto;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.login-title {
  color: #233a8b;
  font-size: 28px;
  font-weight: bold;
}

.form-group {
  margin-bottom: 30px;
}

.form-group label {
  display: block;
  margin-bottom: 12px;
  font-weight: 600;
  font-size: 16px;
  color: #555;
}

.form-group input {
  width: 100%;
  padding: 15px;
  border: 2px solid #ddd;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-group input:focus {
  border-color: #233a8b;
  outline: none;
}

.submit-btn {
  width: 100%;
  padding: 16px;
  background-color: #233a8b;
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 18px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s;
  margin-top: 10px;
}

.submit-btn:hover {
  background-color: #1c2e6e;
}
</style>
