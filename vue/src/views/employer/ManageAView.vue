<template>
  <div id="app">
    <div class="manage">
      <!-- 页面标题 -->
      <div class="page-header">
        <h1><i class="fas fa-building"></i> 公司申请</h1>
        <p>在此页面管理您的公司信息和相关文件</p>
      </div>

      <!-- 加载状态 -->
      <div v-if="isLoading" class="loading-indicator">
        <i class="fas fa-spinner"></i>
        <p>正在加载申请信息...</p>
      </div>

      <!-- 申请信息卡片 -->
      <div v-if="!isLoading" class="firm-info-card">
        <div class="card-header">
          <h2>公司基本信息</h2>
          <button class="btn btn-edit" @click="openEditModal">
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
            <span :class="'status status-' + application.status">
              {{ getStatusText(application.status) || '无' }}
            </span>
          </div>
          <div class="info-item">
            <label>雇主 ID:</label>
            <span>{{ application.employerId || '未设置' }}</span>
          </div>
          <div class="info-item">
            <label>公司编码:</label>
            <span>{{ application.code || '无' }}</span>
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
              <div v-if="application.businessLicense" class="file-preview">
                <i class="fas fa-file-pdf"></i>
                <p>{{ getFileName(application.businessLicense) }}</p>
                <button class="btn btn-view" @click.stop="previewFile(application.businessLicense)">
                  查看
                </button>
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
                <i class="fas fa-id-card"></i>
                <p>{{ getFileName(application.frontIdCard) }}</p>
                <button class="btn btn-view" @click.stop="previewFile(application.frontIdCard)">
                  查看
                </button>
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
                <i class="fas fa-id-card"></i>
                <p>{{ getFileName(application.backIdCard) }}</p>
                <button class="btn btn-view" @click.stop="previewFile(application.backIdCard)">
                  查看
                </button>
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
              <input type="text" v-model="editingApplication.firmName">
            </div>

            <div class="form-group">
              <label>所属行业</label>
              <select v-model="editingApplication.industry">
                <option value="互联网">互联网</option>
                <option value="金融">金融</option>
                <option value="教育">教育</option>
                <option value="医疗">医疗</option>
                <option value="建筑">建筑</option>
              </select>
            </div>

            <div class="form-group">
              <label>申请状态</label>
              <select v-model="editingApplication.status" disabled>
                <option value="sent">已提交</option>
                <option value="passed">已通过</option>
                <option value="rejected">已拒绝</option>
              </select>
            </div>

            <div class="form-group">
              <label>雇主 ID</label>
              <input type="text" v-model="editingApplication.employerId" disabled>
            </div>

            <div class="form-group">
              <label>公司编码</label>
              <input type="text" v-model="editingApplication.code" disabled>
            </div>
          </div>

          <div class="modal-footer">
            <button class="btn btn-cancel" @click="closeEditModal">取消</button>
            <button class="btn btn-save" @click="saveApplication">保存更改</button>
          </div>
        </div>
      </div>

      <!-- 文件预览模态框 -->
      <div v-if="showFilePreview" class="file-preview-modal">
        <div class="preview-content">
          <button class="close-btn" @click="closeFilePreview">&times;</button>
          <div v-if="isImage(currentPreviewFile)" class="image-preview">

          </div>
          <div v-else class="file-info">
            <i class="fas fa-file-alt"></i>
            <p>文件类型不支持预览</p>
            <a :href="currentPreviewFile" download class="btn btn-download">
              <i class="fas fa-download"></i> 下载文件
            </a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  import { ref, onMounted, getCurrentInstance } from 'vue';

  export default {
  name: 'manage',
  setup() {
  const { proxy } = getCurrentInstance();

  const application = ref({});
  const showEditModal = ref(false);
  const editingApplication = ref({});
  const showFilePreview = ref(false);
  const currentPreviewFile = ref('');
  const currentUser = ref({});
  const isLoading = ref(false);

  // 获取当前登录用户信息
  const fetchCurrentUser = () => {
  try {
  const user = JSON.parse(localStorage.getItem("xm-user") || '{}');

  if (user.employerId) {
  user.id=user.employerId;
  currentUser.value = user;
  return user;
}

  throw new Error('未获取到用户ID，请重新登录');
} catch (error) {
  console.error('获取用户信息失败:', error);
  proxy.$message.error(error.message || '获取用户信息失败');
  return null;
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
  employerId: user.employerId,
  status: 'sent',
  firmName: user.firmName || '新公司',
  industry: user.industry,
  businessLicense: '',
  frontIdCard: '',
  backIdCard: '',
  code: ''
};

  try {
  const response = await proxy.$request.post('/firmApplication/add', newApp);
  if (response?.code === 200) {
  // 创建成功后获取完整申请信息
  const detailResponse = await proxy.$request.get(`/firmApplication/get/${response.data}`);
  if (detailResponse?.code === 200) {
  application.value = detailResponse.data;
  proxy.$message.success('公司申请创建成功');
} else {
  proxy.$message.error('获取申请详情失败');
}
} else {
  proxy.$message.error(response?.msg || '创建申请失败');
}
} catch (error) {
  console.error('创建申请失败:', error);
  proxy.$message.error('创建申请失败，请稍后重试');
}
};

  // 获取公司申请信息
  const fetchApplication = async () => {
  isLoading.value = true;
  try {
  // 获取当前用户信息
  const user = fetchCurrentUser();
  if (!user || !user.id) {
  proxy.$message.error('未获取到用户ID，无法获取申请信息');
  return;
}

  // 获取所有申请记录
  const listResponse = await proxy.$request.get('/firmApplication/list');
  if (listResponse?.code === 200 && Array.isArray(listResponse.data)) {
  // 过滤当前用户的申请记录
  const userApplications = listResponse.data.filter(app =>
  app.employerId === user.id // 直接使用用户ID作为过滤条件
  );

  if (userApplications.length > 0) {
  // 按ID降序排序获取最新申请
  userApplications.sort((a, b) => b.id - a.id);
  application.value = userApplications[0];
} else {
  // 没有申请记录时创建新申请
  await createNewApplication();
}
} else {
  proxy.$message.error(listResponse?.msg || '获取申请信息失败');
}
} catch (error) {
  console.error('获取申请信息失败:', error);
  proxy.$message.error('获取申请信息失败');
} finally {
  isLoading.value = false;
}
};

  // 状态文本转换
  const getStatusText = status => {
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
  editingApplication.value = { ...application.value };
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
  industry: editingApplication.value.industry
});

  if (response?.code === 200) {
  // 更新前端显示的数据
  Object.assign(application.value, {
  firmName: editingApplication.value.firmName,
  industry: editingApplication.value.industry
});
  proxy.$message.success('公司信息更新成功');
} else {
  proxy.$message.error('更新失败');
}
} catch (error) {
  console.error('更新申请失败:', error);
  proxy.$message.error('更新公司信息失败');
} finally {
  closeEditModal();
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

  const uploadResponse = await proxy.$request.post('/files/upload', formData, {
  headers: { 'Content-Type': 'multipart/form-data' }
});

  if (uploadResponse?.code === 200) {
  // 更新申请数据
  const updateResponse = await proxy.$request.put('/firmApplication/update', {
  id: application.value.id,
  [fileType]: uploadResponse.data
});

  if (updateResponse?.code === 200) {
  application.value[fileType] = uploadResponse.data;
  proxy.$message.success('文件上传成功');
} else {
  proxy.$message.error(updateResponse?.msg || '文件更新失败');
}
}
} catch (error) {
  console.error('文件上传失败:', error);
  proxy.$message.error('文件上传失败');
} finally {
  event.target.value = '';
}
};

  const previewFile = fileUrl => {
  currentPreviewFile.value = fileUrl;
  showFilePreview.value = true;
};

  const closeFilePreview = () => {
  showFilePreview.value = false;
  currentPreviewFile.value = '';
};

  const isImage = url => {
  if (!url) return false;
  const imageExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp'];
  return imageExtensions.some(ext => url.toLowerCase().endsWith(ext));
};

  // 在挂载时初始化数据
  onMounted(() => {
  fetchApplication();
});

  return {
  application,
  showEditModal,
  editingApplication,
  showFilePreview,
  currentPreviewFile,
  currentUser,
  isLoading,
  getStatusText,
  getFileName,
  openEditModal,
  closeEditModal,
  saveApplication,
  triggerFileInput,
  handleFileUpload,
  previewFile,
  closeFilePreview,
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

.btn-view {
  background-color: #28a745; /* 更清新的绿色 */
  color: white;
  margin-top: 12px;
  padding: 8px 16px; /* 调整尺寸 */
}

.btn-view:hover {
  background-color: #218838;
  box-shadow: 0 4px 8px rgba(40, 167, 69, 0.25);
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

.btn-download {
  background-color: #4e73ff;
  color: white;
  margin-top: 20px;
  text-decoration: none;
  padding: 10px 20px;
}

.btn-download:hover {
  background-color: #3d5ef7;
}

/* 模态框样式更新 */
.file-preview-modal {
  background-color: rgba(0, 0, 0, 0.5); /* 更深的背景遮罩 */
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

.preview-content {
  background: white;
  border-radius: 15px; /* 更大圆角 */
  max-width: 550px; /* 略大宽度 */
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15); /* 更明显的阴影 */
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

.close-btn {
  font-size: 1.8rem; /* 更大关闭按钮 */
  color: #6c757d;
}

.close-btn:hover {
  color: #495057;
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
</style>