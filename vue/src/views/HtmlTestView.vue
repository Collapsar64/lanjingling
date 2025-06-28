<script>
export default {
  name: "HtmlTestView",
  data() {
    return {
      token: 'empty',
      form: {
        loginId: '',  // 建议通过表单输入绑定
        password: ''
      }
    }
  },
  mounted() {
    // 测试用：模拟表单输入（实际项目应通过用户输入）
    this.form.loginId = '17737829232';
    this.form.password = '123456';

    this.login();
  },
  methods: {
    async login() {
      try {
        const params = new URLSearchParams();
        params.append('loginId', this.form.loginId);
        params.append('password', this.form.password);

        const res = await this.$request.post('/seeker/login', params, {
          headers: {
            'Content-Type': 'application/x-www-form-urlencoded'
          }
        });

        if (res.code === '200') {
          localStorage.setItem("xm-user", JSON.stringify({ token: res.data }));
          this.token = JSON.stringify(res.data);  // 转为字符串便于显示
          this.$message.success('登录成功');
          setTimeout(() => {
            // 跳转逻辑
          }, 500);
        } else {
          this.$message.error(res.msg);
        }
      } catch (error) {
        console.error('登录失败:', error);
        this.$message.error('请求异常: ' + (error.response?.data?.msg || error.message));
      }
    }
  }
}
</script>

<template>
  <div>
    <h3>Token 数据：</h3>
    <pre>{{ token }}</pre>  <!-- 使用 pre 标签保持 JSON 格式 -->
  </div>
</template>

<style scoped>
pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  background: #f5f5f5;
  padding: 10px;
  border-radius: 4px;
}
</style>