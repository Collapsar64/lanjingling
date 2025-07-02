<template>
  <div class="app-container">
    <div class="card">
      <!-- 顶部标题栏 -->
      <header class="header">
        <div class="logo">
          <i class="fas fa-briefcase"></i>
          <h1>申请管理</h1>
        </div>
      </header>
      <!-- 筛选区域 -->
      <div class="filters">
        <div class="filter-group">
          <label>状态：</label>
          <select v-model="filters.status" class="custom-select">
            <option value="">全部</option>
            <option v-for="status in statusOptions" :value="status" :key="status">
              {{ status }}
            </option>
          </select>
        </div>
        <div class="filter-group">
          <label>搜索：</label>
          <input
              type="text"
              placeholder="搜索职位名称..."
              v-model="filters.position"
          >
        </div>
      </div>

      <!-- 表格区域 -->
      <div class="table-container">
        <table>
          <thead>
          <tr>
            <th>申请人名称</th>
            <th>性别</th>
            <th>年龄</th>
            <th>申请职位</th>
            <th>简历</th>
            <th>状态</th>
            <th>编辑留言</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="item in paginatedData" :key="item.applicationId">
            <td>{{ item.realName }}</td>
            <td>{{ item.gender }}</td>
            <td>{{ item.age }}</td>
            <td>{{ item.position }}</td>
            <td>
              <button class="btn view-btn" @click="openResumeModal(item)">
                <i class="fas fa-file"></i> 查看简历
              </button>
            </td>
            <td>
              <select
                  v-model="item.status"
                  :class="getStatusClass(item.status)"
                  class="status-select"
                  @change="updateStatus(item)"
              >
                <option v-for="status in statusOptions" :value="status" :key="status">
                  {{ status }}
                </option>
              </select>
            </td>
            <td>
              <button class="btn comment-btn" @click="openCommentModal(item)">
                <i class="fas fa-comment-dots"></i> 编辑留言
              </button>
            </td>
          </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页控制 -->
      <div class="pagination-container">
        <div class="pagination-info">
          显示 {{ currentPage * pageSize - pageSize + 1 }} 到
          {{ Math.min(currentPage * pageSize, filteredApplications.length) }} 条，
          共 {{ filteredApplications.length }} 条记录
        </div>
        <div class="pagination-controls">
          <button
              @click="prevPage"
              :disabled="currentPage === 1"
              class="page-btn"
          >
            <i class="fas fa-chevron-left"></i> 上一页
          </button>
          <button
              v-for="page in visiblePages"
              :key="page"
              @click="goToPage(page)"
              :class="{ active: page === currentPage }"
              class="page-btn"
          >
            {{ page }}
          </button>
          <button
              @click="nextPage"
              :disabled="currentPage === totalPages"
              class="page-btn"
          >
            下一页 <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
    </div>

    <!-- 简历查看模态框 -->
    <div v-if="resumeModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>{{ resumeData?.realName || '未知' }}的简历 - {{ resumeData?.title }}</h3>
          <button @click="closeModal" class="close-btn">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-content">
          <div class="resume-content" v-if="resumeData">
            <!-- 个人信息部分 -->
            <h4>个人信息</h4>
            <p><strong>姓名：</strong>{{ resumeData.realName }}</p>
            <p><strong>性别：</strong>{{ resumeData.gender === 'MALE' ? '男' : (resumeData.gender === 'FEMALE' ? '女' : '未知') }}</p>
            <p><strong>年龄：</strong>{{ resumeData.age }}</p>
            <p><strong>联系电话：</strong>{{ resumeData.phone }}</p>
            <p><strong>电子邮件：</strong>{{ resumeData.email }}</p>

            <!-- 城市信息 -->
            <p><strong>当前城市：</strong>{{ resumeData.currentCity }}</p>
            <p><strong>期望城市：</strong>{{ resumeData.expectedCity }}</p>

            <!-- 薪资期望 -->
            <p><strong>期望薪资：</strong>
              <span v-if="resumeData.expectedSalaryMin > 0 && resumeData.expectedSalaryMax > 0">
              {{ resumeData.expectedSalaryMin }}-{{ resumeData.expectedSalaryMax }}
                </span>
              <span v-else>
                面议
              </span>
            </p>
            <p><strong>期望行业：</strong>{{ resumeData.expectedIndustry }}</p>

            <h4>申请职位</h4>
            <p>{{ selectedItem.position }}</p>

            <!-- 工作经验 -->
            <h4>工作经验</h4>
            <div class="resume-section">
              <div v-for="(exp, index) in resumeData.workExperienceList" :key="index">
                <p><strong>{{ exp.firmName }}</strong> - {{ exp.position }} ({{ exp.startDate }} 至 {{ exp.endDate || '至今' }})</p>
                <p>{{ exp.description }}</p>
              </div>
              <p v-if="!resumeData.workExperienceList || resumeData.workExperienceList.length === 0">
                无工作经验信息
              </p>
            </div>

            <!-- 教育背景 -->
            <h4>教育背景</h4>
            <div class="resume-section">
              <div v-for="(edu, index) in resumeData.educationList" :key="index">
                <p><strong>{{ edu.schoolName }}</strong> - {{ edu.degree }} ({{ edu.major }})</p>
                <p>{{ edu.startDate }} 至 {{ edu.endDate }}</p>
              </div>
              <p v-if="!resumeData.educationList || resumeData.educationList.length === 0">
                无教育背景信息
              </p>
            </div>

            <!-- 自我评价 -->
            <h4>自我评价</h4>
            <p>{{ resumeData.selfIntroduction || '无自我评价' }}</p>


            <!-- 附件简历 -->
            <div v-if="resumeData.fileUrl">
              <h4>附件简历</h4>
              <p>
                <el-button type="primary" style="margin: 5px" size="small" :icon="Download" circle @click="downloadAttachment(resumeData.fileUrl)"/>
