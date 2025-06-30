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
          <tr v-for="job in paginatedJobs" :key="job.job_id">
            <td>{{ job.job_id }}</td>
            <td>{{ job.title }}</td>
            <td>{{ job.position }}</td>
            <td>{{ job.salary_min }} - {{ job.salary_max }}</td>
            <td>{{ job.age_min }} - {{ job.age_max }}</td>
            <td>{{ job.province }}</td>
            <td>{{ job.city }}</td>
            <td>{{ job.view_count }}</td>
            <td>{{ formatDate(job.deadline) }}</td>
            <td>
              <button class="btn view-btn" @click="openDetailModal(job)">详情</button>
              <button class="btn edit-btn" @click="openEditModal(job)">编辑</button>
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

    <div v-if="detailModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal detail-modal">
        <div class="modal-header">
          <h3>{{ selectedJob.title }} 的详情</h3>
          <button @click="closeModal" class="close-btn">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-content">
          <div class="job-detail">
            <div class="detail-row">
              <div class="detail-column">
                <p><strong>Job ID:</strong> {{ selectedJob.job_id }}</p>
                <p><strong>职位名称:</strong> {{ selectedJob.title }}</p>
                <p><strong>工作类型:</strong> {{ selectedJob.position }}</p>
                <p><strong>薪资范围:</strong> {{ selectedJob.salary_min }} - {{ selectedJob.salary_max }} 元</p>
                <p><strong>年龄范围:</strong> {{ selectedJob.age_min }} - {{ selectedJob.age_max }} 岁</p>
              </div>
              <div class="detail-column">
                <p><strong>工作省份:</strong> {{ selectedJob.province }}</p>
                <p><strong>工作城市:</strong> {{ selectedJob.city }}</p>
                <p><strong>工作地址:</strong> {{ selectedJob.work_address }}</p>
                <p><strong>工作经验要求:</strong> {{ selectedJob.work_experience_required }} 年</p>
                <p><strong>试用期:</strong> {{ selectedJob.probation_period }} 个月</p>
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
                <p><strong>创建时间:</strong> {{ formatDateTime(selectedJob.created_at) }}</p>
                <p><strong>更新时间:</strong> {{ formatDateTime(selectedJob.updated_at) }}</p>
              </div>
              <div class="detail-column">
                <p><strong>截止时间:</strong> {{ formatDateTime(selectedJob.deadline) }}</p>
                <p><strong>浏览量:</strong> {{ selectedJob.view_count }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div v-if="editModalOpen" class="modal-overlay" @click.self="closeModal">
      <div class="modal edit-modal">
        <div class="modal-header">
          <h3>编辑 - {{ selectedJob.title }}</h3>
          <button @click="closeModal" class="close-btn">
            <i class="fas fa-times"></i>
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
                <input type="number" v-model.number="tempJob.salary_min" class="form-control" />
              </div>
              <div class="form-group">
                <label>最高薪资 (元):</label>
                <input type="number" v-model.number="tempJob.salary_max" class="form-control" />
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>最低年龄:</label>
                <input type="number" v-model.number="tempJob.age_min" class="form-control" />
              </div>
              <div class="form-group">
                <label>最高年龄:</label>
                <input type="number" v-model.number="tempJob.age_max" class="form-control" />
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label>工作经验要求 (年):</label>
                <input type="number" v-model.number="tempJob.work_experience_required" class="form-control" />
              </div>
              <div class="form-group">
                <label>试用期 (月):</label>
                <input type="number" v-model.number="tempJob.probation_period" class="form-control" />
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
              <input type="text" v-model="tempJob.work_address" class="form-control" />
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
                <input type="number" v-model.number="tempJob.view_count" readonly class="form-control readonly-input"/>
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
  </div>
</template>

<script>
import { ref, computed, watch } from 'vue';

export default {
  setup() {
    // mock数据库JSON数据
    const jobs = ref([
      {
        job_id: 2,
        employer_id: 3,
        title: "软件工程师",
        requirement: "大专及以上学历，计算机相关专业；3年以上开发经验",
        description: "负责公司产品的后端开发工作，与团队协作完成项目目标。",
        province: "北京市",
        city: "海淀区",
        work_address: "高新技术开发区创新路 123 号",
        work_experience_required: 3,
        salary_min: 10000,
        salary_max: 15000,
        age_min: 22,
        age_max: 35,
        probation_period: 3,
        position: "工程师",
        created_at: "2025-06-28 09:35:07",
        updated_at: "2025-06-29 10:22:39",
        deadline: "2025-06-28 09:17:03",
        view_count: 120,
        tags: ["本科", "硕士"]
      },
      {
        job_id: 3,
        employer_id: 3,
        title: "人力资源专员",
        requirement: "本科及以上学历，人力资源管理专业；1年以上工作经验",
        description: "协助完成招聘、员工关系维护等人力资源日常事务。",
        province: "上海市",
        city: "浦东新区",
        work_address: "医药园区健康大道 456 号",
        work_experience_required: 0,
        salary_min: 8000,
        salary_max: 12000,
        age_min: 20,
        age_max: 35,
        probation_period: 2,
        position: "专员",
        created_at: "2025-06-28 09:35:07",
        updated_at: "2025-06-29 10:25:23",
        deadline: "2025-07-28 09:17:11",
        view_count: 85,
        tags: ["铁路"]
      },
      {
        job_id: 4,
        employer_id: 5,
        title: "建筑设计师",
        requirement: "本科及以上学历，建筑学相关专业；5年以上设计经验",
        description: "负责建筑项目的方案设计、施工图设计等工作。",
        province: "广东省",
        city: "广州市",
        work_address: "建筑大厦广场 789 号",
        work_experience_required: 5,
        salary_min: 20000,
        salary_max: 32000,
        age_min: 22,
        age_max: 45,
        probation_period: 5,
        position: "设计师",
        created_at: "2025-06-28 09:35:07",
        updated_at: "2025-06-29 10:22:39",
        deadline: "2025-09-05 09:25:19",
        view_count: 65,
        tags: ["建筑", "基建"]
      },
      {
        job_id: 5,
        employer_id: 6,
        title: "金融分析师",
        requirement: "硕士及以上学历，金融、经济相关专业；2年以上相关经验",
        description: "对公司金融业务进行数据挖掘和分析，提供投资建议。",
        province: "广东省",
        city: "深圳市",
        work_address: "金融中心大厦 101 号",
        work_experience_required: 2,
        salary_min: 8500,
        salary_max: 13500,
        age_min: 23,
        age_max: 40,
        probation_period: 4,
        position: "分析师",
        created_at: "2025-06-28 09:35:07",
        updated_at: "2025-06-29 10:22:39",
        deadline: "2025-06-28 09:17:34",
        view_count: 48,
        tags: ["建筑", "基建"]
      },
      {
        job_id: 6,
        employer_id: 7,
        title: "课程顾问",
        requirement: "大专及以上学历，教育学相关专业；1年以上工作经验",
        description: "为学员提供课程咨询服务，帮助学员选择合适的课程。",
        province: "四川省",
        city: "成都市",
        work_address: "教育园区知识路 234 号",
        work_experience_required: 1,
        salary_min: 3000,
        salary_max: 6000,
        age_min: 19,
        age_max: 35,
        probation_period: 2,
        position: "顾问",
        created_at: "2025-06-28 09:35:07",
        updated_at: "2025-06-29 10:22:39",
        deadline: "2025-06-23 09:17:30",
        view_count: 99,
        tags: ["建筑", "基建"]
      }
    ]);

    // 搜索和排序状态
    const searchQuery = ref('');
    const sortOrder = ref('asc');

    // 分页状态
    const currentPage = ref(1);
    const pageSize = ref(5);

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
          return a.view_count - b.view_count;
        } else {
          return b.view_count - a.view_count;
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
    const saveChanges = () => {
      if (selectedJob.value && tempJob.value) {
        // 将tags字符串转换回数组
        const updatedJob = {
          ...tempJob.value,
          tags: tempJob.value.tagsStr ?
              tempJob.value.tagsStr.split(',').map(tag => tag.trim()).filter(tag => tag) :
              []
        };

        // 查找原始工作记录在数组中的索引
        const index = jobs.value.findIndex(j => j.job_id === selectedJob.value.job_id);

        if (index !== -1) {
          // 保留原有的employer_id字段不修改
          jobs.value[index] = {
            ...updatedJob,
            employer_id: selectedJob.value.employer_id
          };
        }

        closeModal();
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
      formatDate
    };
  }
};
</script>

<style scoped>
.app-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family: 'Arial', sans-serif;
}

.card {
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 6px rgba(0,0,0,0.1);
  overflow: hidden;
}

.header {
  background: #3b82f6;
  color: white;
  padding: 20px;
  text-align: center;
}

.controls {
  padding: 15px 20px;
  background: #f8fafc;
  display: flex;
  gap: 15px;
  border-bottom: 1px solid #e2e8f0;
}

.search-input {
  flex-grow: 1;
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 16px;
}

.sort-select {
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  background: white;
  font-size: 16px;
}

.table-container {
  overflow-x: auto;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 12px 15px;
  text-align: left;
  border-bottom: 1px solid #e2e8f0;
}

th {
  background: #f1f5f9;
  font-weight: 600;
  color: #334155;
}

tbody tr:hover {
  background: #f8fafc;
}

.btn {
  padding: 6px 12px;
  border-radius: 4px;
  border: none;
  cursor: pointer;
  font-size: 14px;
  margin-right: 5px;
  transition: all 0.3s;
}

.view-btn {
  background: #3b82f6;
  color: white;
}

.view-btn:hover {
  background: #2563eb;
}

.edit-btn {
  background: #10b981;
  color: white;
}

.edit-btn:hover {
  background: #059669;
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

.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: white;
  border-radius: 8px;
  width: 90%;
  max-width: 900px;
  max-height: 90vh;
  overflow-y: auto;
}

.detail-modal {
  max-width: 700px;
}

.edit-modal {
  max-width: 800px;
}

.modal-header {
  padding: 20px;
  background: #3b82f6;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 10;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
}

.close-btn {
  background: transparent;
  border: none;
  color: white;
  font-size: 20px;
  cursor: pointer;
}

.modal-content {
  padding: 20px;
}

.job-detail {
  display: flex;
  flex-direction: column;
}

.detail-row {
  display: flex;
  margin-bottom: 15px;
  flex-wrap: wrap;
}

.detail-column {
  flex: 1;
  min-width: 250px;
  padding-right: 20px;
}

.form-row {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.form-row > * {
  flex: 1;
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
  padding: 8px 12px;
  border: 1px solid #cbd5e1;
  border-radius: 6px;
  font-size: 16px;
}

textarea.form-control {
  min-height: 80px;
  resize: vertical;
}

.modal-footer {
  padding: 15px 20px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.cancel-btn {
  background: #64748b;
  color: white;
}

.cancel-btn:hover {
  background: #475569;
}

.save-btn {
  background: #10b981;
  color: white;
}

.save-btn:hover {
  background: #059669;
}
</style>
