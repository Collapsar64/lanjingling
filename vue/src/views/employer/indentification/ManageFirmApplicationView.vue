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
        <p>正在加载申请信息...</p>
      </div>

      <el-button type="primary" plain style="margin-bottom: 10px" @click="jumpPage('/firmSelect')">返回公司员工认证</el-button>
      <el-button v-if="application.status === 'PASSED'" type="success" plain style="margin-bottom: 10px" @click="jumpPage('/employer')">前往工作区</el-button>
      <!-- 申请信息卡片 -->
      <div v-if="!isLoading" class="firm-info-card">
        <div class="card-header">
          <h2>公司基本信息</h2>
          <button v-if="application.status === 'SENT'" class="btn btn-edit" @click="openEditModal">
            <i class="fas fa-edit"></i> 编辑信息
          </button>
        </div>

        <div class="info-grid">
          <div class="info-item">
            <label>申请 ID:</label>
            <span>{{ application.id || '无' }}</span>
          </div>
          <div class="info-item">
            <label>公司名称:</label>
            <span>{{ application.firmName || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>所属行业:</label>
            <span>{{ application.industry || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>申请状态:</label>
            <!-- 应用状态样式 -->
            <span :class="['status', statusClass]">
              {{ getStatusText(application.status) || '无' }}
            </span>
          </div>
          <div class="info-item">
            <label>社会信用码:</label>
            <span>{{ application.code || '无' }}</span>
          </div>
        </div>
      </div>

      <!-- 文件管理区域 -->
      <div v-if="!isLoading && application.status === 'SENT'" class="file-management">
        <h2><i class="fas fa-file-contract"></i> 文件管理</h2>
        <p class="info-note">上传并管理您的营业执照和身份证文件</p>

        <div class="upload-sections">
          <!-- 营业执照上传 -->
          <div class="upload-section">
            <div class="upload-header">
              <i class="fas fa-file-certificate"></i> 营业执照
            </div>
            <div class="upload-box" @click="triggerFileInput('businessLicense')">
              <div v-if="application.businessLicense" class="file-preview">
                <img
                    v-if="isImage(application.businessLicense)"
                    :src="application.businessLicense"
                    class="file-thumbnail"
                    alt="营业执照"
                >
                <div class="file-info">
                  <p>{{ getFileName(application.businessLicense) }}</p>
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
              <div v-if="application.frontIdCard" class="file-preview">
                <img
                    v-if="isImage(application.frontIdCard)"
                    :src="application.frontIdCard"
                    class="file-thumbnail"
                    alt="身份证正面"
                >
                <div class="file-info">
                  <p>{{ getFileName(application.frontIdCard) }}</p>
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
              <div v-if="application.backIdCard" class="file-preview">
                <img
                    v-if="isImage(application.backIdCard)"
                    :src="application.backIdCard"
                    class="file-thumbnail"
                    alt="身份证背面"
                >
                <div class="file-info">
                  <p>{{ getFileName(application.backIdCard) }}</p>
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

      <!-- 编辑模态框 -->
      <div v-if="showEditModal" class="edit-modal" @click.self="closeEditModal">
        <div class="modal-content" @click.stop>
          <div class="modal-header">
            <h2>编辑公司信息</h2>
          </div>

          <div class="modal-body">
            <div class="form-group">
              <label>公司名称</label>
              <el-input type="text" v-model="editingApplication.firmName"/>
            </div>

            <div class="form-group">
              <label>所属行业</label>
              <el-select v-model="editingApplication.industry">
                <el-option v-for="(industry, index) in industryCategories"
                        :key="index"
                        :value="industry">
                  {{ industry }}
                </el-option>
              </el-select>
            </div>

            <div class="form-group">
              <label>社会信用码</label>
              <el-input type="text" v-model="editingApplication.code" />
            </div>
          </div>

          <div class="modal-footer">
            <el-button @click="closeEditModal">取消</el-button>
            <el-button type="primary" @click="saveApplication">保存更改</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, getCurrentInstance, computed } from 'vue';
import {useRouter} from "vue-router";

export default {
  name: 'manage',
  setup() {
    const { proxy } = getCurrentInstance();
    const router = useRouter();
    const application = ref({});
    const showEditModal = ref(false);
    const editingApplication = ref({});
    const currentUser = ref({});
    const isLoading = ref(false);
    const errorMessage = ref('');
    const industryCategories = ref([]);

    // 计算状态样式类
    const statusClass = computed(() => {
      if (!application.value.status) return '';

      const status = application.value.status.toLowerCase();
      if (status === 'passed' || status === 'passed') return 'status-passed';
      if (status === 'rejected' || status === 'rejected') return 'status-rejected';
      return 'status-sent';
    });

    const jumpPage = async(path) => {
        router.push(path);
    }

    // 获取当前登录用户信息
    const fetchCurrentUser = () => {
      try {
        const userData = localStorage.getItem("xm-user");
        if (!userData) {
          throw new Error('localStorage中没有找到用户信息');
        }

        const user = JSON.parse(userData);

        // 确保用户信息包含必要的ID字段
        if (!user.id && !user.employerId) {
          throw new Error('用户信息中缺少ID字段');
        }

        // 优先使用employerId作为用户ID
        if (user.employerId) {
          user.id = user.employerId;
        }

        currentUser.value = user;
        return user;
      } catch (error) {
        errorMessage.value = error.message;
        proxy.$message.error(error.message || '获取用户信息失败');
        return null;
      }
    };

    // 获取行业分类数据
    const fetchIndustryCategories = async () => {
      try {
        const response = await proxy.$request.get('/industry/categoryMap');
        if (response?.code === '200' && response.data) {
          // 只获取第一级分类（字典的键）
          industryCategories.value = Object.keys(response.data);
        } else {
          throw new Error(response?.msg || '获取行业分类失败');
        }
      } catch (error) {
        console.error('获取行业分类失败:', error);
        // 设置默认分类作为后备
        industryCategories.value = [
          '互联网', '金融', '教育', '医疗', '建筑',
          '交通物流与运输', '建筑业', '医疗与社区服务',
          '游戏代练', '农林渔牧', '制造业', '能源与公用事业', '维修与技术服务'
        ];
      }
    };

    // 创建新申请
    const createNewApplication = async () => {
      const user = fetchCurrentUser();
      if (!user || !user.id) {
        proxy.$message.error('未获取到用户ID，无法创建新申请');
        return;
      }
      const newApp = {
        employerId: user.id,
        status: 'sent',
        firmName: user.firmName || '新公司',
        industry: user.industry || '互联网',
        businessLicense: '',
        frontIdCard: '',
        backIdCard: '',
        code: ''
      };

      try {
        const response = await proxy.$request.post('/firmApplication/add', newApp);
        if (response?.code === 200 || response?.code === '200') {
          let newApplication;
          if (typeof response.data === 'object' && response.data.id) {
            newApplication = response.data;
          } else if (typeof response.data === 'number' || typeof response.data === 'string') {
            const detailResponse = await proxy.$request.get(`/firmApplication/get/${response.data}`);
            if (detailResponse?.code === 200 || detailResponse?.code === '200') {
              newApplication = detailResponse.data;
            } else {
              throw new Error('获取申请详情失败: ' + (detailResponse?.msg || '无错误信息'));
            }
          }
          if (newApplication) {
            application.value = newApplication;
            proxy.$message.success('公司申请创建成功');
          } else {
            throw new Error('无法解析新申请数据');
          }
        } else {
          throw new Error(response?.msg || '创建申请失败');
        }
      } catch (error) {
        proxy.$message.error(error.message || '创建申请失败，请稍后重试');
      }
    };

    // 获取公司申请信息
    const fetchApplication = async () => {
      isLoading.value = true;
      errorMessage.value = '';

      try {
        // 获取当前用户信息
        const user = fetchCurrentUser();
        if (!user || !user.id) {
          throw new Error('未获取到用户ID，无法获取申请信息');
        }

        // 获取所有申请记录
        const listResponse = await proxy.$request.get('/firmApplication/list');

        if ((listResponse?.code === 200 || listResponse?.code === '200') && Array.isArray(listResponse.data)) {
          // 过滤当前用户的申请记录
          const userApplications = listResponse.data.filter(app => {
            return app.employerId == user.id;
          });

          if (userApplications.length > 0) {
            // 按ID降序排序获取最新申请
            userApplications.sort((a, b) => b.id - a.id);
            application.value = userApplications[0];
          } else {
            // 没有申请记录时创建新申请
            await createNewApplication();
          }
        } else {
          throw new Error(listResponse?.msg || '获取申请信息失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        proxy.$message.error('获取申请信息失败: ' + error.message);
      } finally {
        isLoading.value = false;
      }
    };

    // 状态文本转换
    const getStatusText = status => {
      if (!status) return '';

      const statusMap = {
        'passed': '已通过',
        'rejected': '已拒绝',
        'sent': '已提交',
        'PASSED': '已通过',
        'REJECTED': '已拒绝',
        'SENT': '已提交'
      };
      return statusMap[status] || status;
    };

    const getFileName = url => url?.split('/').pop() || '';

    // 模态框控制
    const openEditModal = () => {
      editingApplication.value = {
        ...application.value,
        industry: application.value.industry || '' // 确保industry有值
      };
      showEditModal.value = true;

    };

    const closeEditModal = () => {
      showEditModal.value = false;
    };

    // 保存申请更改
    const saveApplication = async () => {
      try {
        const response = await proxy.$request.put('/firmApplication/update', {
          id: editingApplication.value.id,
          firmName: editingApplication.value.firmName,
          industry: editingApplication.value.industry,
          code: editingApplication.value.code,
        });

        if (response?.code === '200') {
          Object.assign(application.value, {
            firmName: editingApplication.value.firmName,
            industry: editingApplication.value.industry
          });
          proxy.$message.success('公司信息更新成功');
        } else {
          throw new Error(response?.msg || '更新失败');
        }
      } catch (error) {
        proxy.$message.error(error.message || '更新公司信息失败');
      } finally {
        closeEditModal();
      }
    };

    // 文件处理
    const triggerFileInput = (type) => {
      proxy.$refs[`${type}Input`]?.click();
    };

    const handleFileUpload = async (event, fileType) => {
      if (application.value.status !== 'SENT') {
        proxy.$message.warning('当前申请状态不可修改文件');
        return;
      }

      const file = event.target.files[0];
      if (!file) return;

      try {
        // 验证申请ID是否有效
        if (!application.value.id) {
          proxy.$message.error('申请ID无效，无法保存文件');
          return;
        }

        const formData = new FormData();
        formData.append('file', file);

        const uploadResponse = await proxy.$request.post('/files/upload', formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        });

        if (uploadResponse?.code === 200 || uploadResponse?.code === '200' || uploadResponse?.status === 200) {
          const updateData = {
            id: application.value.id,
            [fileType]: uploadResponse.data || uploadResponse.result || uploadResponse.url
          };

          const updateResponse = await proxy.$request.put('/firmApplication/update', updateData);

          const isUpdateSuccess = (
              (updateResponse?.code === 200 || updateResponse?.code === '200') ||
              (updateResponse?.status === 200) ||
              (updateResponse?.success === true)
          );

          if (isUpdateSuccess) {
            application.value[fileType] = updateData[fileType];
            proxy.$message.success('文件上传并保存成功');
          } else {
            const updateMsg = updateResponse?.msg || updateResponse?.message || '更新操作完成';

            if (updateMsg.includes('成功') || updateMsg.includes('success')) {
              application.value[fileType] = updateData[fileType];
              proxy.$message.success(updateMsg);
            } else {
              throw new Error(updateMsg || '文件信息更新失败');
            }
          }
        } else {
          throw new Error(uploadResponse?.msg || uploadResponse?.message || '文件上传失败');
        }
      } catch (error) {
        let errorMsg = error.message || '文件处理失败';
        if (errorMsg.includes('成功') || errorMsg.includes('success')) {
          proxy.$message.success('文件操作完成');
          if (error.response && error.response.data) {
            const data = error.response.data;
            if (data.url || data.data) {
              application.value[fileType] = data.url || data.data;
            }
          }
        } else {
          console.error('文件处理失败:', error);
          proxy.$message.error(errorMsg);
        }
      } finally {
        event.target.value = '';
      }
    };
    const isImage = url => {
      if (!url) return false;
      const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp'];
      return imageExtensions.some(ext => url.toLowerCase().endsWith(ext));
    };

    // 在挂载时初始化数据
    onMounted(() => {
      fetchApplication();
      fetchIndustryCategories();
    });

    return {
      application,
      showEditModal,
      editingApplication,
      currentUser,
      isLoading,
      errorMessage,
      getStatusText,
      getFileName,
      openEditModal,
      closeEditModal,
      saveApplication,
      triggerFileInput,
      handleFileUpload,
      isImage,
      statusClass,
      industryCategories,
      jumpPage,
    };
  }
};
</script>

<style scoped>
.manage {
  max-width: 1200px;
  margin: 0 auto;
  padding: 30px;
  background-color: #f7f9fc; /* 添加浅色背景 */
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  padding-bottom: 25px;
  border-bottom: 1px solid #e1e5eb; /* 更柔和的边框颜色 */
}

.page-header h1 {
  font-size: 2.2rem;
  color: #2c3e50;
  margin-bottom: 12px;
  font-weight: 600; /* 标题加粗 */
}

.page-header p {
  color: #6c757d; /* 更柔和的副标题颜色 */
  font-size: 1.1rem;
}

/* 公司信息卡片样式更新 */
.firm-info-card {
  background: white;
  border-radius: 12px; /* 更大圆角 */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06); /* 更柔和的阴影 */
  margin-bottom: 35px; /* 增加间距 */
  overflow: hidden;
  border: 1px solid #e9ecef; /* 添加边框 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 22px 25px;
  background-color: #f8f9ff; /* 更明亮的头部背景 */
  border-bottom: 1px solid #e9ecef; /* 更柔和的边框 */
}

.card-header h2 {
  font-size: 1.5rem; /* 更大字体 */
  color: #2c3e50;
  font-weight: 600; /* 加粗 */
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 25px; /* 增加间距 */
  padding: 25px;
}

.info-item {
  display: flex;
  border-bottom: 1px dashed #e9ecef; /* 添加分割线 */
  padding-bottom: 12px;
}

.info-item label {
  font-weight: 600;
  color: #495057; /* 更深的标签颜色 */
  min-width: 120px; /* 扩大标签区域 */
}

/* 状态标签优化 */
.status {
  display: inline-block;
  padding: 6px 14px; /* 增大内边距 */
  border-radius: 20px;
  font-size: 0.9rem;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.status-sent {
  background-color: #e3f2fd;
  color: #1976d2;
  border: 1px solid #bbdefb;
}

.status-passed {
  background-color: #e8f5e9;
  color: #388e3c;
  border: 1px solid #c8e6c9;
}

.status-rejected {
  background-color: #ffebee;
  color: #d32f2f;
  border: 1px solid #ffcdd2;
}

/* 文件管理区域更新 */
.file-management {
  background: white;
  border-radius: 12px; /* 更大圆角 */
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.06); /* 更柔和的阴影 */
  padding: 28px; /* 增加内边距 */
  margin-bottom: 35px;
  border: 1px solid #e9ecef; /* 添加边框 */
}

.file-management h2 {
  font-size: 1.5rem; /* 更大字体 */
  color: #2c3e50;
  margin-bottom: 12px;
  font-weight: 600; /* 加粗 */
}

.info-note {
  color: #6c757d; /* 更柔和的描述颜色 */
  margin-bottom: 25px;
  font-size: 0.95rem;
}

.upload-sections {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px; /* 增加间距 */
}

.upload-section {
  border: 1px solid #e0e6ed;
  border-radius: 10px; /* 更大圆角 */
  overflow: hidden;
  transition: all 0.3s ease; /* 添加悬停效果 */
}

.upload-section:hover {
  transform: translateY(-5px); /* 悬停上浮效果 */
  box-shadow: 0 8px 15px rgba(0, 0, 0, 0.08); /* 悬停阴影增强 */
}

.upload-header {
  background-color: #f5f7ff; /* 更明亮的背景 */
  padding: 15px; /* 增大内边距 */
  font-weight: 600;
  color: #2c3e50;
  border-bottom: 1px solid #e0e6ed;
  font-size: 1.1rem; /* 更大字体 */
}

.upload-box {
  padding: 25px; /* 增大内边距 */
  text-align: center;
  cursor: pointer;
  min-height: 160px; /* 增加高度 */
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafbff; /* 更明亮的背景 */
  transition: background 0.3s; /* 添加过渡效果 */
}

.upload-box:hover {
  background: #f4f6ff; /* 悬停背景变化 */
}

.upload-prompt {
  color: #6c757d; /* 更柔和的颜色 */
}

.upload-prompt i {
  font-size: 45px; /* 放大图标 */
  margin-bottom: 15px;
  color: #4e73ff; /* 更新图标颜色 */
}

.file-preview {
  width: 100%;
}

.file-preview i {
  font-size: 45px; /* 放大图标 */
  color: #5a67d8; /* 更新图标颜色 */
  margin-bottom: 12px;
}

.file-preview p {
  margin: 12px 0;
  color: #495057; /* 更深的文本颜色 */
  overflow: hidden;
  text-overflow: ellipsis;
  font-size: 0.95rem;
}

/* 按钮样式优化 */
.btn {
  padding: 9px 18px; /* 增大按钮尺寸 */
  border-radius: 8px; /* 更大圆角 */
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 0.95rem;
}

.btn i {
  margin-right: 8px;
}

.btn-edit {
  background-color: #4e73ff; /* 更明亮的蓝色 */
  color: white;
}

.btn-edit:hover {
  background-color: #3d5ef7;
  box-shadow: 0 4px 8px rgba(78, 115, 255, 0.25); /* 添加悬停阴影 */
}

.btn-cancel {
  background-color: #6c757d;
  color: white;
}

.btn-cancel:hover {
  background-color: #5a6268;
  box-shadow: 0 4px 8px rgba(108, 117, 125, 0.2);
}

.btn-save {
  background-color: #4e73ff;
  color: white;
  box-shadow: 0 2px 5px rgba(78, 115, 255, 0.2);
}

.btn-save:hover {
  background-color: #3d5ef7;
  box-shadow: 0 4px 8px rgba(78, 115, 255, 0.3);
}

.edit-modal {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background: white;
  border-radius: 15px;
  max-width: 550px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
  animation: modalAppear 0.3s ease-out forwards;
}

.modal-header {
  padding: 22px 25px;
  border-bottom: 1px solid #e9ecef;
}

.modal-header h2 {
  font-size: 1.6rem; /* 更大标题 */
}


.modal-body {
  padding: 25px;
}

.form-group {
  margin-bottom: 25px; /* 增加间距 */
}

.form-group label {
  display: block;
  margin-bottom: 10px; /* 增加间距 */
  font-weight: 500;
  color: #343a40; /* 更深的标签颜色 */
}

.form-group input, .form-group select {
  width: 100%;
  padding: 12px; /* 增大内边距 */
  border: 1px solid #ced4da; /* 更清晰的边框 */
  border-radius: 8px;
  font-size: 1rem;
  transition: border 0.3s;
}

.form-group input:focus, .form-group select:focus {
  border-color: #4e73ff; /* 聚焦边框色 */
  outline: none;
  box-shadow: 0 0 0 3px rgba(78, 115, 255, 0.15);
}

.modal-footer {
  padding: 20px 25px;
  border-top: 1px solid #e9ecef;
  display: flex;
  justify-content: flex-end;
  gap: 15px; /* 增加间距 */
}

/* 文件预览模态框优化 */
.file-info {
  padding: 35px 0; /* 增加内边距 */
}

.file-info i {
  font-size: 70px; /* 放大图标 */
  color: #4e73ff; /* 统一蓝色调 */
  margin-bottom: 25px;
}
/* 添加文件缩略图样式 */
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

.file-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
}

.file-info {
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.file-info p {
  width: 100%;
  text-overflow: ellipsis;
  white-space: nowrap;
  overflow: hidden;
  text-align: center;
  margin: 8px 0;
}

/* 调整上传框高度以容纳缩略图 */
.upload-box {
  padding: 25px;
  text-align: center;
  cursor: pointer;
  min-height: 200px; /* 增加高度以容纳缩略图 */
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fafbff;
  transition: background 0.3s;
}

.upload-box:hover {
  background: #f4f6ff; /* 悬停背景变化 */
}
.disabled-upload {
  cursor: not-allowed;
  opacity: 0.7;
  background-color: #f5f5f5;
}

.upload-disabled-text {
  color: #ff4d4f;
  font-size: 0.8rem;
  margin-top: 5px;
}
</style>