<!--                <a-->
<!--                    :href="resumeData.fileUrl"-->
<!--                    :download="getFileName(resumeData.fileUrl)"-->
<!--                    class="btn download-btn"-->
<!--                >-->
<!--                  <i class="fas fa-download"></i> 下载附件简历-->
<!--                </a>-->
              </p>
            </div>
          </div>
          <div v-else>
            <p>正在加载简历信息...</p>
          </div>
        </div>
      </div>
    </div>
    <!-- 留言编辑模态框 -->
    <div v-if="commentModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>编辑留言 - {{ selectedItem.realName }}</h3>
          <button @click="closeModal" class="close-btn">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-content">
          <textarea v-model="tempComment" placeholder="请输入您的备注..." class="comment-textarea"></textarea>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="btn cancel-btn">取消</button>
          <button @click="saveComment" class="btn save-btn">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, watch, getCurrentInstance, onMounted } from 'vue';
import {Download} from "@element-plus/icons-vue";

export default {
  computed: {
    Download() {
      return Download
    }
  },
  setup() {
    const applications = ref([]);
    const resumeData = ref(null);
    const { proxy } = getCurrentInstance();


    // 获取申请数据
    const loadApplications = async () => {
      try {
        const user = JSON.parse(localStorage.getItem("xm-user") || '{}');
        if (!user.employerId) {
          throw new Error('未获取到用户ID，请重新登录');
        }

        // 构建查询条件对象
        const condition = {
          employerId: user.employerId, // 添加employerId作为查询条件
          status: filters.value.status? reverseStatusMap[filters.value.status] : '', // 添加状态筛选条件
          position: filters.value.position // 添加职位名称筛选条件
        };

        // 调用条件查询API
        const res = await proxy.$request.get('/application/condition', {
          params: condition // 将条件对象作为查询参数
        });

        if (res.code === '200') {
          applications.value = res.data.map(app => ({
            ...app,
            realName: app.realName || '未知姓名',
            gender: app.gender === 'male' ? '男' : (app.gender === 'female' ? '女' : '未知'),
            age: app.age || '未知',
            position: app.position || '未知职位',
            status: statusMap[app.status]  || '待处理',
            seekerId: app.seekerId, // 确保有seekerId用于获取简历
            comment: app.employerNotes
          }));
        } else {
          throw new Error(res.msg || '加载数据失败');
        }
      } catch (error) {
        console.error('加载数据出错:', error);
      }
    };

    // 在组件挂载时加载数据
    onMounted(() => {
      loadApplications();
    });


    // 筛选条件
    const filters = ref({
      status: '',
      position: ''
    });

    // 当筛选条件变化时，重新加载数据
    watch(filters.value, () => {
      currentPage.value = 1; // 重置到第一页
      loadApplications(); // 重新加载数据
    }, { deep: true });

    // 状态映射 - 根据数据库枚举值
    const statusMap = {
      'NOTVIEWED': '待处理',
      'VIEWED': '已查看',
      'INTERESTING': '感兴趣',
      'REJECTED': '已拒绝',
      'HIRED': '已录用',
      'CANCEL': '已取消'
    };

    // 状态反向映射
    const reverseStatusMap = {
      '待处理': 'NOTVIEWED',
      '已查看': 'VIEWED',
      '感兴趣': 'INTERESTING',
      '已拒绝': 'REJECTED',
      '已录用': 'HIRED',
      '已取消': 'CANCEL'
    };

    // 状态选项 - 根据数据库枚举值定义
    const statusOptions = ref(['待处理','已查看','感兴趣','已拒绝','已录用','已取消']);


    // 更新申请状态（使用setStatus接口）
    const updateStatus = async (item) => {
      try {
        // 保存原始状态以便回滚
        const originalStatus = item.status;

        // 将前端显示的状态映射回数据库状态值
        const dbStatus = reverseStatusMap[item.status];

        if (!dbStatus) {
          throw new Error('无效的状态值');
        }

        // 调用后端专用状态更新接口
        const res = await proxy.$request.post('/application/setStatus', null, {
          params: {
            applicationId: item.applicationId,
            status: dbStatus
          }
        });

        if (res.code !== '200') {
          // 恢复原始状态
          item.status = originalStatus;
          throw new Error(res.msg || '状态更新失败');
        }

        // 显示成功提示
        proxy.$message.success('状态更新成功');
      } catch (error) {
        console.error('更新状态失败:', error);
        proxy.$message.error('状态更新失败：' + error.message);
      }
    };

    // 新增方法：提取文件名
    const getFileName = (url) => {
      if (!url) return 'resume';
      try {
        // 从完整URL中提取文件名部分（如：1697438073596-avatar.png）
        const parts = url.split('/');
        const fullName = parts[parts.length - 1];

        // 提取原始文件名（去掉时间戳前缀）
        const nameParts = fullName.split('-');
        return nameParts.slice(1).join('-') || fullName;
      } catch (e) {
        return 'resume';
      }
    };



    // 分页相关状态
    const pageSize = ref(4);
    const currentPage = ref(1);

    // 计算过滤后的申请数据
    const filteredApplications = computed(() => {
      return applications.value.filter(app => {
        const statusMatch = filters.value.status
            ? app.status === filters.value.status
            : true;

        const positionMatch = filters.value.position
            ? app.position.toLowerCase().includes(filters.value.position.toLowerCase())
            : true;

        return statusMatch && positionMatch;
      });
    });

    // 总页数
    const totalPages = computed(() => {
      return Math.ceil(filteredApplications.value.length / pageSize.value);
    });

    // 当前页的数据
    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value;
      const end = start + pageSize.value;
      return filteredApplications.value.slice(start, end);
    });

    // 可见页码（最多显示5个）
    const visiblePages = computed(() => {
      const pages = [];
      let startPage = Math.max(1, currentPage.value - 2);
      let endPage = Math.min(totalPages.value, startPage + 4);

      if (endPage - startPage < 4) {
        startPage = Math.max(1, endPage - 4);
      }

      for (let i = startPage; i <= endPage; i++) {
        pages.push(i);
      }

      return pages;
    });

    // 翻页方法
    const nextPage = () => {
      if (currentPage.value < totalPages.value) {
        currentPage.value++;
      }
    };

    const prevPage = () => {
      if (currentPage.value > 1) {
        currentPage.value--;
      }
    };

    const goToPage = (page) => {
      if (page >= 1 && page <= totalPages.value) {
        currentPage.value = page;
      }
    };

    // 当筛选条件变化时，重置到第一页
    watch(filters.value, () => {
      currentPage.value = 1;
    }, { deep: true });

    // 模态框相关状态
    const resumeModalOpen = ref(false);
    const commentModalOpen = ref(false);
    const selectedItem = ref(null);
    const tempComment = ref('');


