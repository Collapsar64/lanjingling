<template>
  <div class="app-container">
    <div class="card">
      <header class="header">
        <h1>工作管理界面</h1>
      </header>

      <div class="controls">
        <input type="text" v-model="searchQuery" placeholder="搜索职位名称..." class="search-input" />
        <select v-model="sortOrder" class="sort-select">
          <option value="asc">按浏览量升序</option>
          <option value="desc">按浏览量降序</option>
        </select>
      </div>

      <div class="table-container">
        <table>
          <thead>
          <tr>
            <th>Job ID</th>
            <th>职位名称</th>
            <th>工作类型</th>
            <th>薪资范围 (元)</th>
            <th>年龄范围 (岁)</th>
            <th>工作省份</th>
            <th>工作城市</th>
            <th>浏览量</th>
            <th>截止时间</th>
            <th>操作</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="job in paginatedJobs" :key="job.jobId">
            <td>{{ job.jobId }}</td>
            <td>{{ job.title }}</td>
            <td>{{ job.position }}</td>
            <td>{{ job.salaryMin }} - {{ job.salaryMax }}</td>
            <td>{{ job.ageMin }} - {{ job.ageMax }}</td>
            <td>{{ job.province }}</td>
            <td>{{ job.city }}</td>
            <td>{{ job.viewCount }}</td>
            <td>{{ formatDate(job.deadline) }}</td>
            <td>
              <button class="btn view-btn" @click="openDetailModal(job)">详情</button>
              <button class="btn edit-btn" @click="openEditModal(job)">编辑</button>
              <button class="btn delete-btn" @click="confirmDelete(job)">删除</button>
            </td>
          </tr>
          </tbody>
        </table>
      </div>

      <div class="pagination">
        <button
            @click="prevPage"
            :disabled="currentPage === 1"
            class="page-btn"
        >
          上一页
        </button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button
            @click="nextPage"
            :disabled="currentPage === totalPages || totalPages === 0"
            class="page-btn"
        >
          下一页
        </button>
      </div>
    </div>

    <!-- 详情模态框 -->
    <div v-if="detailModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal detail-modal">
        <div class="modal-header">
          <h3>{{ selectedJob.title }} 的详情</h3>
          <button @click="closeModal" class="close-btn">
            &times;
          </button>
        </div>
        <div class="modal-content">
          <div class="job-detail">
            <div class="detail-row">
              <div class="detail-column">
                <p><strong>Job ID:</strong> {{ selectedJob.jobId }}</p>
                <p><strong>职位名称:</strong> {{ selectedJob.title }}</p>
                <p><strong>工作类型:</strong> {{ selectedJob.position }}</p>
                <p><strong>薪资范围:</strong> {{ selectedJob.salaryMin }} - {{ selectedJob.salaryMax }} 元</p>
                <p><strong>年龄范围:</strong> {{ selectedJob.ageMin }} - {{ selectedJob.ageMax }} 岁</p>
              </div>
              <div class="detail-column">
                <p><strong>工作省份:</strong> {{ selectedJob.province }}</p>
                <p><strong>工作城市:</strong> {{ selectedJob.city }}</p>
                <p><strong>工作地址:</strong> {{ selectedJob.workAddress }}</p>
                <p><strong>工作经验要求:</strong> {{ selectedJob.workExperienceRequired }} 年</p>
                <p><strong>试用期:</strong> {{ selectedJob.probationPeriod }} 个月</p>
              </div>
            </div>
            <div class="detail-row">
              <p><strong>职位要求:</strong> {{ selectedJob.requirement }}</p>
            </div>
            <div class="detail-row">
              <p><strong>职位描述:</strong> {{ selectedJob.description }}</p>
            </div>
            <div class="detail-row">
              <p><strong>标签:</strong> <span v-for="(tag, index) in selectedJob.tags" :key="index">{{ tag }} </span></p>
            </div>
            <div class="detail-row">
              <div class="detail-column">
                <p><strong>创建时间:</strong> {{ formatDateTime(selectedJob.createdAt) }}</p>
                <p><strong>更新时间:</strong> {{ formatDateTime(selectedJob.updatedAt) }}</p>
              </div>
              <div class="detail-column">
                <p><strong>截止时间:</strong> {{ formatDateTime(selectedJob.deadline) }}</p>
                <p><strong>浏览量:</strong> {{ selectedJob.viewCount }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑模态框 -->
    <div v-if="editModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal edit-modal">
        <div class="modal-header">
          <h3>编辑 - {{ selectedJob.title }}</h3>
          <button @click="closeModal" class="close-btn">
            &times;
          </button>
        </div>
        <div class="modal-content">
          <form>
            <div class="form-group">
              <label>职位名称:</label>
              <input type="text" v-model="tempJob.title" class="form-control" />
            </div>
            <div class="form-group">
              <label>工作类型:</label>
              <input type="text" v-model="tempJob.position" class="form-control" />
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>最低薪资 (元):</label>
                <input type="number" v-model.number="tempJob.salaryMin" class="form-control" />
              </div>
              <div class="form-group">
                <label>最高薪资 (元):</label>
                <input type="number" v-model.number="tempJob.salaryMax" class="form-control" />
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>最低年龄:</label>
                <input type="number" v-model.number="tempJob.ageMin" class="form-control" />
              </div>
              <div class="form-group">
                <label>最高年龄:</label>
                <input type="number" v-model.number="tempJob.ageMax" class="form-control" />
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>工作经验要求 (年):</label>
                <input type="number" v-model.number="tempJob.workExperienceRequired" class="form-control" />
              </div>
              <div class="form-group">
                <label>试用期 (月):</label>
                <input type="number" v-model.number="tempJob.probationPeriod" class="form-control" />
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>工作省份:</label>
                <input type="text" v-model="tempJob.province" class="form-control" />
              </div>
              <div class="form-group">
                <label>工作城市:</label>
                <input type="text" v-model="tempJob.city" class="form-control" />
              </div>
            </div>

            <div class="form-group">
              <label>工作地址:</label>
              <input type="text" v-model="tempJob.workAddress" class="form-control" />
            </div>

            <div class="form-group">
              <label>职位要求:</label>
              <textarea v-model="tempJob.requirement" class="form-control"></textarea>
            </div>

            <div class="form-group">
              <label>职位描述:</label>
              <textarea v-model="tempJob.description" class="form-control"></textarea>
            </div>

            <div class="form-group">
              <label>标签 (逗号分隔):</label>
              <input type="text" v-model="tempJob.tagsStr" class="form-control" />
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>浏览量:</label>
                <input type="number" v-model.number="tempJob.viewCount" readonly class="form-control readonly-input"/>
              </div>
              <div class="form-group">
                <label>截止时间:</label>
                <input type="datetime-local" v-model="tempJob.deadline" class="form-control" />
              </div>
            </div>
          </form>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="btn cancel-btn">取消</button>
          <button @click="saveChanges" class="btn save-btn">保存</button>
        </div>
      </div>
    </div>

    <!-- 删除确认模态框 -->
    <div v-if="deleteConfirmationOpen" class="modal-overlay" @click.self="closeDeleteConfirmation">
      <div class="modal delete-confirmation-modal">
        <div class="modal-header">
          <h3>确认删除</h3>
          <button @click="closeDeleteConfirmation" class="close-btn">
            &times;
          </button>
        </div>
        <div class="modal-content">
          <p>确定要删除职位 "{{ jobToDelete ? jobToDelete.title : '' }}" 吗？</p>
        </div>
        <div class="modal-footer">
          <button @click="closeDeleteConfirmation" class="btn cancel-btn">取消</button>
          <button @click="deleteJob" class="btn delete-btn">删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import {ref, computed, onMounted, watch, getCurrentInstance} from 'vue';

export default {
  setup() {
    const {proxy} = getCurrentInstance();

    const jobs = ref([]);

    // 获取数据
    const isLoading = ref(false);
    const errorMessage = ref('');

    // 加载职位数据
    const loadJobs = async () => {
      isLoading.value = true;
      errorMessage.value = '';
      try {
        const user = JSON.parse(localStorage.getItem("xm-user") || '{}');
        if (!user.employerId) {
          throw new Error('未获取到用户ID，请重新登录');
        }

        const res = await proxy.$request.get(`/job/listByEmployerId/${user.employerId}`);

        if (res.code === '200') {
          jobs.value = res.data || [];
        } else {
          throw new Error(res.msg || '加载数据失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('加载数据出错:', error);
      } finally {
        isLoading.value = false;
      }
    };

    // 在组件挂载时加载数据
    onMounted(() => {
      loadJobs();
    });

    // 搜索和排序状态
    const searchQuery = ref('');
    const sortOrder = ref('asc');

    // 分页状态
    const currentPage = ref(1);
    const pageSize = ref(4);

    // 格式化日期时间
    const formatDateTime = (datetime) => {
      if (!datetime) return '';
      return new Date(datetime).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      });
    };

    // 格式化日期
    const formatDate = (date) => {
      if (!date) return '';
      return new Date(date).toLocaleDateString('zh-CN');
    };

    // 计算过滤后的工作数据
    const filteredJobs = computed(() => {
      return jobs.value.filter(job =>
          job.title.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
          job.position.toLowerCase().includes(searchQuery.value.toLowerCase())
      );
    });

    // 排序后的数据
    const sortedJobs = computed(() => {
      return [...filteredJobs.value].sort((a, b) => {
        if (sortOrder.value === 'asc') {
          return a.viewCount - b.viewCount;
        } else {
          return b.viewCount - a.viewCount;
        }
      });
    });

    // 分页数据
    const paginatedJobs = computed(() => {
      const startIndex = (currentPage.value - 1) * pageSize.value;
      return sortedJobs.value.slice(startIndex, startIndex + pageSize.value);
    });

    // 总页数
    const totalPages = computed(() => {
      return Math.ceil(filteredJobs.value.length / pageSize.value);
    });

    // 搜索和排序变化时重置到第一页
    watch([searchQuery, sortOrder], () => {
      currentPage.value = 1;
    });

    // 分页操作
    const prevPage = () => {
      if (currentPage.value > 1) {
        currentPage.value--;
      }
    };

    const nextPage = () => {
      if (currentPage.value < totalPages.value) {
        currentPage.value++;
      }
    };

    // 模态框相关状态
    const detailModalOpen = ref(false);
    const editModalOpen = ref(false);
    const selectedJob = ref(null);
    const tempJob = ref({});

    // 打开详情模态框
    const openDetailModal = (job) => {
      selectedJob.value = job;
      detailModalOpen.value = true;
    };

    // 打开编辑模态框
    const openEditModal = (job) => {
      selectedJob.value = job;
      // 复制对象以避免直接修改原数据
      // 将tags数组转换为字符串用于编辑
      tempJob.value = {
        ...job,
        tagsStr: job.tags.join(', ')
      };
      editModalOpen.value = true;
    };

    // 关闭所有模态框
    const closeModal = () => {
      detailModalOpen.value = false;
      editModalOpen.value = false;
      selectedJob.value = null;
      tempJob.value = {};
    };

    // 保存更改
    const saveChanges = async () => {
      if (selectedJob.value && tempJob.value) {
        // 将tags字符串转换回数组
        const updatedJob = {
          ...tempJob.value,
          tags: tempJob.value.tagsStr ?
              tempJob.value.tagsStr.split(',').map(tag => tag.trim()).filter(tag => tag) :
              []
        };


        try {
          const res = await proxy.$request.put('/job/update', updatedJob);
          if (res.code === '200') {
            // 更新本地数据
            const index = jobs.value.findIndex(j => j.jobId === selectedJob.value.jobId);
            if (index !== -1) {
              jobs.value[index] = updatedJob;
            }
          } else {
            throw new Error(res.msg || '更新失败');
          }
        } catch (error) {
          errorMessage.value = error.message;
          console.error('更新数据出错:', error);
        } finally {
          closeModal();
        }
      }
    };

    // 删除提示框状态
    const deleteConfirmationOpen = ref(false);
    const jobToDelete = ref(null);

    // 打开删除确认提示框
    const confirmDelete = (job) => {
      jobToDelete.value = job;
      deleteConfirmationOpen.value = true;
    };

    // 关闭删除确认提示框
    const closeDeleteConfirmation = () => {
      deleteConfirmationOpen.value = false;
      jobToDelete.value = null;
    };

    // 确认删除
    const deleteJob = async () => {
      if (jobToDelete.value && jobToDelete.value.jobId) {
        try {
          const res = await proxy.$request.delete(`/job/delete?jobId=${jobToDelete.value.jobId}`);
          if (res.code === '200') {
            // 从 jobs 数组中移除已删除的工作
            jobs.value = jobs.value.filter(job => job.jobId !== jobToDelete.value.jobId);
          } else {
            throw new Error(res.msg || '删除失败');
          }
        } catch (error) {
          errorMessage.value = error.message;
          console.error('删除数据出错:', error);
        } finally {
          closeDeleteConfirmation();
        }
      }
    };

    return {
      jobs,
      searchQuery,
      sortOrder,
      paginatedJobs,
      detailModalOpen,
      editModalOpen,
      selectedJob,
      tempJob,
      openDetailModal,
      openEditModal,
      closeModal,
      saveChanges,
      currentPage,
      pageSize,
      totalPages,
      prevPage,
      nextPage,
      formatDateTime,
      formatDate,
      deleteConfirmationOpen,
      jobToDelete,
      confirmDelete,
      closeDeleteConfirmation,
      deleteJob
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

.header h1 {
  font-size: 24px;
  font-weight: 600;
}

.controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  background-color: #f8fafc;
  border-bottom: 1px solid #e2e8f0;
}

.search-input {
  padding: 10px 15px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background-color: white;
  font-size: 14px;
  min-width: 300px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  transition: border-color 0.3s;
}

.search-input:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.sort-select {
  padding: 10px 15px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background-color: white;
  font-size: 14px;
  cursor: pointer;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  transition: all 0.3s;
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23334155'%3E%3Cpath d='M7 10l5 5 5-5z'%3E%3C/path%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
}

.sort-select:hover {
  border-color: #a1a1aa;
}

.sort-select:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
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

.edit-btn {
  background-color: #8b5cf6;
  color: white;
}

.edit-btn:hover {
  background-color: #7c3aed;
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

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: #334155;
}

.form-control {
  width: 100%;
  padding: 10px 15px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background-color: white;
  font-size: 14px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
  transition: border-color 0.3s;
}

.form-control:focus {
  border-color: #3b82f6;
  outline: none;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.job-detail p {
  margin-bottom: 10px;
  line-height: 1.5;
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

.edit-btn:hover {
  background: #059669;
}

.delete-btn {
  background: #ef4444;
  color: white;
}

.delete-confirmation-modal .modal-content p {
  margin: 0;
  font-size: 16px;
  color: #334155;
}
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
}

.page-btn {
  padding: 8px 16px;
  margin: 0 10px;
  background: #3b82f6;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.3s;
}

.page-btn:disabled {
  background: #cbd5e1;
  cursor: not-allowed;
}

.page-btn:not(:disabled):hover {
  background: #2563eb;
}

.page-info {
  font-size: 14px;
  color: #334155;
  margin: 0 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .controls {
    flex-direction: column;
    gap: 15px;
    padding: 15px 20px;
  }

  th, td {
    padding: 12px 10px;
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

  .header h1 {
    font-size: 20px;
  }

  .controls {
    padding: 10px 15px;
  }

  .search-input, .sort-select {
    width: 100%;
    min-width: unset;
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


