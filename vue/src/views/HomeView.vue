<template>
  <div class="main-wrapper">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="logo-title">
        <div class="logo">蓝</div>
        <span class="brand">蓝精领</span>
      </div>
      <nav class="nav-menu">
        <span class="nav-item active">首页</span>
        <span class="nav-item">职位搜索</span>
        <span class="nav-item">企业服务</span>
        <span class="nav-item">求职指南</span>
      </nav>
    </header>

    <div class="container" style="width: 80%">
      <!-- 搜索栏 -->


      <div class="search-bar">
        <input class="search-input" v-model="searchQuery" placeholder="搜索职位、公司" />
        <button class="search-btn" @click="filterJobs">搜索</button>
      </div>
      <!-- 搜索栏 -->


      <!-- 搜索模态对话框 -->
      <div class="modal-overlay" v-if="isModalOpen" @click.self="closeModal">
        <div class="modal-content">
          <span class="close-modal" @click="closeModal">&times;</span>
          <h3>搜索结果</h3>
          <div class="job-list-modal">
            <div
                class="job-card-modal"
                v-for="job in filteredJobs"
                :key="job.id"
                @click="viewJob(job)"
            >
              <div class="job-title-row">
                <span class="job-title">{{ job.title }}</span>
<!--                <span class="urgent" v-if="job.urgent">急聘</span>-->
              </div>
              <div class="job-info">{{ job.experience }} {{ job.age }}</div>
              <div class="job-tags">{{ job.tags }}</div>
            </div>
          </div>
        </div>
      </div>
      <!-- 筛选条件 -->
      <div class="filters">
        <div class="filter-row">
          <span class="filter-label">行业</span>
          <select class="filter-select" v-model="selectedIndustry">
            <option value="">选择一个行业</option>
            <option>建筑装修</option>
            <option>餐饮服务</option>
            <option>物流运输</option>
            <option>生产制造</option>
          </select>
        </div>
        <div class="filter-row">
          <span class="filter-label">月薪</span>
          <input class="filter-input short" v-model.number="minSalary" />
          <span class="filter-label">k -</span>
          <input class="filter-input short" v-model.number="maxSalary" />
          <span class="filter-label">k</span>
        </div>
        <div class="filter-row">
          <span class="filter-label">城市</span>
          <span
              class="filter-tag"
              :class="{ active: selectedCity === '' }"
              @click="selectCity('')"
          >
            所有
          </span>
          <span
              class="filter-tag"
              :class="{ active: selectedCity === city }"
              v-for="city in cities"
              :key="city"
              @click="selectCity(city)"
          >
            {{ city }}
          </span>
        </div>
        <div class="filter-row">
          <span class="filter-label">学历</span>
          <span
              class="filter-tag"
              :class="{ active: selectedEducation === '' }"
              @click="selectEducation('')"
          >
            所有
          </span>
          <span
              class="filter-tag"
              :class="{ active: selectedEducation === education }"
              v-for="education in educations"
              :key="education"
              @click="selectEducation(education)"
          >
            {{ education }}
          </span>
        </div>
        <div class="filter-row">
          <span class="filter-label">经验</span>
          <span
              class="filter-tag"
              :class="{ active: selectedExperience === '' }"
              @click="selectExperience('')"
          >
            不限
          </span>
          <span
              class="filter-tag"
              :class="{ active: selectedExperience === experience }"
              v-for="experience in experiences"
              :key="experience"
              @click="selectExperience(experience)"
          >
            {{ experience }}
          </span>
        </div>
        <div class="filter-row">
          <span class="filter-label">年龄</span>
          <input class="filter-input short" v-model.number="minAge" />
          <span class="filter-label">岁 -</span>
          <input class="filter-input short" v-model.number="maxAge" />
          <span class="filter-label">岁</span>
        </div>
        <div class="filter-row">
          <span class="filter-label">企业性质</span>
          <span
              class="filter-tag"
              :class="{ active: selectedCompanyNature === '' }"
              @click="selectCompanyNature('')"
          >
            所有
          </span>
          <span
              class="filter-tag"
              :class="{ active: selectedCompanyNature === nature }"
              v-for="nature in companyNatures"
              :key="nature"
              @click="selectCompanyNature(nature)"
          >
            {{ nature }}
          </span>
        </div>
      </div>

      <div class="content-area">
        <!-- 职位列表 -->
        <div class="job-list">
          <div
              class="job-card"
              v-for="job in jobs"
              :key="index"
              @click="viewJob(job)"
          >
            <div class="job-card-left">
              <img class="job-img" :src="job.logoUrl" alt="" >
              <div style="width: 6em; word-break: break-all; font-size: 12px; margin-top: 5px">{{job.firmName}}</div>
            </div>
            <div class="job-card-main">
              <div class="job-title-row">
                <span class="job-title">{{ job.title }}</span>
                <span class="job-title" style="color: black">[{{job.province}}-{{job.city}}]</span>
                <span class="job-title" style="color: #e56c3c">{{job.salaryMin}}-{{job.salaryMax}}</span>
