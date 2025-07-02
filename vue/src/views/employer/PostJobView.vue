<template>
  <div class="app-container">
    <div class="card">
      <header class="header">
        <h1>发布招聘信息</h1>
      </header>

      <form @submit.prevent="submitForm" class="job-form">
        <div class="form-group">
          <label for="title">职位名称:</label>
          <input type="text" id="title" v-model="job.title" required class="form-control" />
        </div>

        <!-- 修改：工作类型改为选择器 -->
        <div class="form-group">
          <label for="position">工作类型:</label>
          <div class="selector-wrapper">
            <input type="text" id="position" v-model="job.position" readonly required class="form-control"
                   @click="openPositionSelector" placeholder="点击选择工作类型"/>
            <button type="button" class="selector-btn" @click="openPositionSelector">选择</button>
          </div>
          <GenericSelector ref="positionSelector" title="选择工作类型" :data="positionData"
                           v-model="selectedPositionObj" @confirm="handlePositionConfirm"/>
        </div>

        <!-- 薪资范围 -->
        <div class="form-row">
          <div class="form-group">
            <label for="salaryMin">最低薪资 (元):</label>
            <input type="number" id="salaryMin" v-model.number="job.salaryMin" required class="form-control" />
          </div>
          <div class="form-group">
            <label for="salaryMax">最高薪资 (元):</label>
            <input type="number" id="salaryMax" v-model.number="job.salaryMax" required class="form-control" />
          </div>
        </div>

        <!-- 年龄范围 -->
        <div class="form-row">
          <div class="form-group">
            <label for="ageMin">最低年龄:</label>
            <input type="number" id="ageMin" v-model.number="job.ageMin" required class="form-control" />
          </div>
          <div class="form-group">
            <label for="ageMax">最高年龄:</label>
            <input type="number" id="ageMax" v-model.number="job.ageMax" required class="form-control" />
          </div>
        </div>

        <!-- 经验要求 -->
        <div class="form-row">
          <div class="form-group">
            <label for="workExperienceRequired">工作经验要求 (年):</label>
            <input type="number" id="workExperienceRequired" v-model.number="job.workExperienceRequired" required class="form-control" />
          </div>
          <div class="form-group">
            <label for="probationPeriod">试用期 (月):</label>
            <input type="number" id="probationPeriod" v-model.number="job.probationPeriod" required class="form-control" />
          </div>
        </div>

        <!-- 修改：省份和城市改为选择器 -->
        <div class="form-group">

            <label for="province">工作省份:</label>
            <div class="selector-wrapper">
              <input type="text" id="province" v-model="job.province" readonly required class="form-control"
                     disabled placeholder="请先选择城市"/>
            </div>
          </div>

          <div class="form-group">
            <label for="city">工作城市:</label>
            <div class="selector-wrapper">
              <input type="text" id="city" v-model="job.city" readonly required class="form-control"
                     @click="openCitySelector" placeholder="点击选择城市"/>
              <button type="button" class="selector-btn" @click="openCitySelector">选择</button>
            </div>
            <GenericSelector ref="citySelector" title="选择城市" :data="cityData"
                             v-model="selectedCityObj" @confirm="handleCityConfirm"/>
          </div>

        <div class="form-group">
          <label for="workAddress">工作地址:</label>
          <input type="text" id="workAddress" v-model="job.workAddress" required class="form-control" />
        </div>

        <div class="form-group">
          <label for="requirement">职位要求:</label>
          <textarea id="requirement" v-model="job.requirement" required class="form-control"></textarea>
        </div>

        <div class="form-group">
          <label for="description">职位描述:</label>
          <textarea id="description" v-model="job.description" required class="form-control"></textarea>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label for="education1">学历要求 1:</label>
            <select id="education1" v-model="job.education1" required class="form-control">
              <option value="">请选择学历</option>
              <option value="专科">专科</option>
              <option value="本科">本科</option>
              <option value="硕士">硕士</option>
              <option value="博士及以上">博士及以上</option>
            </select>
          </div>
          <div class="form-group">
            <label for="education2">学历要求 2:</label>
            <select id="education2" v-model="job.education2" required class="form-control">
              <option value="">请选择学历</option>
              <option value="专科">专科</option>
              <option value="本科">本科</option>
              <option value="硕士">硕士</option>
              <option value="博士及以上">博士及以上</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label for="deadline">截止时间:</label>
            <input type="datetime-local" id="deadline" v-model="job.deadline" required class="form-control" />
          </div>
        </div>

        <button type="submit" class="btn submit-btn">提交</button>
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
import { ref, onMounted, computed } from 'vue';
import { getCurrentInstance } from 'vue';
import GenericSelector from "@/components/GenericSelector.vue";

