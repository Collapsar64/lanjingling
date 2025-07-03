<template>
  <div id="app">
    <div class="manage">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1><i class="fas fa-building"></i> 公司申请</h1>
        <p>填写您的公司信息和相关文件</p>
      </div>

      <!-- 加载状态 -->
      <div v-if="isLoading" class="loading-indicator">
        <i class="fas fa-spinner"></i>
        <p>正在加载行业信息...</p>
      </div>

      <!-- 公司信息表单 -->
      <div v-if="!isLoading" class="firm-info-card">
        <div class="card-header">
          <h2>公司基本信息</h2>
        </div>

        <div class="info-form">
          <div class="form-group">
            <label>公司名称</label>
            <el-input
                v-model="newApplication.firmName"
                placeholder="请输入公司名称"
            />
          </div>

          <div class="form-group">
            <label>所属行业</label>
            <el-select
                v-model="newApplication.industry"
                placeholder="请选择行业"
                clearable
            >
              <el-option
                  v-for="(industry, index) in industryCategories"
                  :key="index"
                  :label="industry"
                  :value="industry"
              />
            </el-select>
          </div>

          <div class="form-group">
            <label>社会信用码</label>
            <el-input
                v-model="newApplication.code"
                placeholder="请输入社会信用代码"
            />
          </div>
        </div>
      </div>

      <!-- 文件管理区域 -->
      <div v-if="!isLoading" class="file-management">
        <h2><i class="fas fa-file-contract"></i> 文件管理</h2>
        <p class="info-note">上传并管理您的营业执照和身份证文件</p>

        <div class="upload-sections">
          <!-- 营业执照上传 -->
          <div class="upload-section">
            <div class="upload-header">
              <i class="fas fa-file-certificate"></i> 营业执照
            </div>
            <div class="upload-box" @click="triggerFileInput('businessLicense')">
              <div v-if="newApplication.businessLicense" class="file-preview">
                <img
                    v-if="isImage(newApplication.businessLicense)"
                    :src="newApplication.businessLicense"
                    class="file-thumbnail"
                    alt="营业执照"
                >
                <div class="file-info">
                  <p>{{ getFileName(newApplication.businessLicense) }}</p>
                </div>
              </div>
              <div v-else class="upload-prompt">
                <i class="fas fa-cloud-upload-alt"></i>
                <p>点击上传营业执照</p>
              </div>
              <input type="file" ref="businessLicenseInput" @change="handleFileUpload($event, 'businessLicense')" hidden>
            </div>
          </div>

          <!-- 身份证正面 -->
          <div class="upload-section">
            <div class="upload-header">
              <i class="fas fa-id-card"></i> 身份证正面
            </div>
            <div class="upload-box" @click="triggerFileInput('frontIdCard')">
              <div v-if="newApplication.frontIdCard" class="file-preview">
                <img
                    v-if="isImage(newApplication.frontIdCard)"
                    :src="newApplication.frontIdCard"
                    class="file-thumbnail"
                    alt="身份证正面"
                >
                <div class="file-info">
                  <p>{{ getFileName(newApplication.frontIdCard) }}</p>
                </div>
              </div>
              <div v-else class="upload-prompt">
                <i class="fas fa-cloud-upload-alt"></i>
                <p>点击上传身份证正面</p>
              </div>
              <input type="file" ref="frontIdCardInput" @change="handleFileUpload($event, 'frontIdCard')" hidden>
            </div>
          </div>

          <!-- 身份证背面 -->
          <div class="upload-section">
            <div class="upload-header">
              <i class="fas fa-id-card"></i> 身份证背面
            </div>
            <div class="upload-box" @click="triggerFileInput('backIdCard')">
              <div v-if="newApplication.backIdCard" class="file-preview">
                <img
                    v-if="isImage(newApplication.backIdCard)"
                    :src="newApplication.backIdCard"
                    class="file-thumbnail"
                    alt="身份证背面"
                >
                <div class="file-info">
                  <p>{{ getFileName(newApplication.backIdCard) }}</p>
                </div>
              </div>
              <div v-else class="upload-prompt">
                <i class="fas fa-cloud-upload-alt"></i>
                <p>点击上传身份证背面</p>
              </div>
              <input type="file" ref="backIdCardInput" @change="handleFileUpload($event, 'backIdCard')" hidden>
            </div>
          </div>
        </div>
      </div>

      <!-- 提交按钮 -->
      <div class="submit-section">
        <el-button
            type="primary"
            @click="submitApplication"
            :loading="submitting"
        >
          <i class="fas fa-paper-plane"></i> 提交申请
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, getCurrentInstance } from 'vue';
import { useRouter } from 'vue-router';
export default {
  name: 'manage',
  setup() {
    const { proxy } = getCurrentInstance();
    const router = useRouter();
    const newApplication = ref({
      firmName: '',
      industry: '',
      code: '',
      businessLicense: '',
      frontIdCard: '',
      backIdCard: ''
    });

    const isLoading = ref(false);
    const submitting = ref(false);
    const industryCategories = ref([]);

    // 获取行业分类数据
    const fetchIndustryCategories = async () => {
      isLoading.value = true;
      try {
        const response = await proxy.$request.get('/industry/categoryMap');
        if (response?.code === '200' && response.data) {
          industryCategories.value = Object.keys(response.data);
        } else {
          throw new Error(response?.msg || '获取行业分类失败');
        }
      } catch (error) {
        console.error('获取行业分类失败:', error);
        industryCategories.value = [
          '互联网', '金融', '教育', '医疗', '建筑',
          '交通物流与运输', '建筑业', '医疗与社区服务',
          '游戏代练', '农林渔牧', '制造业', '能源与公用事业', '维修与技术服务'
        ];
      } finally {
        isLoading.value = false;
      }
    };

    // 获取当前登录用户信息
    const fetchCurrentUser = () => {
      try {
        const userData = localStorage.getItem("xm-user");
        if (!userData) {
          throw new Error('localStorage中没有找到用户信息');
        }
        return JSON.parse(userData);
      } catch (error) {
        proxy.$message.error('获取用户信息失败');
        return null;
      }
    };

    // 提交申请
    const submitApplication = async () => {
      const user = fetchCurrentUser();
      if (!user || !user.employerId) {
        proxy.$message.error('未获取到用户ID，无法提交申请');
        return;
      }

      // 验证必填字段
      if (!newApplication.value.firmName) {
        proxy.$message.error('请填写公司名称');
        return;
      }
      if (!newApplication.value.industry) {
        proxy.$message.error('请选择所属行业');
        return;
      }
      if (!newApplication.value.businessLicense) {
        proxy.$message.error('请上传营业执照');
        return;
      }
      if (!newApplication.value.frontIdCard || !newApplication.value.backIdCard) {
        proxy.$message.error('请上传身份证正反面');
        return;
      }

      submitting.value = true;
      try {
        const applicationData = {
          ...newApplication.value,
          employerId: user.employerId,
          status: 'SENT'
        };

        const response = await proxy.$request.post('/firmApplication/add', applicationData);
        if (response?.code === '200') {
          proxy.$message.success('公司申请提交成功');
          router.push("/firmApply")
          // 重置表单
          newApplication.value = {
            firmName: '',
            industry: '',
            code: '',
            businessLicense: '',
            frontIdCard: '',
            backIdCard: ''
          };
        } else {
          throw new Error(response?.msg || '提交申请失败');
        }
      } catch (error) {
        proxy.$message.error(error.message || '提交申请失败');
      } finally {
        submitting.value = false;
      }
    };

    // 文件处理
    const triggerFileInput = (type) => {
      proxy.$refs[`${type}Input`]?.click();
    };

    const handleFileUpload = async (event, fileType) => {
      const file = event.target.files[0];
      if (!file) return;

      try {
        const formData = new FormData();
        formData.append('file', file);

        const response = await proxy.$request.post('/files/upload', formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });

        if (response?.code === '200') {
          newApplication.value[fileType] = response.data || response.result || response.url;
          proxy.$message.success('文件上传成功');
        } else {
          throw new Error(response?.msg || '文件上传失败');
        }
      } catch (error) {
        proxy.$message.error(error.message || '文件上传失败');
      } finally {
        event.target.value = '';
      }
    };

    const getFileName = url => url?.split('/').pop() || '';

    const isImage = url => {
      if (!url) return false;
      const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp'];
      return imageExtensions.some(ext => url.toLowerCase().endsWith(ext));
    };

    // 初始化
    onMounted(() => {
      fetchIndustryCategories();
    });

    return {
      newApplication,
      isLoading,
      submitting,
      industryCategories,
      submitApplication,
      triggerFileInput,
      handleFileUpload,
      getFileName,
      isImage
    };
  }
};
</script>

