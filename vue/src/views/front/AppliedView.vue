<template>
  <div v-if="loading">加载中...</div>

  <div v-else class="main-wrapper" style="width: 100%">

      <!-- 状态筛选 -->
      <div class="filter-tabs" style="background-color: #f5f6f8" >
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
        <div v-for="(job, index) in filteredJobs" :key="index" class="job-card" >
          <div style="display: flex;" >
            <div class="job-info" @click="viewJob(job)">
              <div class="job-title-row">
                <span class="job-title">{{ job.job.title }}</span>
                <span class="job-title" style="color: black">[{{ job.job.province }}-{{ job.job.city }}]</span>
                <span class="job-title" style="color: #e56c3c">{{ job.job.salaryMin }}-{{ job.job.salaryMax }}</span>
                <!--                <span class="urgent" v-if="job.urgent">急聘</span>-->
              </div>
              <!--            <div class="job-meta">-->
              <!--&lt;!&ndash;              <span>{{ job.job.workExperienceRequired }}</span>&ndash;&gt;-->
              <!--              <span>{{ job.requirement }}</span>-->
              <!--            </div>-->
              <p class="job-company">
                {{ job.job.firmName }} · {{ job.job.industry }}
              </p>
            </div>
            <div class="job-status">
              <div v-if="job.application.status === 'NOTVIEWED'" class="status-notviewed">
                <span class="status-dot"></span>未查看
              </div>
              <div v-else-if="job.application.status === 'VIEWED'" class="status-viewed">
                <span class="status-dot"></span>已查看
              </div>
              <div v-else-if="job.application.status === 'INTERESTING'" class="status-interesting">
                <span class="status-dot"></span>感兴趣
              </div>
              <div v-else-if="job.application.status === 'REJECTED'" class="status-rejected">
                <span class="status-dot"></span>已拒绝
              </div>
              <div v-else class="status-unknown">
                <span class="status-dot"></span>未知
              </div>
              <el-button @click="cancel(job.application.applicationId)">取消</el-button>
            </div>
          </div>
          <div v-if="job.application.employerNotes != null && job.application.employerNotes !== ''"
            style="margin-top: 20px">
            <div>招聘方留言：{{job.application.employerNotes}}</div>
          </div>

        </div>
      </div>
    </div>

</template>

<script>
export default {
  name: 'AppliedView',
  data() {
    return {
      loading: true,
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
  created() {
    this.load()
  },
  methods: {
    async load() {
      this.loading = true;
      let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
      this.$request.get("http://localhost:9090/application/myApplications/" + user.seekerId, {}).then(res => {
        if (res.code === '200') {
          this.jobs = (res.data || []).filter(job => job.application.status !== 'CANCEL');
          this.loading = false;
        }
      });
    },

    viewJob(job) {
      // alert(`查看工作详情: ${job.title} - ${job.companyShort}`);
      window.open(`/front/job?jobId=${job.job.jobId}`, '_blank');
      // 在这里可以添加导航到详细页面的逻辑
    },

    cancel(applicationId) {
      let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
      this.$request.put("http://localhost:9090/application/cancel/" + applicationId, {
        applicationId: this.applicationId
      }).then(res => {
        if(res.code === '200') {
          alert("取消成功")
          load()
        }
      });
    },
  },
  computed: {
    filteredJobs() {
      if (this.currentTab === 0) return this.jobs;

      const statusMap = {
        1: 'NOTVIEWED',
        2: 'VIEWED',
        3: 'INTERESTING',
        4: 'REJECTED'
      };

      return this.jobs.filter(job =>
          job.application.status === statusMap[this.currentTab]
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

.job-card {
  justify-content: space-between;
  padding: 20px;
  background-color: white;
  border-radius: 6px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  margin-bottom: 14px;
  border: 1px solid #f0f0f0;
  transition: transform 0.3s, box-shadow 0.3s; /* 关键：定义过渡属性 */
}
.job-card:hover {
  transform: translateY(-3px);  /* 向上移动3像素 */
  box-shadow: 0 4px 12px #d0d0d8; /* 阴影扩大 */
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
.job-title-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
}

.job-title {
  font-size: 20px;
  font-weight: bold;
  color: #233a8b;
  margin-right: 12px;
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
.job-status div {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
  line-height: 1;
}

.status-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  margin-right: 6px;
}

.status-notviewed {
  white-space: nowrap; /* 强制不换行 */
  color: #666666;
  background-color: #f5f5f5;
}
.status-notviewed .status-dot {
  background-color: #999999;
}

.status-viewed {
  white-space: nowrap; /* 强制不换行 */
  color: #1765D1;
  background-color: #E8F0FE;
}
.status-viewed .status-dot {
  background-color: #1765D1;
}

.status-interesting {
  white-space: nowrap; /* 强制不换行 */
  color: #1A7F37;
  background-color: #E6F4EA;
}
.status-interesting .status-dot {
  background-color: #1A7F37;
}

.status-rejected {
  white-space: nowrap; /* 强制不换行 */
  color: #D32F2F;
  background-color: #FCE8E8;
}
.status-rejected .status-dot {
  background-color: #D32F2F;
}

.status-unknown {
  white-space: nowrap; /* 强制不换行 */
  color: #9C27B0;
  background-color: #F3E5F5;
}
.status-unknown .status-dot {
  background-color: #9C27B0;
}
</style>