export default {
  components: {
    GenericSelector
  },
  setup() {
    const { proxy } = getCurrentInstance();

    // 表单数据模型
    const job = ref({
      employerId: null,
      title: '',
      requirement: '',
      description: '',
      province: '',
      city: '',
      workAddress: '',
      workExperienceRequired: null,
      salaryMin: null,
      salaryMax: null,
      ageMin: null,
      ageMax: null,
      probationPeriod: null,

      position: '',
      deadline: '',
      education1: '',
      education2: ''
    });

    // 错误和成功消息
    const errorMessage = ref('');
    const successMessage = ref('');

    // 选择器相关数据
    const provinceData = ref({});
    const positionData = ref({});
    const citySelector = ref(null);

    const selectedProvinceObj = ref({});
    const selectedPositionObj = ref({});
    const selectedCityObj = ref({});

    // 获取雇主ID
    const fetchEmployerId = () => {
      const user = JSON.parse(localStorage.getItem("xm-user") || '{}');
      if (!user.employerId) {
        throw new Error('未获取到用户ID，请重新登录');
      }
      return user.employerId;
    };

    // 打开选择器方法


    const openPositionSelector = () => {
      proxy.$refs.positionSelector?.open();
    };
    const openCitySelector = () => {
      if (citySelector.value) {
        citySelector.value.open();
      }
    };


    // 处理选择器确认事件


    const handlePositionConfirm = (position) => {
      job.value.position = position.secondary;
    };

    // 修改城市选择确认处理函数
    // 处理城市选择确认事件
    const handleCityConfirm = (city) => {
      job.value.city = city.secondary;
      job.value.province = city.primary; // 自动设置省份
    };
    // 从后端获取数据
    const fetchData = async () => {
      try {
        // 获取省份数据
        const provinceRes = await proxy.$request.get('/province/categoryMap');
        if (provinceRes.code === '200') {
          provinceData.value = provinceRes.data;
        }

        // 获取职位数据
        const positionRes = await proxy.$request.get('/industry/categoryMap');
        if (positionRes.code === '200') {
          positionData.value = positionRes.data;
        }
      } catch (error) {
        console.error('获取数据出错:', error);
        errorMessage.value = '获取数据失败，请刷新重试';
      }
    };

    // 计算城市数据（根据选择的省份）
    const cityData = computed(() => provinceData.value);

    // 在组件挂载时获取数据
    onMounted(() => {
      try {
        job.value.employerId = fetchEmployerId();
        fetchData();
      } catch (error) {
        errorMessage.value = error.message;
        console.error('获取雇主ID出错:', error);
      }
    });

    // 提交表单事件处理函数
    const submitForm = async () => {
      errorMessage.value = '';
      successMessage.value = '';

      // 将教育信息转换为数组形式
      const formattedJob = {
        ...job.value,
        tags: [job.value.education1, job.value.education2].filter(tag => tag)
      };

      try {
        // 发送POST请求到后端接口
        const res = await proxy.$request.post('/job/add', formattedJob);

        if (res.code === '200') {
          successMessage.value = '职位发布成功！';
          // 清空表单
          job.value = {
            employerId: job.value.employerId,
            title: '',
            requirement: '',
            description: '',
            province: '',
            city: '',
            workAddress: '',
            workExperienceRequired: null,
            salaryMin: null,
            salaryMax: null,
            ageMin: null,
            ageMax: null,
            probationPeriod: null,
            position: '',
            deadline: '',
            education1: '',
            education2: ''
          };
        } else {
          throw new Error(res.msg || '发布失败');
        }
      } catch (error) {
        errorMessage.value = error.message;
        console.error('发布职位出错:', error);
      }
    };

    return {
      job,
      errorMessage,
      successMessage,
      submitForm,
      provinceData,
      positionData,
      cityData,
      citySelector,
      selectedProvinceObj,
      selectedPositionObj,
      selectedCityObj,

      openPositionSelector,
      openCitySelector,

      handlePositionConfirm,
      handleCityConfirm,


    };
  }
};
</script>

<style scoped>
/* 原有样式保留 */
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
  max-width: 600px; /* 调整最大宽度以适应一屏 */
  padding: 20px;
}

.header {
  text-align: center;
  margin-bottom: 20px;
}

.job-form {
  display: flex;
  flex-direction: column;
}

.form-group {
  margin-bottom: 15px;
}

.form-row {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.form-row > * {
  flex: 1;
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
  border-radius: 6px;
  font-size: 16px;
  transition: border-color 0.3s;
}

.form-control:focus {
  border-color: #3b82f6;
  outline: none;
}

textarea.form-control {
  min-height: 80px;
  resize: vertical;
}

.btn {
  padding: 10px 20px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.3s;
}

.submit-btn {
  background: #3b82f6;
  color: white;
}

.submit-btn:hover {
  background: #2563eb;
}

.error-message {
  margin-top: 20px;
  color: #ef4444;
  font-weight: bold;
}

.success-message {
  margin-top: 20px;
  color: #10b981;
  font-weight: bold;
}
/* 新增选择器样式 */
.selector-wrapper {
  position: relative;
  display: flex;
}

.selector-wrapper .form-control {
  flex: 1;
}

.selector-btn {
  background: #3b82f6;
  color: white;
  border: none;
  border-radius: 0 6px 6px 0;
  padding: 0 12px;
  cursor: pointer;
  transition: background 0.3s;
}

.selector-btn:hover {
  background: #2563eb;
}

.selector-btn:disabled {
  background: #cccccc;
  cursor: not-allowed;
}
</style>