<style scoped>
.manage {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px;
  background-color: #f7f9fc;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  padding-bottom: 25px;
  border-bottom: 1px solid #e1e5eb;
}

.page-header h1 {
  font-size: 2.2rem;
  color: #2c3e50;
  margin-bottom: 12px;
  font-weight: 600;
}

.page-header p {
  color: #6c757d;
  font-size: 1.1rem;
}

.firm-info-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 35px;
  overflow: hidden;
  border: 1px solid #e9ecef;
}

.card-header {
  padding: 22px 25px;
  background-color: #f8f9ff;
  border-bottom: 1px solid #e9ecef;
}

.card-header h2 {
  font-size: 1.5rem;
  color: #2c3e50;
  font-weight: 600;
}

.info-form {
  padding: 25px;
}

.form-group {
  margin-bottom: 25px;
}

.form-group label {
  display: block;
  margin-bottom: 10px;
  font-weight: 500;
  color: #343a40;
}

.file-management {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06);
  padding: 28px;
  margin-bottom: 35px;
  border: 1px solid #e9ecef;
}

.file-management h2 {
  font-size: 1.5rem;
  color: #2c3e50;
  margin-bottom: 12px;
  font-weight: 600;
}

.info-note {
  color: #6c757d;
  margin-bottom: 25px;
  font-size: 0.95rem;
}