<!--                <span class="urgent" v-if="job.urgent">急聘</span>-->
              </div>
              <span>
                <el-tag style="margin-right: 5px">
                  {{ job.workExperienceRequired }}年以上工作经验
                </el-tag>
                <el-tag>{{ job.ageMin }} - {{job.ageMax}}岁</el-tag>
              </span>

              <div class="job-tags">{{ (job.tags || []).join('/') }}</div>
            </div>
            <div class="job-card-right">
<!--              <div class="boss-img-box">{{ job.bossName.charAt(0) }}</div>-->
              <img class="boss-img-box" src="https://zzu-huishan.oss-cn-beijing.aliyuncs.com/1747235504856-WtSN8MMfnXp1734ee628ff519bfdbc2e84219183bf39.png" alt="" >

              <div class="boss-name">
                {{ job.realName.charAt(0) }}{{ job.gender === 'male' ? '先生' : '女士' }}·{{ job.position }}
              </div>
<!--              <button class="chat-btn">聊一聊</button>-->
            </div>
          </div>

          <!-- 分页 -->
          <div class="pagination-row">
            <span>共{{ totalFilteredJobs }}条</span>
            <div class="pagination">
              <span
                  class="page"
                  :class="{ active: currentPage === page }"
                  v-for="page in totalPages"
                  :key="page"
                  @click="goToPage(page)"
              >
                {{ page }}
              </span>
              <span class="page" @click="goToPage(currentPage)">前往</span>
              <input class="page-input" v-model.number="gotoPageInput" @keypress.enter="goToPage(gotoPageInput)" />
              <span>页</span>
            </div>
          </div>
        </div>
        <!-- 右侧二维码 -->
        <div class="qrcode-box">
          <div class="qrcode-img">
            扫码关注
          </div>
          <div class="qrcode-text">扫一扫二维码<br/>添加客服</div>
        </div>
      </div>
    </div>

    <footer>
      <div class="footer-content">
        <div class="footer-section">
          <h3 class="footer-title">关于我们</h3>
          <ul class="footer-links">
            <li><a href="#">公司简介</a></li>
            <li><a href="#">发展历程</a></li>
            <li><a href="#">招贤纳士</a></li>
            <li><a href="#">联系我们</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h3 class="footer-title">帮助中心</h3>
          <ul class="footer-links">
            <li><a href="#">常见问题</a></li>
            <li><a href="#">用户协议</a></li>
            <li><a href="#">隐私政策</a></li>
            <li><a href="#">使用指南</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h3 class="footer-title">联系我们</h3>
          <ul class="footer-links">
            <li>客服电话：400-123-4567</li>
            <li>邮箱：contact@lanjingling.com</li>
            <li>地址：北京市朝阳区科技园区88号</li>
          </ul>
        </div>
      </div>
      <div class="copyright">
        © 2023 蓝精领 版权所有 | 京ICP备12345678号
      </div>
    </footer>
  </div>
</template>

