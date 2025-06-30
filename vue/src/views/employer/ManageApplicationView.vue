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
            <!--<th>APPID</th>-->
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
            <!--<td>{{ item.applicationId }}</td>-->
            <td>{{ item.name }}</td>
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
          <h3>{{ selectedItem.name }}的简历</h3>
          <button @click="closeModal" class="close-btn">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-content">
          <div class="resume-content">
            <h4>个人信息</h4>
            <p><strong>姓名：</strong>{{ selectedItem.name }}</p>
            <p><strong>性别：</strong>{{ selectedItem.gender }}</p>
            <p><strong>年龄：</strong>{{ selectedItem.age }}岁</p>
            <p><strong>联系电话：</strong>{{ selectedItem.phone || '13800138000' }}</p>
            <p><strong>电子邮件：</strong>{{ selectedItem.email || `${selectedItem.name.toLowerCase()}@example.com` }}</p>

            <h4>申请职位</h4>
            <p>{{ selectedItem.position }}</p>

            <h4>工作经验</h4>
            <div class="resume-section">
              <p v-for="(exp, index) in selectedItem.workExperience" :key="index">{{ exp }}</p>
            </div>

            <h4>教育背景</h4>
            <div class="resume-section">
              <p v-for="(edu, index) in selectedItem.education" :key="index">{{ edu }}</p>
            </div>

            <h4>自我评价</h4>
            <p>{{ selectedItem.selfIntroduction }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 留言编辑模态框 -->
    <div v-if="commentModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal">
        <div class="modal-header">
          <h3>编辑留言 - {{ selectedItem.name }}</h3>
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
import { ref, computed, watch } from 'vue';

export default {
  setup() {
    // 申请数据
    const applications = ref([
      {
        applicationId: 'APP-2023-1001',
        name: '张三',
        gender: '男',
        age: 28,
        position: '前端开发工程师',
        status: '待处理',
        comment: '',
        workExperience: [
          '2019-2023 | ABC科技有限公司 | 高级前端工程师',
          '2016-2019 | XYZ互联网公司 | 前端开发'
        ],
        education: [
          '2012-2016 | 北京大学 | 计算机科学与技术 | 本科'
        ],
        selfIntroduction: '五年以上前端开发经验，精通现代前端框架，对用户体验有深入理解。',
        email: 'zhangsan@example.com',
        phone: '13800138000'
      },
      {
        applicationId: 'APP-2023-1002',
        name: '李四',
        gender: '女',
        age: 32,
        position: 'UI设计师',
        status: '已查看',
        comment: '',
        workExperience: [
          '2020-2023 | 创新设计公司 | 高级UI设计师',
          '2017-2020 | 数字创意工作室 | UI设计师'
        ],
        education: [
          '2013-2017 | 中央美术学院 | 视觉传达设计 | 本科'
        ],
        selfIntroduction: '拥有8年UI设计经验，善于创造美观且实用的用户界面。'
      },
      {
        applicationId: 'APP-2023-1003',
        name: '王五',
        gender: '男',
        age: 26,
        position: 'Java开发工程师',
        status: '待处理',
        comment: '',
        workExperience: [
          '2020-2023 | 软件技术公司 | Java开发工程师'
        ],
        education: [
          '2016-2020 | 上海交通大学 | 软件工程 | 本科'
        ],

        selfIntroduction: '热爱技术，注重代码质量，善于解决复杂技术问题。'
      },
      {
        applicationId: 'APP-2023-1004',
        name: '赵六',
        gender: '女',
        age: 30,
        position: '产品经理',
        status: '已录用',
        comment: '有丰富的医疗行业经验',
        workExperience: [
          '2018-2023 | 健康科技公司 | 产品经理',
          '2015-2018 | 互联网创业公司 | 产品助理'
        ],
        education: [
          '2011-2015 | 南京大学 | 信息管理 | 本科'
        ],

        selfIntroduction: '善于将市场需求转化为产品功能，平衡业务和技术需求。'
      },
      {
        applicationId: 'APP-2023-1005',
        name: '钱七',
        gender: '男',
        age: 29,
        position: '数据科学家',
        status: '已拒绝',
        comment: '技术能力优秀，但缺乏行业经验',
        workExperience: [
          '2020-2023 | AI研究实验室 | 数据科学家'
        ],
        education: [
          '2018-2020 | 清华大学 | 计算机科学 | 硕士',
          '2014-2018 | 浙江大学 | 应用数学 | 本科'
        ],
        selfIntroduction: '对数据充满好奇，擅长从数据中发现洞察并解决实际问题。'
      }
    ]);

    // 状态选项
    const statusOptions = ref(['待处理', '已查看', '已录用', '已拒绝']);

    // 筛选条件
    const filters = ref({
      status: '',
      position: ''
    });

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

    // 打开简历模态框
    const openResumeModal = (item) => {
      selectedItem.value = item;
      resumeModalOpen.value = true;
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
    };

    // 保存留言
    const saveComment = () => {
      if (selectedItem.value) {
        selectedItem.value.comment = tempComment.value;
        closeModal();
      }
    };

    // 根据状态获取CSS类名
    const getStatusClass = (status) => {
      if (status === '待处理') return 'status-pending';
      if (status === '已查看') return 'status-reviewed';
      if (status === '已录用') return 'status-hired';
      if (status === '已拒绝') return 'status-rejected';
      return '';
    };

    return {
      applications,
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
      openResumeModal,
      openCommentModal,
      closeModal,
      saveComment,
      getStatusClass,
      nextPage,
      prevPage,
      goToPage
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
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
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
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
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
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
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
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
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
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.comment-textarea:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.resume-content {
  line-height: 1.7;
  background-color: #f8fafc;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.resume-content h4 {
  color: #1e3a8a;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid #dbeafe;
}

.resume-section {
  margin-bottom: 20px;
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