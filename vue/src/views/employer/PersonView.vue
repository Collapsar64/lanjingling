<template>
  <div class="app-container">
    <div class="card">
      <header class="header">
        <h1><i class="fas fa-user"></i> 个人信息管理</h1>
      </header>

      <form @submit.prevent="updateInfo" class="profile-form">
        <!-- 头像上传区域 -->
        <div class="form-group avatar-upload">
          <label>个人头像:</label>
          <div class="avatar-container">
            <img v-if="employer.avatarUrl" :src="employer.avatarUrl" class="avatar-preview">
            <div v-else class="avatar-placeholder">
              <i class="fas fa-user-circle"></i>
            </div>
            <div class="upload-actions">
              <input
                  type="file"
                  id="avatarUpload"
                  ref="avatarInput"
                  accept="image/*"
                  @change="handleAvatarUpload"
                  class="file-input"
                  hidden
              />
              <button type="button" class="btn upload-btn" @click="triggerFileInput">
                {{ employer.avatarUrl ? '更换头像' : '上传头像' }}
              </button>
              <button
                  v-if="employer.avatarUrl"
                  type="button"
                  class="btn remove-btn"
                  @click="removeAvatar"
              >
                移除
              </button>
            </div>
          </div>
        </div>

        <!-- 个人信息字段 -->
        <div class="form-group">
          <label for="realName">真实姓名:</label>
          <input type="text" id="realName" v-model="employer.realName" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="phone">联系电话:</label>
          <input type="tel" id="phone" v-model="employer.phone" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="email">电子邮箱:</label>
          <input type="email" id="email" v-model="employer.email" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="gender">性别:</label>
          <select id="gender" v-model="employer.gender" required class="form-control">
            <option value="male">男</option>
            <option value="female">女</option>
          </select>
        </div>

        <div class="form-group">
          <label for="position">职位:</label>
          <input type="text" id="position" v-model="employer.position" required class="form-control" disabled/>
        </div>

        <div class="form-group">
          <label for="firmName">所属公司:</label>
          <input type="text" id="firmName" v-model="employer.firmName" readonly class="form-control readonly-field" />
        </div>

        <button type="submit" class="btn submit-btn">保存更改</button>
      </form>

      <!-- 消息提示 -->
      <div v-if="errorMessage" class="error-message">
        <i class="fas fa-exclamation-circle"></i> {{ errorMessage }}
      </div>

      <div v-if="successMessage" class="success-message">
        <i class="fas fa-check-circle"></i> {{ successMessage }}
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, getCurrentInstance } from 'vue';

