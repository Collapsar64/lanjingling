<template>
  <div class="app-container">
    <div class="card">
      <header class="header">
        <h1>公司信息管理</h1>
      </header>

      <form @submit.prevent="updateCompanyInfo" class="company-form">
        <!-- Logo上传区域（已修复v-if/v-else问题） -->
        <div class="form-group logo-upload">
          <label>公司Logo:</label>
          <div class="logo-container">
            <!-- 添加了v-if条件判断 -->
            <img
                v-if="company.logoUrl"
                :src="company.logoUrl"
                alt="公司Logo"
                class="logo-preview"
            />
            <div v-else class="logo-placeholder">暂无Logo</div>
            <div class="upload-actions">
              <input
                  type="file"
                  id="logoUpload"
                  ref="logoInput"
                  accept="image/*"
                  @change="handleLogoUpload"
                  class="file-input"
                  hidden
              />
              <button type="button" class="btn upload-btn" @click="triggerFileInput">
                {{ company.logoUrl ? '更换Logo' : '上传Logo' }}
              </button>
              <button
                  v-if="company.logoUrl"
                  type="button"
                  class="btn remove-btn"
                  @click="removeLogo"
              >
                移除
              </button>
            </div>
          </div>
        </div>

        <!-- 其他表单字段 -->
        <div class="form-group">
          <label for="firmName">公司名称:</label>
          <input type="text" id="firmName" v-model="company.firmName" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="type">公司类型:</label>
          <input type="text" id="type" v-model="company.type" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="address">公司地址:</label>
          <input type="text" id="address" v-model="company.address" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="phone">联系电话:</label>
          <input type="text" id="phone" v-model="company.phone" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="industry">所属行业:</label>
          <input type="text" id="industry" v-model="company.industry" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="introduction">公司简介:</label>
          <textarea id="introduction" v-model="company.introduction" required class="form-control"></textarea>
        </div>

        <button type="submit" class="btn submit-btn">保存更改</button>
      </form>

      <div v-if="errorMessage" class="error-message">
        {{ errorMessage }}
      </div>

      <div v-if="successMessage" class="success-message">
        {{ successMessage }}
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, getCurrentInstance } from 'vue';