.upload-sections {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
}

.upload-section {
  border: 1px solid #e0e6ed;
  border-radius: 10px;
  overflow: hidden;
  transition: all 0.3s ease;
}

.upload-section:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 15px rgba(0, 0, 0, 0.08);
}

.upload-header {
  background-color: #f5f7ff;
  padding: 15px;
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 1px solid #e0e6ed;
  font-size: 1.1rem;
}

.upload-box {
  padding: 25px;
  text-align: center;
  cursor: pointer;
  min-height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafbff;
  transition: background 0.3s;
}

.upload-box:hover {
  background: #f4f6ff;
}

.upload-prompt {
  color: #6c757d;
}

.upload-prompt i {
  font-size: 45px;
  margin-bottom: 15px;
  color: #4e73ff;
}

.file-preview {
  width: 100%;
}

.file-preview i {
  font-size: 45px;
  color: #5a67d8;
  margin-bottom: 12px;
}

.file-preview p {
  margin: 12px 0;
  color: #495057;
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 0.95rem;
}

.file-thumbnail {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 10px;
  cursor: pointer;
  border: 1px solid #e0e6ed;
  transition: transform 0.3s ease;
}

.file-thumbnail:hover {
  transform: scale(1.03);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.submit-section {
  text-align: center;
  margin-top: 30px;
}

.submit-section .el-button {
  padding: 12px 24px;
  font-size: 1rem;
}

.submit-section .el-button i {
  margin-right: 8px;
}

.loading-indicator {
  text-align: center;
  padding: 30px;
  color: #606266;
}

.loading-indicator i {
  font-size: 24px;
  margin-bottom: 15px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>