<script>
export default {
  name: 'HomeView',
  data() {
    return {
      jobs: [
        {
          id: 1,
          title: "管道疏通【郑州-二七区】20-25K",
          companyShort: "管",
          industry: "建筑装修",
          salary: 20,
          city: "郑州",
          education: "高中或职高",
          experience: "5-10年",
          age: "45岁以下",
          tags: "二七城区/管道疏通/清理",
          bossName: "熊先生",
          bossTitle: "老板",
          urgent: true,
          companyNature: "私营-民营企业"
        },
        {
          id: 2,
          title: "电焊工【北京-海淀区】8-12K",
          companyShort: "焊",
          industry: "生产制造",
          salary: 10,
          city: "北京",
          education: "大专",
          experience: "3-5年",
          age: "45岁以下",
          tags: "熟悉电焊/氩弧焊/1000人",
          bossName: "雷先生",
          bossTitle: "老板",
          urgent: false,
          companyNature: "国有企业"
        },
        {
          id: 3,
          title: "厨师【北京-西城区】10-13K",
          companyShort: "厨",
          industry: "餐饮服务",
          salary: 12,
          city: "北京",
          education: "本科",
          experience: "5年以上",
          age: "45岁以下",
          tags: "大锅菜厨师/10人",
          bossName: "张先生",
          bossTitle: "老板",
          urgent: true,
          companyNature: "政府机关"
        },
        {
          id: 4,
          title: "挖掘机司机【北京-房山区】6-7K",
          companyShort: "挖",
          industry: "物流运输",
          salary: 6,
          city: "北京",
          education: "初中及以下",
          experience: "3年以上",
          age: "45岁以下",
          tags: "北庄建筑公司/5人",
          bossName: "李先生",
          bossTitle: "老板",
          urgent: false,
          companyNature: "中外合营"
        }
      ],
      searchQuery: '',
      selectedIndustry: '',
      minSalary: null,
      maxSalary: null,
      selectedCity: '',
      selectedEducation: '',
      selectedExperience: '',
      minAge: null,
      maxAge: null,
      selectedCompanyNature: '',
      itemsPerPage: 5,
      currentPage: 1,
      gotoPageInput: 1,
      isModalOpen: false // 新增属性
    };
  },


  computed: {
    filteredJobs() {
      let filtered = this.jobs;

      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase();
        filtered = filtered.filter(job =>
            job.title.toLowerCase().includes(query) ||
            job.companyShort.toLowerCase().includes(query)
        );
      }

      if (this.selectedIndustry) {
        filtered = filtered.filter(job => job.industry === this.selectedIndustry);
      }

      if (this.minSalary !== null && this.maxSalary !== null) {
        filtered = filtered.filter(job => job.salary >= this.minSalary && job.salary <= this.maxSalary);
      }

      if (this.selectedCity) {
        filtered = filtered.filter(job => job.city.includes(this.selectedCity));
      }

      if (this.selectedEducation) {
        filtered = filtered.filter(job => job.education === this.selectedEducation);
      }

      if (this.selectedExperience) {
        filtered = filtered.filter(job => job.experience === this.selectedExperience);
      }

      if (this.minAge !== null && this.maxAge !== null) {
        filtered = filtered.filter(job => job.age.includes(`${this.minAge}`) && job.age.includes(`${this.maxAge}`));
      }

      if (this.selectedCompanyNature) {
        filtered = filtered.filter(job => job.companyNature === this.selectedCompanyNature);
      }

      return filtered;
    },
    totalFilteredJobs() {
      return this.filteredJobs.length;
    },
    totalPages() {
      return Math.ceil(this.totalFilteredJobs / this.itemsPerPage);
    },
    paginatedJobs() {
      const start = (this.currentPage - 1) * this.itemsPerPage;
      const end = start + this.itemsPerPage;
      return this.filteredJobs.slice(start, end);
    },
    cities() {
      return [...new Set(this.jobs.map(job => job.city))];
    },
    educations() {
      return [...new Set(this.jobs.map(job => job.education))];
    },
    experiences() {
      return [...new Set(this.jobs.map(job => job.experience))];
    },
    companyNatures() {
      return [...new Set(this.jobs.map(job => job.companyNature))];
    }
  },

  created() {
    this.load()
    console.log("flag" + this.jobs)
  },
  mounted() {
    this.load()
  },
  methods: {

    load() {
      // localStorage.setItem("xm-user", JSON.stringify({ token: 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJhdWQiOiIxLVNFRUtFUiIsImV4cCI6MTc1MTEyMzU1M30.26NSekDd7MKeta9KL7MEoJqyYt-9r19kLmTyGYwam7s' }));

      this.$request.get("http://localhost:9090/job/briefInfo/page", {
      }).then(res => {
        if(res.code === '200') {
          this.jobs = res.data?.list || []
          console.log("请求成功，jobs数据：", this.jobs); // 确保在这里打印
        }

      });

    },

    filterJobs() {
      this.currentPage = 1;
    },
    selectCity(city) {
      this.selectedCity = city;
      this.currentPage = 1;
    },
    selectEducation(education) {
      this.selectedEducation = education;
      this.currentPage = 1;
    },
    selectExperience(experience) {
      this.selectedExperience = experience;
      this.currentPage = 1;
    },
    selectCompanyNature(nature) {
      this.selectedCompanyNature = nature;
      this.currentPage = 1;
    },
    viewJob(job) {
     // alert(`查看工作详情: ${job.title} - ${job.companyShort}`);
      window.open(`/front/job?jobId=${job.jobId}`, '_blank');
      // 在这里可以添加导航到详细页面的逻辑
    },
    goToPage(page) {
      if (page > 0 && page <= this.totalPages) {
        this.currentPage = page;
      }
    },
    openModal() {
      this.isModalOpen = true;
    },
    closeModal() {
      this.isModalOpen = false;
    }
  }
};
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
.navbar {
  background: #233a8b;
  color: #fff;
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 32px;
  justify-content: space-between;
}
.logo-title {
  display: flex;
  align-items: center;
}
.logo {
  width: 48px;
  height: 48px;
  margin-right: 12px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #233a8b;
  font-weight: bold;
  font-size: 20px;
}
.brand {
  font-size: 32px;
  font-weight: bold;
  letter-spacing: 2px;
}
.nav-menu {
  display: flex;
  align-items: center;
}
.nav-item {
  font-size: 18px;
  margin-left: 32px;
  cursor: pointer;
  opacity: 0.8;
  transition: opacity 0.3s;
}
.nav-item:hover {
  opacity: 0.9;
}
.nav-item.active {
  font-weight: bold;
  opacity: 1;
  position: relative;
}
.nav-item.active::after {
  content: '';
  position: absolute;
  bottom: -5px;
  left: 0;
  width: 100%;
  height: 3px;
  background: #fff;
  border-radius: 2px;
}
.search-bar {
  display: flex;
  align-items: center;
  margin: 32px auto 0 auto;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  padding: 24px 32px;
}
.search-input {
  flex: 1;
  height: 40px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 0 16px;
  font-size: 16px;
  margin-right: 16px;
  transition: border-color 0.3s;
}
.search-input:focus {
  border-color: #233a8b;
  outline: none;
}
.search-btn {
  background: #233a8b;
  color: #fff;
  border: none;
  border-radius: 4px;
  height: 40px;
  width: 80px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}
