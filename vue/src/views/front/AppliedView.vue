<template>
  <div class="main-wrapper">
    <!-- 顶部导航栏 - 修正居中问题 -->

    <!-- 状态筛选 -->
    <div class="filter-tabs">
      <span
          v-for="(tab, index) in tabs"
          :key="index"
          :class="{ active: currentTab === index }"
          @click="currentTab = index"
      >
        {{ tab }}
      </span>
    </div>

    <!-- 职位列表 -->
    <div class="job-list">
      <div v-for="(job, index) in filteredJobs" :key="index" class="job-item">
        <div class="job-info">
          <h3>{{ job.title }}【{{ job.location }}】{{ job.salary }}</h3>
          <div class="job-meta">
            <span>{{ job.experience }}</span>
            <span>{{ job.requirement }}</span>
          </div>
          <p class="job-company">
            {{ job.company }} · {{ job.industry }}
          </p>
        </div>
        <div class="job-status" :class="job.status">{{ job.statusText }}</div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AppliedView',
  data() {
    return {
      tabs: ['全部状态', '已投递', '已查看', '面试邀约', '不合适'],
      currentTab: 0,
      jobs: [
        {
          title: '挖掘机司机',
          location: '北京-房山区',
          salary: '6-7K',
          experience: '3年以上',
          requirement: '45岁以下',
          company: '北京巨威装修有限公司',
          industry: '装饰装修',
          status: 'sent',
          statusText: '已投递'
        },
        {
          title: '电焊工',
          location: '北京-海淀区',
          salary: '8-12K',
          experience: '3-5年',
          requirement: '专科',
          company: '大米科技有限公司',
          industry: '集成电路/半导体/电子',
          status: 'viewed',
          statusText: '已查看'
        },
        {
          title: '厨师',
          location: '北京-西城区',
          salary: '10-13K',
          experience: '5年以上',
          requirement: '45岁以下',
          company: '慧膳动力',
          industry: '大数据/健康',
          status: 'unsuitable',
          statusText: '不合适'
        },
        {
          title: '厨师',
          location: '北京-朝阳区',
          salary: '9-12K',
          experience: '3年以上',
          requirement: '45岁以下',
          company: '慧膳动力',
          industry: '大数据/健康',
          status: 'interview',
          statusText: '面试邀约'
        }
      ]
    }
  },
  computed: {
    filteredJobs() {
      if (this.currentTab === 0) return this.jobs;

      const statusMap = {
        1: 'sent',
        2: 'viewed',
        3: 'interview',
        4: 'unsuitable'
      };

      return this.jobs.filter(job =>
          job.status === statusMap[this.currentTab]
      );
    }
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
}

.main-wrapper {
  min-height: 100vh;
  background-color: #f5f6f8;
  display: flex;
  flex-direction: column;
}

.filter-tabs {
  background: white;
  padding: 15px 30px;
  display: flex;
  border-bottom: 1px solid #eaeaea;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  justify-content: center; /* 确保筛选选项卡居中 */
}

.filter-tabs span {
  margin: 0 16px;
  cursor: pointer;
  font-size: 15px;
  padding: 7px 0;
  position: relative;
  color: #555;
}

.filter-tabs span.active {
  color: #1c4cb0;
  font-weight: bold;
}

.filter-tabs span.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background-color: #1c4cb0;
}

.job-list {
  max-width: 800px;
  margin: 22px auto 0;
  padding: 0 22px;
  width: 100%;
}

.job-item {
  display: flex;
  justify-content: space-between;
  padding: 20px;
  background-color: white;
  border-radius: 6px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  margin-bottom: 14px;
  border: 1px solid #f0f0f0;
}

.job-info {
  width: 85%;
}

.job-info h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #1a2c3e;
}

.job-meta {
  display: flex;
  color: #777;
  font-size: 13px;
  margin-bottom: 8px;
}

.job-meta span {
  display: inline-block;
  margin-right: 12px;
  position: relative;
}

.job-meta span:not(:last-child)::after {
  content: '';
  position: absolute;
  right: -8px;
  top: 50%;
  transform: translateY(-50%);
  width: 1px;
  height: 10px;
  background-color: #ddd;
}

.job-company {
  color: #666;
  font-size: 13px;
  margin-top: 4px;
}

.job-status {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 13px;
  height: 26px;
  display: flex;
  align-items: center;
  font-weight: 500;
  margin: auto 0;
}

.sent {
  background-color: #e6f4ff;
  color: #1677ff;
}

.viewed {
  background-color: #fff9e6;
  color: #fa9d14;
}

.interview {
  background-color: #f6ffed;
  color: #52c41a;
}

.unsuitable {
  background-color: #fff2f0;
  color: #ff4d4f;
}
</style>