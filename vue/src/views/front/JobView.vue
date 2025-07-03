<template>
  <div style="width: 80%;">
    <div class="card" style="display: flex; margin-bottom: 10px">
      <div style="flex: 1; width: 0">
        <div style="display: flex; grid-gap: 20px; align-items: flex-end; margin-bottom: 10px">
          <h1>{{job.title}}</h1>
          <h2 style="padding-bottom: 2px">{{job.province}} - {{job.city}}</h2>
          <h2 style="padding-bottom: 2px; color: #e56c3c">{{job.salaryMin}} - {{job.salaryMax}}</h2>
        </div>
        <span>
          <el-tag style="margin-right: 5px" v-if="job.workExperienceRequired > 0">
            {{ job.workExperienceRequired }}年以上工作经验
          </el-tag>
          <el-tag style="margin-right: 5px" v-else>
            工作经验不限
          </el-tag>
          <el-tag style="margin-right:5px">{{job.ageMin}}岁-{{job.ageMax}}岁</el-tag>
          <el-tag
              v-for="(tag, index) in job.tags"
              :key="index"
              style="margin-right:5px"
          >
           {{ tag }}
          </el-tag>
        </span>
      </div>
      <div style="display: flex">
        <img :src="employer.avatarUrl" alt="" style="width: 70px; height: 70px; border-radius: 50%">
        <div style="margin-left: 10px; margin-top: 10px">
          <div style="font-size: 20px; font-weight: bold">{{employer.realName}}</div>
          <div>{{employer.position}}</div>
        </div>
        <el-button v-if="applicationId === null" style="margin-left: 10px; margin-top: 20px" @click="apply()">投简历</el-button>
        <el-button v-else style="margin-left: 10px; margin-top: 20px" @click="cancel()">取消投递</el-button>
      </div>
    </div>
    <div style="display: flex; grid-gap: 10px">
      <div style="flex: 1; width: 0">
        <div class="card" style="margin-bottom: 10px">
          <h3>工作描述</h3>
          <div>{{job.description}}</div>
        </div>
        <div class="card" style="margin-bottom: 10px">
          <h3>工作地点</h3>
          <div >{{job.workAddress}}</div>
        </div>
        <div class="card" style="margin-bottom: 10px">
          <h3>工作要求</h3>
          <div style="white-space: pre-line; margin-top: 2px">{{job.requirement}}</div>
        </div>
      </div>
      <div class="card" style="width: 350px; ">
        <h3 style="margin-bottom: 20px">公司信息</h3>
        <div style="display: flex; align-items: center; margin-bottom: 10px">
          <img
              :src="firm.logoUrl"
              alt=""
              class="job-img" style="width: 55px; height: 55px; margin-right: 15px;">
          <h4 style="margin: 0;">{{ firm.firmName }}</h4>
        </div>
        <p style="margin-bottom: 10px">企业行业: {{firm.industry}}</p>
        <p style="margin-bottom: 10px">类型: {{firm.type}}</p>
        <p style="margin-bottom: 10px">联系电话: {{firm.phone}}</p>
        <p style="margin-bottom: 10px">公司简介: {{firm.introduction}}</p>

      </div>

    </div>
  </div>
</template>
<script>
export default {
  name: "JobView",
  data() {
    return {
      applicationId: null,
      job: {},
      employer: {},
      firm: {},
    }
  },
  created() {
    const jobId = this.$route.query.jobId;
    let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
    // localStorage.setItem("xm-user", JSON.stringify({ token: 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJhdWQiOiIxLVNFRUtFUiIsImV4cCI6MTc1MTEwODY1OH0.Z9UH94oX2zQFnpJnGt31UZmjiWkD32kdLtcDNK_mdGA' }));
    this.$request.get("http://localhost:9090/job/detail", {
      params: {
        jobId: jobId
      }
    }).then(res => {
      if(res.code === '200') {
        this.job = res.data.job
        this.employer = res.data.employer
        this.firm = res.data.firm
      }
    });

    this.$request.get("http://localhost:9090/application/condition", {
      params: {
        jobId: jobId,
        seekerId: user.seekerId,
      }
    }).then(res => {
      if(res.code === '200') {
        const validApplications = (res.data || []).filter(
            item => item.status !== 'CANCEL'
        );
        console.log("valid", validApplications)
        if (validApplications.length === 0) {
          this.applicationId = null;
        } else {
          this.applicationId = validApplications[0].applicationId;
        }
      } else {
        this.applicationId = null;
      }
    }).catch(error => {
      console.error('获取申请信息失败:', error);
      this.applicationId = null;
    });

    this.$request.put("http://localhost:9090/job/addViewCount/" + jobId, {
    }).then(res => {

    });

  },
  watch: {
    'job.title': {
      immediate: true, // 初始化时立即执行
      handler(newVal) {
        if (newVal && this.firm?.firmName) {
          document.title = `${newVal} - ${this.firm.firmName}招聘信息`;
        }
      }
    }
  },
  mounted() {
    // 初始化设置
    // document.title = `${this.job.title} - ${this.job.firmName}招聘信息`;
  },
  methods: {
    apply() {
      let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
      this.$request.post("http://localhost:9090/application/add", {
        seekerId: user.seekerId,
        jobId: this.job.jobId,
        status: 'NOTVIEWED'
      }).then(res => {
        if(res.code === '200') {
          this.applicationId = res.data
          alert("投递简历成功")
        }
      });
    },
    cancel() {
      if(this.applicationId === null)
        return
      alert("id" + this.applicationId )
      let user = JSON.parse(localStorage.getItem("xm-user") || '{}')  // 获取缓存的用户信息
      this.$request.put("http://localhost:9090/application/cancel/" + this.applicationId, {
          applicationId: this.applicationId
      }).then(res => {
        if(res.code === '200') {
          this.applicationId = null
          alert("取消成功")
        }
      });
    }
  }
}
</script>
<style>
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
</style>