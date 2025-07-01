<template>
  <div style="width: 100%">
    <div class="container">
      <div class="content-area">
        <div class="job-list"
             v-infinite-scroll="load"
             >
          <div
              class="job-card"
              v-for="job in jobs"
              :key="index"
              @click="viewJob(job)"
          >
            <div class="job-card-left">
              <img class="job-img"
                   :src="job.logoUrl"
                   alt="">
              <div style="width: 6em; word-break: break-all; font-size: 12px; margin-top: 5px">{{ job.firmName }}</div>
            </div>
            <div class="job-card-main">
              <div class="job-title-row">
                <span class="job-title">{{ job.title }}</span>
                <span class="job-title" style="color: black">[{{ job.province }}-{{ job.city }}]</span>
                <span class="job-title" style="color: #e56c3c">{{ job.salaryMin }}-{{ job.salaryMax }}</span>
                <!--                <span class="urgent" v-if="job.urgent">急聘</span>-->
              </div>
              <span>
                <el-tag style="margin-right: 5px" v-if="job.workExperienceRequired > 0">
                  {{ job.workExperienceRequired }}年以上工作经验
                </el-tag>
                <el-tag style="margin-right: 5px" v-else>
                  工作经验不限
                </el-tag>
                <el-tag>{{ job.ageMin }} - {{ job.ageMax }}岁</el-tag>
              </span>

              <div class="job-tags">{{ (job.tags || []).join('/') }}-{{job.type}}</div>
            </div>
            <div class="job-card-right">
              <!--              <div class="boss-img-box">{{ job.bossName.charAt(0) }}</div>-->
              <img class="boss-img-box"
                   :src="job.avatarUrl"
                   alt="">

              <div class="boss-name">
                {{ job.realName.charAt(0) }}{{ job.gender === 'MALE' ? '先生' : '女士' }}·{{ job.position }}
              </div>
              <!--              <button class="chat-btn">聊一聊</button>-->
            </div>
          </div>

        </div>
      </div>
    </div>

  </div>

</template>

<!--<script lang="ts" setup>-->
<!--import { ref } from 'vue'-->

<!--const count = ref(0)-->
<!--const load = () => {-->
<!--  count.value += 2-->
<!--}-->
<!--</script>-->

<script>
export default {
  name: "HomeView",
  data() {
    return {
      pageNum: 1,
      pageSize: 5,
      total: null,
      jobs: [],
      seekerId: null
    }
  },
  created() {
    let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
    this.seekerId = user.seekerId
    this.load()
  },
  methods: {
    async load() {
      console.log("load")
      if (this.total !== null && this.jobs.length === this.total)
        return

      await this.$request.get("/job/briefInfo/recommend/page", {
        params: {
          seekerId: this.seekerId,
          pageNum: this.pageNum,
          pageSize: this.pageSize,
        }
      }).then(res => {
        if (res.code === '200') {
          this.jobs = this.jobs.concat(res.data?.list || []);
          this.total = res.data?.total
          console.log(res.data.hasNextPage)
          if (res.data.hasNextPage === true)
            this.pageNum++
          console.log("pageNum:" + this.pageNum)
          console.log("res:", res.data.list)
          console.log("data:", this.jobs)
        }
      });
    },

    viewJob(job) {
      // alert(`查看工作详情: ${job.title} - ${job.companyShort}`);
      window.open(`/front/job?jobId=${job.jobId}`, '_blank');
      // 在这里可以添加导航到详细页面的逻辑
    },
  }
}
</script>

<style scoped>
.main-wrapper {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 16px;
  flex: 1;
}

.content-area {
  display: flex;
  margin: 24px auto;
  min-height: 600px;
}

.job-list {
  flex: 1;
  margin-right: 32px;
}

.job-card {
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  display: flex;
  align-items: flex-start;
  padding: 20px 24px;
  margin-bottom: 18px;
  transition: transform 0.3s, box-shadow 0.3s;
}

.job-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px #d0d0d8;
}

.job-card-left {
  margin-right: 18px;
}

.job-img {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233a8b;
  font-weight: bold;
}