export default {
  name: "ManageFirmView",
  setup() {
    const { proxy } = getCurrentInstance();

    // 公司信息模型
    const company = ref({
      firmId: null,
      firmName: '',
      type: '',
      address: '',
      phone: '',
      industry: '',
      introduction: '',
      logoUrl: ''
    });

    // 错误和成功消息
    const errorMessage = ref('');
    const successMessage = ref('');
    const logoInput = ref(null);

    // 获取雇主ID
    const fetchEmployerId = () => {
      const user = JSON.parse(localStorage.getItem("xm-user") || '{}');
      if (!user.employerId) {
        throw new Error('未获取到用户ID，请重新登录');
      }
      return user.employerId;
    };

    // 通过 employerId 获取 firmId
    const getFirmIdByEmployerId = async (employerId) => {
      try {
        const res = await proxy.$request.get(`/employer/get?employerId=${employerId}`);
        if (res.code === '200') {
          return res.data.firmId;
        } else {
          throw new Error(res.msg || '获取 firmId 失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('获取 firmId 出错:', error);
        return null;
      }
    };

    // 通过 firmId 获取公司信息
    const getCompanyInfoByFirmId = async (firmId) => {
      try {
        const res = await proxy.$request.get(`/firm/get?firmId=${firmId}`);
        if (res.code === '200') {
          return res.data;
        } else {
          throw new Error(res.msg || '获取公司信息失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('获取公司信息出错:', error);
        return null;
      }
    };

    // 初始化公司信息
    const initializeCompanyInfo = async () => {
      try {
        const employerId = fetchEmployerId();
        const firmId = await getFirmIdByEmployerId(employerId);
        if (firmId) {
          const info = await getCompanyInfoByFirmId(firmId);
          if (info) {
            company.value = {
              firmId: firmId,
              firmName: info.firmName,
              type: info.type,
              address: info.address,
              phone: info.phone,
              industry: info.industry,
              introduction: info.introduction,
              logoUrl: info.logoUrl || ''
            };
          }
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('初始化公司信息出错:', error);
      }
    };

    // 更新公司信息
    const updateCompanyInfo = async () => {
      errorMessage.value = '';
      successMessage.value = '';

      try {
        const res = await proxy.$request.put(`/firm/update?firmId=${company.value.firmId}`, company.value);

        if (res.code === '200') {
          successMessage.value = '公司信息更新成功！';
          setTimeout(() => {
            successMessage.value = '';
          }, 3000);
        } else {
          throw new Error(res.msg || '更新失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('更新公司信息出错:', error);
      }
    };

    // 触发文件选择对话框
    const triggerFileInput = () => {
      logoInput.value.click();
    };

    // 处理Logo上传
    const handleLogoUpload = async (event) => {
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
          company.value.logoUrl = res.data;
          successMessage.value = 'Logo上传成功';
        } else {
          throw new Error(res.msg || '上传失败');
        }
      } catch (error) {
        errorMessage.value = '上传失败: ' + error.message;
        console.error('上传Logo出错:', error);
      } finally {
        event.target.value = '';
      }
    };

    // 移除Logo
    const removeLogo = () => {
      company.value.logoUrl = '';
      successMessage.value = 'Logo已移除';
    };

    // 在组件挂载时初始化公司信息
    onMounted(() => {
      initializeCompanyInfo();
    });

    return {
      company,
      errorMessage,
      successMessage,
      logoInput,
      updateCompanyInfo,
      triggerFileInput,
      handleLogoUpload,
      removeLogo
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
  background: linear-gradient(135deg, #f0f4f8 0%, #dfe9f3 100%);
  padding: 20px;
  font-family: 'Segoe UI', 'Microsoft YaHei', sans-serif;
}

.card {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  width: 90%;
  max-width: 600px;
  padding: 20px;
}

.header {
  text-align: center;
  margin-bottom: 20px;
}

.company-form {
  display: flex;
  flex-direction: column;
}

.form-group {
  margin-bottom: 15px;
}

.form-group.logo-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
}

.logo-preview {
  width: 120px;
  height: 120px;
  object-fit: contain;
  border-radius: 8px;
  margin-bottom: 10px;
  border: 1px solid #e1e4e8;
  background-color: #f8f9fa;
}

.logo-placeholder {
  width: 120px;
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px dashed #cbd5e1;
  border-radius: 8px;
  background-color: #f8f9fa;
  color: #94a3b8;
  margin-bottom: 10px;
}

.upload-actions {
  display: flex;
  gap: 10px;
  margin-top: 5px;
}

.upload-btn {
  background: #3b82f6;
  color: white;
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.remove-btn {
  background: #ef4444;
  color: white;
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #334155;
}

.form-control {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-control:focus {
  border-color: #3b82f6;
  outline: none;
}

textarea.form-control {
  min-height: 100px;
  resize: vertical;
}

.btn {
  padding: 10px 15px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.submit-btn {
  background: #10b981;
  color: white;
  padding: 12px 20px;
  font-size: 16px;
  margin-top: 10px;
}

.submit-btn:hover {
  background: #059669;
}

.upload-btn:hover {
  background: #2563eb;
}

.remove-btn:hover {
  background: #dc2626;
}

.error-message {
  margin-top: 15px;
  padding: 10px;
  color: #ef4444;
  background: #fef2f2;
  border-radius: 6px;
  text-align: center;
}

.success-message {
  margin-top: 15px;
  padding: 10px;
  color: #10b981;
  background: #ecfdf5;
  border-radius: 6px;
  text-align: center;
}
</style>