.search-btn:hover {
  background: #1c2e6e;
}
.filters {
  margin: 16px auto 0 auto;
  background: #fff;
  border-radius: 4px;
  box-shadow: 0 2px 8px #e6e6e6;
  padding: 16px 32px;
}
.filter-row {
  display: flex;
  align-items: center;
  margin-bottom: 8px;
  flex-wrap: wrap;
}
.filter-label {
  color: #666;
  font-size: 16px;
  margin-right: 12px;
  min-width: 56px;
}
.filter-select {
  height: 32px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 0 8px;
  font-size: 15px;
  margin-right: 16px;
  cursor: pointer;
}
.filter-input {
  width: 48px;
  height: 28px;
  border: 1px solid #e6e6e6;
  border-radius: 4px;
  padding: 0 8px;
  font-size: 15px;
  margin: 0 4px;
  text-align: center;
}
.filter-input.short {
  width: 36px;
}
.filter-tag {
  background: #f7f7fa;
  color: #666;
  border-radius: 4px;
  padding: 4px 12px;
  margin-right: 8px;
  font-size: 15px;
  cursor: pointer;
  margin-bottom: 4px;
  transition: all 0.3s;
}
.filter-tag:hover {
  background: #e0e0e8;
}
.filter-tag.active {
  background: #e23c3c;
  color: #fff;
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