// 打开简历模态框（修正版本）
    const openResumeModal = async (item) => {
      selectedItem.value = item;
      resumeData.value = null;
      resumeModalOpen.value = true;

      try {
        // 1. 直接调用detail接口使用seekerId
        const detailRes = await proxy.$request.get('resume/detail', {
          params: { seekerId: item.seekerId } // 正确使用seekerId参数
        });

        console.log('简历详情响应:', detailRes);

        if (detailRes.code === '200') {
          // 使用响应数据中的data属性
          const resumeDetail = detailRes.data;

          // 使用DTO中的字段名进行赋值
          resumeData.value = {
            realName: resumeDetail.realName || '未提供',
            gender: resumeDetail.gender,
            age: resumeDetail.age || '未提供',
            phone: resumeDetail.phone || '未提供',
            email: resumeDetail.email || '未提供',
            currentCity: resumeDetail.currentCity || '未提供',
            expectedCity: resumeDetail.expectedCity || '未提供',
            expectedSalaryMin: resumeDetail.expectedSalaryMin ,
            expectedSalaryMax: resumeDetail.expectedSalaryMax ,
            expectedIndustry: resumeDetail.expectedIndustry || '未提供',
            workExperienceList: resumeDetail.workExperienceList || [],
            educationList: resumeDetail.educationList || [],
            selfIntroduction: resumeDetail.selfIntroduction || '无自我评价',
            // 简历特有字段
            title: resumeDetail.title || '未命名简历',
            fileUrl: resumeDetail.fileUrl || '',
            resumeId: resumeDetail.resumeId // 添加resumeId
          };
        } else {
          throw new Error(detailRes.msg || '加载简历失败');
        }
      } catch (error) {
        console.error('加载简历出错:', error);
        proxy.$message.error('加载简历失败: ' + error.message);
      }
    };

    // 下载附件方法
    const downloadAttachment = async (fileUrl) => {
      // 如果没有传入fileUrl，则尝试从selectedItem获取
      const url = fileUrl || selectedItem.value?.fileUrl;

      if (!url) {
        proxy.$message.warning('没有可下载的附件');
        return;
      }

      try {
        // 获取文件名
        const fileName = url.split('/').pop();

        // 使用fetch获取文件
        const response = await fetch(url);

        if (!response.ok) {
          throw new Error('文件下载失败');
        }

        // 创建Blob对象
        const blob = await response.blob();
        const blobUrl = window.URL.createObjectURL(blob);

        // 创建下载链接并触发点击
        const link = document.createElement('a');
        link.href = blobUrl;
        link.download = fileName || 'attachment';
        document.body.appendChild(link);
        link.click();

        // 清理
        setTimeout(() => {
          document.body.removeChild(link);
          window.URL.revokeObjectURL(blobUrl);
        }, 100);

        proxy.$message.success('文件下载开始');
      } catch (error) {
        console.error('下载失败:', error);
        proxy.$message.error('文件下载失败');
      }
    };


    // 打开留言模态框
    const openCommentModal = (item) => {
      selectedItem.value = item;
      tempComment.value = item.comment || '';
      commentModalOpen.value = true;
    };

    // 关闭所有模态框
    const closeModal = () => {
      resumeModalOpen.value = false;
      commentModalOpen.value = false;
      selectedItem.value = null;
      resumeData.value = null;
    };


    // 保存留言
    const saveComment = async () => {
      if (selectedItem.value) {
        try {
          // 构造更新对象
          const updateData = {
            applicationId: selectedItem.value.applicationId,
            employerNotes: tempComment.value // 使用数据库字段名
          };
          // 调用后端更新接口
          const res = await proxy.$request.put('/application/update', updateData);

          if (res.code === '200') {
            // 更新本地数据
            selectedItem.value.comment = tempComment.value;
            proxy.$message.success('留言保存成功');
            closeModal();
          } else {
            throw new Error(res.msg || '保存留言失败');
          }
        } catch (error) {
          console.error('保存留言出错:', error);
          proxy.$message.error('保存留言失败: ' + error.message);
        }
      }
    };

    // 根据状态获取CSS类名
    const getStatusClass = (status) => {
      if (status === '待处理') return 'status-pending';
      if (status === '已查看') return 'status-reviewed';
      if (status === '感兴趣') return 'status-interesting';
      if (status === '已录用') return 'status-hired';
      if (status === '已拒绝') return 'status-rejected';
      return '';
    };

    return {
      applications,
      resumeData,
      statusOptions,
      filters,
      filteredApplications,
      paginatedData,
      resumeModalOpen,
      commentModalOpen,
      selectedItem,
      tempComment,
      currentPage,
      totalPages,
      pageSize,
      visiblePages,
      updateStatus,
      getFileName,
      openResumeModal,
      openCommentModal,
      closeModal,
      saveComment,
      getStatusClass,
      nextPage,
      prevPage,
      goToPage,
      downloadAttachment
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
  width: 100%;
  max-width: 1200px;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(to right, #1e3c72, #2a5298);
  color: white;
  padding: 18px 25px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo i {
  font-size: 28px;
}

.logo h1 {
  font-size: 24px;
  font-weight: 600;
}

.filters {
  display: flex;
  padding: 20px 25px;
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
  gap: 25px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-group label {
  font-weight: 500;
  color: #334155;
  font-size: 15px;
}

.custom-select,
.filter-group input {
  padding: 10px 15px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background-color: white;
  font-size: 14px;
  min-width: 180px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: border-color 0.3s;
}

.custom-select:focus,
.filter-group input:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.custom-select {
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23334155'%3E%3Cpath d='M7 10l5 5 5-5z'%3E%3C/path%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
}

.table-container {
  padding: 0 25px 20px;
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.03);
}

thead {
  background-color: #0f172a;
  color: white;
}

th {
  padding: 15px;
  text-align: left;
  font-weight: 500;
  font-size: 14px;
  letter-spacing: 0.5px;
  position: sticky;
  top: 0;
}

tbody tr {
  border-bottom: 1px solid #e2e8f0;
  transition: background-color 0.2s;
}

tbody tr:hover {
  background-color: #f1f5f9;
}

td {
  padding: 14px 15px;
  font-size: 14px;
  color: #334155;
}

.btn {
  padding: 8px 15px;
  border-radius: 6px;
  border: none;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 5px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.view-btn {
  background-color: #3b82f6;
  color: white;
}

.view-btn:hover {
  background-color: #2563eb;
}

.comment-btn {
  background-color: #8b5cf6;
  color: white;
}

.comment-btn:hover {
  background-color: #7c3aed;
}

.status-select {
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid #cbd5e1;
  background-color: white;
  font-size: 13px;
  min-width: 120px;
  cursor: pointer;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23334155'%3E%3Cpath d='M7 10l5 5 5-5z'%3E%3C/path%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 10px center;
  background-size: 16px;
}

.status-select:hover {
  border-color: #a1a1aa;
}

.status-select:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.status-pending {
  background-color: #fef9c3;
  color: #b45309;
}

.status-reviewed {
  background-color: #dbeafe;
  color: #1d4ed8;
}
.status-interesting {
  background-color: #ff00ff;
  color: #7c3aed;
}


.status-rejected {
  background-color: #fee2e2;
  color: #b91c1c;
}

.status-hired {
  background-color: #dcfce7;
  color: #15803d;
}

.pagination-container {
  display: flex;
  flex-direction: column;
  padding: 15px 25px;
  border-top: 1px solid #e2e8f0;
}

.pagination-info {
  margin-bottom: 15px;
  color: #64748b;
  font-size: 14px;
  text-align: center;
}

.pagination-controls {
  display: flex;
  justify-content: center;
  gap: 5px;
}

.page-btn {
  padding: 8px 15px;
  background-color: white;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  min-width: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
}

.page-btn:hover:not(:disabled) {
  background-color: #f1f5f9;
  border-color: #a1a1aa;
}

.page-btn.active {
  background-color: #1e3c72;
  color: white;
  border-color: #1e3c72;
}

.page-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.modal {
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
  width: 600px;
  max-width: 95%;
  max-height: 90vh;
  overflow: hidden;
  animation: modalFade 0.3s ease;
}

@keyframes modalFade {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  background: linear-gradient(120deg, #1e3c72, #2a5298);
  color: white;
  padding: 18px 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  font-weight: 500;
  font-size: 20px;
}

.close-btn {
  background: none;
  border: none;
  color: white;
  font-size: 20px;
  cursor: pointer;
  transition: transform 0.3s;
  padding: 5px;
}

.close-btn:hover {
  transform: rotate(90deg);
}

.modal-content {
  padding: 25px;
  max-height: calc(90vh - 120px);
  overflow-y: auto;
}

.comment-textarea {
  width: 100%;
  min-height: 150px;
  padding: 15px;
  border-radius: 8px;
  border: 1px solid #cbd5e1;
  resize: vertical;
  font-family: inherit;
  font-size: 14px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.comment-textarea:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.resume-content > h4:first-child {
  margin-top: 5px;
  color: #1e3a8a;
  padding-bottom: 8px;
  border-bottom: 1px solid #dbeafe;
}

.resume-content > p:first-of-type {
  margin-top: 8px;
}

.resume-content h4:not(:first-child) {
  color: #1e3a8a;
  margin: 24px 0 15px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #dbeafe;
}

.resume-content h4:has(+ p) {
  margin-top: 35px;
}

.resume-section {
  margin-bottom: 30px;
}

.resume-section:last-child {
  margin-bottom: 0;
}

.modal-footer {
  padding: 18px 25px;
  text-align: right;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.cancel-btn {
  background-color: #f1f5f9;
  color: #64748b;
}

.cancel-btn:hover {
  background-color: #e2e8f0;
}

.save-btn {
  background-color: #4CAF50;
  color: white;
}

.save-btn:hover {
  background-color: #45a049;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filters {
    flex-direction: column;
    gap: 15px;
    padding: 15px 20px;
  }

  .filter-group {
    width: 100%;
  }

  .filter-group input,
  .custom-select {
    width: 100%;
    min-width: unset;
  }

  th, td {
    padding: 12px 10px;
  }

  .pagination-controls {
    flex-wrap: wrap;
  }

  .page-btn {
    padding: 6px 12px;
    font-size: 13px;
  }

  .header {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }

  .logo {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .app-container {
    padding: 10px;
  }

  .card {
    border-radius: 8px;
  }

  .header {
    padding: 15px;
  }

  .logo h1 {
    font-size: 20px;
  }

  .table-container {
    padding: 0 15px 10px;
  }

  .status-select, .btn {
    font-size: 12px;
    padding: 6px 10px;
  }

  .modal {
    width: 95%;
  }

  .modal-header h3 {
    font-size: 18px;
  }

  .modal-content {
    padding: 15px;
  }
}
</style>