.job-card-main {
  flex: 1;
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

.urgent {
  background: #e23c3c;
  color: #fff;
  border-radius: 4px;
  padding: 2px 8px;
  font-size: 14px;
  margin-left: 8px;
}

.job-info {
  color: #666;
  font-size: 15px;
  margin-bottom: 4px;
}

.job-tags {
  color: #999;
  font-size: 14px;
}

.job-card-right {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 110px;
  margin-left: 24px;
}

.boss-img-box {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f0f0f0;
  overflow: hidden;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233a8b;
  font-weight: bold;
  font-size: 14px;
}

.boss-name {
  font-size: 15px;
  color: #233a8b;
  margin-bottom: 8px;
  text-align: center;
}

.chat-btn {
  background: #233a8b;
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 6px 18px;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.3s;
}

.chat-btn:hover {
  background: #1c2e6e;
}

.qrcode-box {
  width: 220px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 0 16px 0;
  height: fit-content;
  text-align: center;
}

.qrcode-img {
  width: 140px;
  height: 140px;
  background: #f0f0f0;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  color: #233a8b;
  font-weight: bold;
}

.qrcode-text {
  color: #333;
  font-size: 18px;
  line-height: 1.6;
}

.pagination-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 12px;
  padding: 0 8px;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  height: 50px;
}

.pagination {
  display: flex;
  align-items: center;
}

.page {
  display: inline-block;
  min-width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  border-radius: 4px;
  background: #f7f7fa;
  color: #233a8b;
  margin-right: 6px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s;
}

.page:hover {
  background: #e0e0e8;
}

.page.active {
  background: #233a8b;
  color: #fff;
}

.page-input {
  width: 36px;
  height: 24px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  margin: 0 4px;
  text-align: center;
}

footer {
  background: #233a8b;
  color: #fff;
  padding: 30px 0;
  margin-top: 50px;
}

.footer-content {
  display: flex;
  justify-content: space-between;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.footer-section {
  flex: 1;
}

.footer-title {
  font-size: 18px;
  margin-bottom: 15px;
  font-weight: bold;
}

.footer-links {
  list-style: none;
}

.footer-links li {
  margin-bottom: 8px;
}

.footer-links a {
  color: #ddd;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: #fff;
  text-decoration: underline;
}

.copyright {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #3a4d9c;
  color: #aaa;
  font-size: 14px;
}

@media (max-width: 768px) {
  .content-area {
    flex-direction: column;
  }

  .qrcode-box {
    width: 100%;
    margin-top: 20px;
  }

  .job-list {
    margin-right: 0;
  }

  .filter-row {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-label {
    margin-bottom: 8px;
  }

  .navbar {
    padding: 0 16px;
  }

  .brand {
    font-size: 24px;
  }

  .nav-item {
    margin-left: 16px;
    font-size: 16px;
  }

  .job-card {
    flex-direction: column;
  }

  .job-card-right {
    margin-left: 0;
    margin-top: 15px;
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }

  .boss-info {
    display: flex;
    align-items: center;
  }

  .boss-img-box {
    margin-right: 10px;
    margin-bottom: 0;
  }

  .pagination-row {
    flex-direction: column;
    height: auto;
    padding: 10px;
  }

  .pagination {
    margin-top: 10px;
    flex-wrap: wrap;
    justify-content: center;
  }

  .footer-content {
    flex-direction: column;
  }

  .footer-section {
    margin-bottom: 20px;
  }

  .modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
  }

  .modal-content {
    background: #fff;
    border-radius: 8px;
    padding: 24px;
    max-width: 800px;
    width: 90%;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
    position: relative;
  }

  .close-modal {
    position: absolute;
    top: 10px;
    right: 10px;
    font-size: 24px;
    cursor: pointer;
    color: #666;
  }

  .close-modal:hover {
    color: #333;
  }

  .job-list-modal {
    max-height: 400px;
    overflow-y: auto;
  }

  .job-card-modal {
    border-bottom: 1px solid #e6e6e6;
    padding: 12px 0;
    cursor: pointer;
    transition: background 0.3s;
  }

  .job-card-modal:last-child {
    border-bottom: none;
  }

  .job-card-modal:hover {
    background: #f7f7fa;
  }
}
</style>