export default {
  name: "PersonView",
  setup() {
    const { proxy } = getCurrentInstance();

    // 雇主信息模型
    const employer = ref({
      employerId: null,
      realName: '',
      avatarUrl: '',
      phone: '',
      email: '',
      gender: 'male',
      position: '',
      firmId: null,
      firmName: ''
    });

    // 错误和成功消息
    const errorMessage = ref('');
    const successMessage = ref('');
    const avatarInput = ref(null);

    // 获取公司信息
    const getCompanyInfo = async (firmId) => {
      if (!firmId) {
        employer.value.firmName = "未关联公司";
        return;
      }

      try {
        const res = await proxy.$request.get(`/firm/get?firmId=${firmId}`);

        if (res.code === '200') {
          employer.value.firmName = res.data.firmName || "未知公司名称";
        } else {
          throw new Error(res.msg || '获取公司信息失败');
        }
      } catch (error) {
        employer.value.firmName = "获取公司信息失败";
        console.error('获取公司信息出错:', error);
      }
    };

    // 获取当前用户信息
    const fetchEmployerInfo = async () => {
      try {
        const res = await proxy.$request.get('/employer/get');

        if (res.code === '200') {
          const data = res.data;
          employer.value = {
            employerId: data.employerId,
            realName: data.realName || '',
            avatarUrl: data.avatarUrl || '',
            phone: data.phone || '',
            email: data.email || '',
            gender: data.gender || 'male',
            position: data.position || '',
            firmId: data.firmId || null,
            firmName: "正在加载..."
          };

          // 获取公司信息
          await getCompanyInfo(data.firmId);
        } else {
          throw new Error(res.msg || '获取个人信息失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('获取个人信息出错:', error);
      }
    };

    // 更新个人信息
    const updateInfo = async () => {
      errorMessage.value = '';
      successMessage.value = '';

      try {
        // 创建更新对象，只包含需要更新的字段
        const updateData = {
          employerId: employer.value.employerId,
          realName: employer.value.realName,
          phone: employer.value.phone,
          email: employer.value.email,
          gender: employer.value.gender,
          position: employer.value.position
        };

        const res = await proxy.$request.put('/employer/update', updateData);

        if (res.code === '200') {
          successMessage.value = '个人信息更新成功！';
          setTimeout(() => {
            successMessage.value = '';
          }, 3000);
        } else {
          throw new Error(res.msg || '更新失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('更新个人信息出错:', error);
      }
    };

    // 触发文件选择对话框
    const triggerFileInput = () => {
      avatarInput.value.click();
    };

    // 处理头像上传
    const handleAvatarUpload = async (event) => {
      const file = event.target.files[0];
      if (!file) return;

      if (!file.type.match('image.*')) {
        errorMessage.value = '请选择图片文件';
        return;
      }

      if (file.size > 5 * 1024 * 1024) {
        errorMessage.value = '图片大小不能超过5MB';
        return;
      }

      try {
        const formData = new FormData();
        formData.append('file', file);

        const res = await proxy.$request.post('/files/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        if (res.code === '200') {
          employer.value.avatarUrl = res.data;
          successMessage.value = '头像上传成功';

          // 更新账户头像
          await updateAvatar(res.data);
        } else {
          throw new Error(res.msg || '上传失败');
        }
      } catch (error) {
        errorMessage.value = '上传失败: ' + error.message;
        console.error('上传头像出错:', error);
      } finally {
        event.target.value = '';
      }
    };

    // 更新头像到账户信息
    const updateAvatar = async (avatarUrl) => {
      try {
        const updateData = {
          employerId: employer.value.employerId,
          avatarUrl: avatarUrl
        };

        await proxy.$request.put('/employer/update', updateData);
      } catch (error) {
        console.error('更新头像出错:', error);
      }
    };

    // 移除头像
    const removeAvatar = async () => {
      try {
        employer.value.avatarUrl = '';
        successMessage.value = '头像已移除';

        // 更新账户信息，移除头像
        const updateData = {
          employerId: employer.value.employerId,
          avatarUrl: ''
        };

        await proxy.$request.put('/employer/update', updateData);
      } catch (error) {
        console.error('移除头像出错:', error);
      }
    };

    // 在组件挂载时获取个人信息
    onMounted(() => {
      fetchEmployerInfo();
    });

    return {
      employer,
      errorMessage,
      successMessage,
      avatarInput,
      updateInfo,
      triggerFileInput,
      handleAvatarUpload,
      removeAvatar
    };
  }
};
</script>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4efe9 100%);
  padding: 20px;
  font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
}

.card {
  background: #fff;
  border-radius: 15px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  width: 90%;
  max-width: 650px;
  padding: 25px 30px;
  position: relative;
  transition: all 0.3s ease;
}

.card:hover {
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.15);
}

.header {
  text-align: center;
  margin-bottom: 25px;
  position: relative;
}

.header h1 {
  color: #2c3e50;
  font-size: 28px;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.header::after {
  content: '';
  display: block;
  width: 60px;
  height: 4px;
  background: linear-gradient(to right, #3498db, #2ecc71);
  border-radius: 2px;
  margin: 15px auto 0;
}

.profile-form {
  display: flex;
  flex-direction: column;
}

.form-group {
  margin-bottom: 22px;
}

.form-group label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  color: #34495e;
  font-size: 16px;
}

.form-control {
  width: 100%;
  padding: 12px 18px;
  border: 1px solid #e1e5eb;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.3s;
  background: #f8f9fa;
}

.form-control:focus {
  border-color: #3498db;
  outline: none;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
  background: #fff;
}

.readonly-field {
  background-color: #f0f4f8;
  color: #6c757d;
  cursor: not-allowed;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 25px;
}

.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
}

.avatar-preview {
  width: 140px;
  height: 140px;
  object-fit: cover;
  border-radius: 50%;
  margin-bottom: 15px;
  border: 5px solid #f0f7ff;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.avatar-preview:hover {
  transform: scale(1.05);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}

.avatar-placeholder {
  width: 140px;
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 2px dashed #b0c4de;
  border-radius: 50%;
  background-color: #f8f9fa;
  color: #7f8c8d;
  margin-bottom: 15px;
  font-size: 60px;
  color: #3498db;
}

.upload-actions {
  display: flex;
  gap: 15px;
  margin-top: 10px;
}

.btn {
  padding: 10px 20px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.upload-btn {
  background: linear-gradient(to right, #3498db, #38a1db);
  color: white;
}

.upload-btn:hover {
  background: linear-gradient(to right, #2980b9, #3498db);
  transform: translateY(-2px);
  box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15);
}

.remove-btn {
  background: linear-gradient(to right, #e74c3c, #e84339);
  color: white;
}

.remove-btn:hover {
  background: linear-gradient(to right, #c0392b, #e74c3c);
  transform: translateY(-2px);
  box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15);
}

.submit-btn {
  background: linear-gradient(to right, #2ecc71, #27ae60);
  color: white;
  padding: 14px 25px;
  font-size: 16px;
  font-weight: 600;
  margin-top: 15px;
  width: 100%;
  border-radius: 8px;
  transition: all 0.4s;
}

.submit-btn:hover {
  background: linear-gradient(to right, #27ae60, #219653);
  transform: translateY(-3px);
  box-shadow: 0 8px 15px rgba(46, 204, 113, 0.3);
}

.submit-btn:active {
  transform: translateY(0);
}

.error-message {
  margin-top: 20px;
  padding: 15px;
  color: #e74c3c;
  background: #fdecea;
  border-radius: 8px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-weight: 500;
}

.success-message {
  margin-top: 20px;
  padding: 15px;
  color: #27ae60;
  background: #e9f9ef;
  border-radius: 8px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-weight: 500;
}

@media (max-width: 768px) {
  .card {
    padding: 20px;
    width: 95%;
  }

  .avatar-preview, .avatar-placeholder {
    width: 120px;
    height: 120px;
  }

  .header h1 {
    font-size: 24px;
  }

  .form-control {
    padding: 10px 15px;
    font-size: 15px;
  }
}
</style>
