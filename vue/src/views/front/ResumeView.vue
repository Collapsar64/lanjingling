<template>
  <div class="content-container" style="width: 80%">
    <div class="content" >
      <!-- 基础信息 -->
      <section class="section">
        <div class="section-title">基础信息</div>
        <div class="basic-info">
          <div class="avatar-container" @mouseenter="hoverAvatar = true" @mouseleave="hoverAvatar = false">
            <img
                class="photo"
                :src="seekerInfo.avatarUrl || 'https://via.placeholder.com/80'"
                alt="个人照片"
                :style="{ filter: hoverAvatar ? 'blur(2px)' : 'none' }"
            />
            <button v-if="hoverAvatar" class="upload-avatar-btn" @click="triggerAvatarUpload">修改头像</button>
            <input type="file" ref="avatarInput" style="display:none" accept="image/png" @change="handleAvatarUpload" />
          </div>
          <div class="info">
            <div class="name" style="font-size: 25px">
              <template v-if="isDescriptionEditing" >
                姓名：<el-input  v-model="seekerInfo.realName" style="width: 200px"/>
              </template>
              <template v-else>
                {{ seekerInfo.realName }}
              </template>
            </div>

            <div class="details">
              <template v-if="isDescriptionEditing">
                性别：
                <el-select v-model="seekerInfo.gender" placeholder="请选择" style="width: 80px">
                  <el-option label="男" value="男"></el-option>
                  <el-option label="女" value="女"></el-option>
                </el-select>
                年龄：
                <el-input v-model.number="seekerInfo.age" style="width: 60px; margin-left: 20px" />
              </template>
              <template v-else>
                <span>性别：{{ seekerInfo.gender }}</span>
                <span style="margin-left: 20px">年龄：{{ seekerInfo.age }}岁</span>
              </template>
            </div>

            <div class="details">
              <template v-if="isDescriptionEditing">
                所在地：
                <el-select v-model="seekerInfo.currentCity" placeholder="请选择城市" style="width: 120px">
                  <el-option label="北京" value="北京"></el-option>
                  <el-option label="上海" value="上海"></el-option>
                  <el-option label="广州" value="广州"></el-option>
                  <el-option label="深圳" value="深圳"></el-option>
                  <el-option label="杭州" value="杭州"></el-option>
                  <el-option label="成都" value="成都"></el-option>
                  <el-option label="其他" value="其他"></el-option>
                </el-select>
                工作经验：
                <el-input v-model.number="seekerInfo.workExperience" style="width: 60px; margin-left: 20px" />
                学历：
                <el-select v-model="seekerInfo.education" placeholder="请选择" style="width: 100px; margin-left: 20px">
                  <el-option label="小学" value="小学"></el-option>
                  <el-option label="初级中学" value="初级中学"></el-option>
                  <el-option label="高级中学" value="高级中学"></el-option>
                  <el-option label="大学专科" value="大学专科"></el-option>
                  <el-option label="大学本科" value="大学本科"></el-option>
                  <el-option label="硕士研究生" value="硕士研究生"></el-option>
                  <el-option label="博士研究生" value="博士研究生"></el-option>
                  <el-option label="其他" value="其他"></el-option>
                </el-select>
              </template>
              <template v-else>
                <span>所在地：{{ seekerInfo.currentCity }}</span>
                <span style="margin-left: 20px">工作经验：{{ seekerInfo.workExperience }}年</span>
                <span style="margin-left: 20px">学历：{{ seekerInfo.education }}</span>
              </template>
            </div>

            <div class="contact">
              <template v-if="isDescriptionEditing">
                <div>联系电话：<el-input v-model="seekerInfo.phone" style="width: 180px" /></div>
                <div>邮箱：<el-input v-model="seekerInfo.email" style="width: 220px; margin-top: 5px" /></div>
              </template>
              <template v-else>
                <div>联系电话：{{ seekerInfo.phone }}</div>
                <div>邮箱：{{ seekerInfo.email }}</div>
              </template>
            </div>
          </div>
          <template v-if="!isDescriptionEditing">
            <button class="edit-btn" @click="startDescriptionEdit()">编辑</button>
          </template>
        </div>
        <div class="actions">

          <template v-if="isDescriptionEditing">
            <el-button type="success" plain class="save-btn" @click="saveBaseEdit">保存</el-button>
            <el-button type="danger" plain class="cancel-btn" @click="cancelDescriptionEdit()">取消</el-button>
          </template>
        </div>
      </section>

      <!-- 优势介绍 -->
      <section class="section">
        <div class="section-header">
          <div class="section-title">优势介绍</div>
        </div>
        <div class="line-with-edit">
          <template v-if="isIntroductionEditing">
            <el-input
                type="textarea"
                :rows="2"
                placeholder="请输入内容"
                v-model="introduction">
            </el-input>
          </template>
          <template v-else>
            <div class="textarea-box">{{ introduction }}</div>
          </template>
          <div>
            <template v-if="!isIntroductionEditing">
              <button class="edit-btn" @click="startIntroductionEdit">编辑</button>
            </template>

          </div>
        </div>
        <div v-if="isIntroductionEditing" style="display: flex; gap: 10px; margin-top: 10px">
          <el-button type="success" plain class="save-btn" @click="saveIntroductionEdit">保存</el-button>
          <el-button type="danger" plain class="cancel-btn" @click="cancelIntroductionEdit">取消</el-button>
        </div>
      </section>

      <!-- 求职期望 -->
      <section class="section">
        <div class="section-header">
          <div class="section-title">求职期望</div>
        </div>
        <div class="line-with-edit expectation">
          <div class="line-wrap">

            <!-- 行业 -->
            <div class="line">
              <label>行业：</label>
              <template v-if="isExpectationEditing">
                <el-select v-model="expectedInfo.industry" placeholder="请选择行业" style="width: 200px;">
                  <el-option
                      :key="null"
                      :label="'请选择'"
                      :value="null"
                  />
                  <el-option
                      v-for="(positions, category) in industryOptions"
                      :key="category"
                      :label="category"
                      :value="category"
                  ></el-option>
                </el-select>
              </template>
              <template v-else>
                <div class="textarea-box">{{ expectedInfo.industry }}</div>
              </template>
            </div>

            <!-- 地区 -->
            <div class="line">
              <label>地区：</label>
              <template v-if="isExpectationEditing">
                <el-select v-model="expectedInfo.province" placeholder="请选择省份" style="width: 150px;" @change="handleProvinceChange">
                  <el-option
                      :key="null"
                      :label="'请选择'"
                      :value="null"
                  />
                  <el-option
                      v-for="(cities, province) in cityOptions"
                      :key="province"
                      :label="province"
                      :value="province"
                  ></el-option>
                </el-select>
                <el-select v-model="expectedInfo.city" placeholder="请选择城市" style="width: 150px;" v-if="expectedInfo.province">
                  <el-option
                      :key="null"
                      :label="'请选择'"
                      :value="null"
                  />
                  <el-option
                      v-for="city in filteredCities"
                      :key="city"
                      :label="city"
                      :value="city"
                  ></el-option>
                </el-select>
              </template>
              <template v-else>
                <div class="textarea-box">{{ expectedInfo.province }} - {{ expectedInfo.city }}</div>
              </template>
            </div>

            <!-- 月薪 -->
            <div class="line">
              <label>月薪：</label>
              <template v-if="isExpectationEditing">
                <el-input v-model.number="expectedInfo.salaryMin" style="width: 80px;" /> 千元/月 ~
                <el-input v-model.number="expectedInfo.salaryMax" style="width: 80px;" /> 千元/月
              </template>
              <template v-else>
                <div class="textarea-box">{{ expectedInfo.salaryMin }}</div>千元/月 ~
                <div class="textarea-box">{{ expectedInfo.salaryMax }}</div>千元/月
              </template>
            </div>
          </div>

          <!-- 编辑按钮 -->
          <div>
            <template v-if="!isExpectationEditing">
              <button class="edit-btn" @click="startExpectationEdit">编辑</button>
            </template>
            <template v-else>
              <el-button type="success" plain class="save-btn" @click="saveExpectedEdit">保存</el-button>
              <el-button type="danger" plain class="cancel-btn" @click="cancelExpectationEdit">取消</el-button>
            </template>
          </div>
        </div>
      </section>



      <!-- 工作经历 -->
      <section class="section">
        <div class="section-title">工作经历</div>

        <div v-if="workInfoList.length">
          <div
              v-for="(exp, index) in workInfoList"
              :key="exp.experienceId"
              class="experience exp-box"
          >
            <div class="exp-header exp-header-dark" style="background: #2c3e90">
              <div class="exp-title">
                <template v-if="editingWorkIndex === index">
                  <el-input v-model="exp.firmName" placeholder="公司名称" style="width: 120px" />
                  -
                  <el-input v-model="exp.position" placeholder="职位" style="width: 100px" />
                </template>
                <template v-else>
                  {{ exp.firmName }} - {{ exp.position }}
                </template>
              </div>
              <div class="actions">
                <template v-if="editingWorkIndex === index">
                  <el-button type="success" plain class="save-btn" @click="saveEditWork(index)">保存</el-button>
                  <el-button type="danger" plain class="cancel-btn" @click="cancelEditWork">取消</el-button>
                </template>
                <template v-else>
                  <button class="edit-btn" @click="startEditWork(index)">编辑</button>
                  <el-button type="danger" :icon="Delete" circle class="del-btn" @click="deleteWork(index)" style="background: #ff1e00"></el-button>
                </template>
              </div>
            </div>
            <div class="exp-content-light">
              <div class="exp-content-text">
                <template v-if="editingWorkIndex === index">
                  描述:
                  <el-input
                      type="textarea"
                      :rows="2"
                      placeholder="请输入内容"
                      v-model="exp.description">
                  </el-input>
                  时间:
                  <el-input v-model="exp.startDate" type="date" />
                  -
                  <el-input v-model="exp.endDate" type="date" />
                </template>
                <template v-else>
                  描述: {{ exp.description || '无' }}<br/>
                  时间: {{ exp.startDate || '未填写' }} - {{ exp.endDate || '未填写' }}
                </template>
              </div>
            </div>
          </div>
        </div>
        <div v-else>暂无工作经历</div>

        <el-button type="primary" plain class="add-btn" style="margin-top: 10px" @click="addWorkExp">+</el-button>
      </section>

      <!-- 教育经历 -->
      <section class="section">
        <div class="section-title">教育经历</div>
        <div v-if="eduInfoList.length">
          <div v-for="(edu, index) in eduInfoList" :key="edu.educationId" class="education edu-box">
            <div class="edu-header edu-header-light" style="background: #2c3e90">
              <div class="edu-title">
                <template v-if="editingEduIndex === index">
                  <select v-model="edu.degree" style="margin-right: 20px">
                    <option value="小学">小学</option>
                    <option value="初级中学">初级中学</option>
                    <option value="高级中学">高级中学</option>
                    <option value="大学专科">大学专科</option>
                    <option value="大学本科">大学本科</option>
                    <option value="硕士研究生">硕士研究生</option>
                    <option value="博士研究生">博士研究生</option>
                    <option value="其他">其他</option>
                  </select>
                  <el-input v-model="edu.schoolName" placeholder="学校" style="width: 120px" />
                  <template v-if="showMajor(edu.degree)">
                    -
                    <el-input v-model="edu.major" placeholder="专业" style="width: 100px" />
                  </template>
                </template>
                <template v-else>
                  <span style="margin-right: 20px">{{ edu.degree }}</span>{{ edu.schoolName }}
                  <template v-if="showMajor(edu.degree)"> - {{ edu.major }}</template>
                </template>
              </div>
              <div class="actions">
                <template v-if="editingEduIndex === index">
                  <el-button type="success" plain class="save-btn" @click="saveEditEdu(index)">保存</el-button>
                  <el-button type="danger" plain class="cancel-btn" @click="cancelEditEdu" >取消</el-button>
                </template>
                <template v-else>
                  <button class="edit-btn" @click="startEditEdu(index)">编辑</button>
                  <el-button type="danger" :icon="Delete" circle class="del-btn" @click="deleteEdu(index)" style="background: #ff1e00"></el-button>
                </template>
              </div>
            </div>
            <div class="exp-content-light">
              <div class="exp-content-text">
                <template v-if="editingEduIndex === index">
                  时间:
                  <el-input v-model="edu.startDate" type="date" />
                  -
                  <el-input v-model="edu.endDate" type="date" />
                </template>
                <template v-else>
                  时间: {{ edu.startDate || '未填写' }} - {{ edu.endDate || '未填写' }}
                </template>
              </div>
            </div>
          </div>
        </div>
        <div v-else>暂无教育经历</div>

        <el-button type="primary" plain class="add-btn" @click="addEdu">+</el-button>
      </section>

      <!-- 其他附件 -->
      <section class="section">
        <div class="section-title">其他附件</div>
        <div class="attachment">
          <div v-if="fileUrl" class="attachment-item">
            <img :src="fileUrl.endsWith('.pdf')
                ? 'https://cdn-icons-png.flaticon.com/512/337/337946.png'
                : 'https://cdn-icons-png.flaticon.com/512/337/337932.png'"
                 class="file-icon" />
            <span class="file-name">{{ fileUrl.split('/').pop() }}</span>
            <el-button type="danger" :icon="Delete" circle class="del-btn" @click="confirmDeleteAttachment"></el-button>
            <el-button type="primary" :icon="Download" circle @click="downloadAttachment"/>
          </div>
          <el-button type="primary" plain v-else class="add-btn" @click="triggerFileSelect">+</el-button>
          <input type="file" ref="fileInput" style="display:none" @change="handleFileUpload" />
        </div>
      </section>
    </div>
  </div>
</template>


<script>
import { ref } from 'vue'
import {
  Check,
  Delete, Download,
  Edit,
  Message,
  Search,
  Star,
} from '@element-plus/icons-vue'

const input = ref('')
export default {
  name: "ResumeView",
  computed: {
    Download() {
      return Download
    },
    Delete() {
      return Delete
    },
    filteredCities() {
      return this.expectedInfo.province ? (this.cityOptions[this.expectedInfo.province] || []) : [];
    }
  },
  mounted() {
    this.loadIndustryOptions();
    this.loadCityOptions();
  },

  data() {
    return {
      resumeId:{},
      seekerId:{},
      seekerInfo: {
        avatarUrl: '',
        realName: '',
        gender: '',
        age: '',
        education: '',
        currentCity: '',
        phone: '',
        email: '',
        workExperience:''
      },
      expectedInfo: {
        industry: '',
        province: '',
        city: '',
        salaryMin: '',
        salaryMax: '',
      },
      introduction: '',
      workInfoList: [], // 注意：多条
      eduInfoList: [],  // 注意：多条
      fileUrl: '',
      isDescriptionEditing: false,
      isIntroductionEditing: false,
      isExpectationEditing: false,
      editingWorkIndex: null,
      editingEduIndex: null,
      hoverAvatar: false,
      industryOptions: {}, // 行业字典
      cityOptions: {},     // 省份:城市列表
    };
  },
  created() {
    this.loadData();
  },
  methods:{
    showMajor(degree) {
      return ["大学专科", "大学本科", "硕士研究生", "博士研究生"].includes(degree);
    },
    loadData() {
      let user = JSON.parse(localStorage.getItem("xm-user") || '{}')
      this.$request.get("http://localhost:9090/resume/detail", {
        params:{
          seekerId:user.seekerId,
        }
      }).then(res => {
        console.log("接口返回：", res)
        if(res.code === '200') {
          this.resumeId = res.data.resumeId
          this.seekerId = res.data.seekerId
          this.seekerInfo.avatarUrl = res.data.avatarUrl
          this.seekerInfo.realName = res.data.realName
          this.seekerInfo.gender = res.data.gender === 'MALE' ? '男' : (res.data.gender === 'FEMALE' ? '女' : '')
          this.seekerInfo.age = res.data.age
          this.seekerInfo.education = res.data.education
          this.seekerInfo.currentCity = res.data.currentCity
          this.seekerInfo.phone = res.data.phone
          this.seekerInfo.email = res.data.email
          this.seekerInfo.workExperience = res.data.workExperience

          this.expectedInfo.city = res.data.expectedCity
          this.expectedInfo.salaryMin = res.data.expectedSalaryMin
          this.expectedInfo.salaryMax = res.data.expectedSalaryMax
          this.expectedInfo.industry = res.data.expectedIndustry

          this.introduction = res.data.selfIntroduction
          this.workInfoList = res.data.workExperienceList
          this.eduInfoList = res.data.educationList
          this.fileUrl = res.data.fileUrl
        }
      });
    },
    checkEditStatus() {
      if (this.isDescriptionEditing || this.isIntroductionEditing || this.isExpectationEditing
          || this.editingWorkIndex !== null || this.editingEduIndex !== null) {
        this.$message.warning("请先保存或取消当前修改");
        return false;
      }
      return true;
    },
    startDescriptionEdit() {
      if (!this.checkEditStatus()) return;
      this.isDescriptionEditing = true;
    },
    cancelDescriptionEdit() {
      this.isDescriptionEditing = false;
      this.loadData();
    },
    startEditWork(index) {
      if (!this.checkEditStatus()) return;
      this.editingWorkIndex = index;
    },
    cancelEditWork() {
      this.editingWorkIndex = null;
      this.loadData();
    },
    async saveEditWork(index) {
      try {
        const exp = this.workInfoList[index];
        const payload = {
          resumeId: this.resumeId,
          firmName: exp.firmName,
          position: exp.position,
          description: exp.description,
          startDate: exp.startDate,
          endDate: exp.endDate,
        };

        // 判断是新增还是修改
        if (exp.experienceId) {
          // 有id，走修改
          const res = await this.$request.put("http://localhost:9090/workExperience/update", {
            experienceId: exp.experienceId,
            ...payload
          });
          if (res.code === '200') {
            this.editingWorkIndex = null;
            this.loadData();
            this.$message.success("保存成功");
          } else {
            this.$message.error(res.message || "保存失败");
          }
        } else {
          // 无id，走新增
          console.log('哈姆',payload);
          const res = await this.$request.post("http://localhost:9090/workExperience/add", payload);
          if (res.code === '200') {
            this.editingWorkIndex = null;
            this.loadData();
            this.$message.success("添加成功");
          } else {
            this.$message.error(res.message || "添加失败");
          }
        }
      } catch (e) {
        console.error("保存失败：", e);
        this.$message.error("保存失败");
      }
    },
    deleteWork(index) {
      if (!this.checkEditStatus()) return;
      this.$confirm('确定要删除这条工作经历吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const experienceId = this.workInfoList[index].experienceId;
          const res = await this.$request.delete("http://localhost:9090/workExperience/delete", {
            params: {
              workExperienceId: experienceId
            }
          });
          if (res.code === '200') {
            this.workInfoList.splice(index, 1); // 前端从列表中移除
            this.$message.success("删除成功");
          } else {
            this.$message.error(res.message || "删除失败");
          }
        } catch (e) {
          console.error("删除失败：", e);
          this.$message.error("删除失败");
        }
      }).catch(() => {});
    },
    addWorkExp() {
      if (!this.checkEditStatus()) return;
      this.workInfoList.push({
        firmName: '',
        position: '',
        description: '',
        startDate: '',
        endDate: ''
      });
      this.editingWorkIndex = this.workInfoList.length - 1;
    },
    // 教育经历
    addEdu() {
      if (!this.checkEditStatus()) return;
      this.eduInfoList.push({
        schoolName: '',
        major: '',
        degree: '',
        startDate: '',
        endDate: ''
      });
      this.editingEduIndex = this.eduInfoList.length - 1;
    },

    startEditEdu(index) {
      if (!this.checkEditStatus()) return;
      this.editingEduIndex = index;
    },

    cancelEditEdu() {
      this.editingEduIndex = null;
      this.loadData();
    },

    async saveEditEdu(index) {
      try {
        const edu = this.eduInfoList[index];
        const payload = {
          resumeId: this.resumeId,
          schoolName: edu.schoolName,
          major: edu.major,
          degree: edu.degree,
          startDate: edu.startDate,
          endDate: edu.endDate,
        };

        if (edu.educationId) {
          // 修改
          const res = await this.$request.put("http://localhost:9090/education/update", {
            educationId: edu.educationId,
            ...payload
          });
          if (res.code === '200') {
            this.editingEduIndex = null;
            this.loadData();
            this.$message.success("保存成功");
          } else {
            this.$message.error(res.message || "保存失败");
          }
        } else {
          // 新增
          const res = await this.$request.post("http://localhost:9090/education/add", payload);
          if (res.code === '200') {
            this.editingEduIndex = null;
            this.loadData();
            this.$message.success("添加成功");
          } else {
            this.$message.error(res.message || "添加失败");
          }
        }
      } catch (e) {
        console.error("保存失败：", e);
        this.$message.error("保存失败");
      }
    },

    deleteEdu(index) {
      if (!this.checkEditStatus()) return;
      this.$confirm('确定要删除这条教育经历吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          const educationId = this.eduInfoList[index].educationId;
          const res = await this.$request.delete("http://localhost:9090/education/delete", {
            params: { educationId }
          });
          if (res.code === '200') {
            this.eduInfoList.splice(index, 1);
            this.$message.success("删除成功");
          } else {
            this.$message.error(res.message || "删除失败");
          }
        } catch (e) {
          console.error("删除失败：", e);
          this.$message.error("删除失败");
        }
      }).catch(() => {});
    },
    async saveDescriptionEdit() {
      try {
        console.log("111",this.seekerId)
        // 构造要提交的对象
        const payload = {
          seekerId: this.seekerId,
          accountId: this.seekerInfo.accountId,
          realName: this.seekerInfo.realName,
          avatarUrl: this.seekerInfo.avatarUrl,
          gender: this.seekerInfo.gender === '男' ? 'MALE' : (this.seekerInfo.gender === '女' ? 'FEMALE' : null),
          age: this.seekerInfo.age,
          education: this.seekerInfo.education,
          currentCity: this.seekerInfo.currentCity,
          workExperience: this.seekerInfo.workExperience,
          phone: this.seekerInfo.phone,
          email: this.seekerInfo.email,
          expectedCity: this.expectedInfo.city,
          expectedSalaryMin: this.expectedInfo.salaryMin,
          expectedSalaryMax: this.expectedInfo.salaryMax,
          expectedIndustry: this.expectedInfo.industry,
          selfIntroduction: this.introduction
        };

        console.log("???",payload);

        // 校验必须参数
        if (!payload.seekerId) {
          this.$message.error("缺少seekerId，无法保存");
          return;
        }

        // 调用接口
        const res = await this.$request.put("http://localhost:9090/seeker/update", payload);

        if (res.code === '200') {
          this.isDescriptionEditing = false;
          this.loadData(); // 重新加载数据
          this.$message.success("保存成功");
        } else {
          this.$message.error(res.message || "保存失败");
        }

      } catch (error) {
        console.error("保存基础信息失败：", error);
        this.$message.error("保存失败，请稍后重试");
      }
    },
    startIntroductionEdit() {
      if (!this.checkEditStatus()) return;
      this.isIntroductionEditing = true;
    },
    cancelIntroductionEdit() {
      this.isIntroductionEditing = false;
      this.loadData();
    },

    startExpectationEdit() {
      if (!this.checkEditStatus()) return;
      this.isExpectationEditing = true;
    },
    cancelExpectationEdit() {
      this.isExpectationEditing = false;
      this.loadData();
    },
    async saveBaseEdit() {
      try {
        await this.saveDescriptionEdit(); // 调用原来的
        this.isDescriptionEditing = false;
        this.loadData();
      } catch (e) {
        console.error(e);
      }
    },
    async saveIntroductionEdit() {
      try {
        await this.saveDescriptionEdit(); // 调用原来的
        this.isIntroductionEditing = false;
        this.loadData();
      } catch (e) {
        console.error(e);
      }
    },
    async saveExpectedEdit() {
      try {
        await this.saveDescriptionEdit(); // 调用原来的
        this.isExpectationEditing = false;
        this.loadData();
      } catch (e) {
        console.error(e);
      }
    },
    triggerFileSelect() {
      this.$refs.fileInput.click();
    },

    async handleFileUpload(event) {
      const file = event.target.files[0];
      if (!file) return;
      const formData = new FormData();
      formData.append("file", file);

      try {
        // 1. 上传文件
        const uploadRes = await this.$request.post("http://localhost:9090/files/upload", formData, {
          headers: { "Content-Type": "multipart/form-data" }
        });

        if (uploadRes.code === '200') {
          const fileUrl = uploadRes.data;
          this.$message.success("文件上传成功");

          // 2. 更新简历表
          const updateRes = await this.$request.put("http://localhost:9090/resume/update", {
            resumeId: this.resumeId,
            fileUrl: fileUrl
          });

          if (updateRes.code === '200') {
            this.fileUrl = fileUrl;
            this.$message.success("文件链接已保存到简历");
            this.loadData();
          } else {
            this.$message.error(updateRes.message || "保存文件链接失败");
          }
        } else {
          this.$message.error(uploadRes.message || "文件上传失败");
        }
      } catch (e) {
        console.error("文件上传异常：", e);
        this.$message.error("文件上传失败");
      }
    },

    async saveAttachmentUrl() {
      try {
        const payload = {
          seekerId: this.seekerId,
          fileUrl: this.fileUrl
        };
        console.log("???",payload);
        const res = await this.$request.put("http://localhost:9090/seeker/update", payload);
        if (res.code === '200') {
          this.$message.success("文件链接已保存到简历");
          this.loadData();
        } else {
          this.$message.error(res.message || "文件链接保存失败");
        }
      } catch (e) {
        console.error("保存附件链接异常：", e);
        this.$message.error("文件链接保存失败");
      }
    },
    confirmDeleteAttachment() {
      this.$confirm('是否确认删除附件？', '提示', {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.deleteAttachment();
      }).catch(() => {
        // 取消删除，无操作
      });
    },

    async deleteAttachment() {
      try {
        // 只保留文件名部分，如：1697438073596-avatar.png
        const fileName = this.fileUrl.split('/').pop();

        const res = await this.$request.delete(`http://localhost:9090/files/${fileName}`);
        if (res.code === '200' || !res.code) { // 删除接口可能无code返回，适当调整
          this.fileUrl = '';
          // this.$message.success('附件删除成功');
          // 可调用loadData刷新或清理其它状态
        } else {
          this.$message.error(res.message || '附件删除失败');
        }


        const res2 = await this.$request.put('http://localhost:9090/resume/update', {
          resumeId: this.resumeId,
          fileUrl: ""
        });
        if (res2.code === '200' || !res.code) { // 删除接口可能无code返回，适当调整
          this.$message.success('附件删除成功');
          // 可调用loadData刷新或清理其它状态
        } else {
          this.$message.error(res.message || '附件删除失败');
        }
      } catch (e) {
        console.error('删除附件异常', e);
        this.$message.error('附件删除失败');
      }
    },

    async downloadAttachment() {
      if (!this.fileUrl) {
        this.$message.warning('没有可下载的附件');
        return;
      }

      try {
        // 获取文件名
        const fileName = this.fileUrl.split('/').pop();

        // 使用fetch获取文件
        const response = await fetch(this.fileUrl);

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
        document.body.removeChild(link);
        window.URL.revokeObjectURL(blobUrl);

        this.$message.success('文件下载开始');
      } catch (error) {
        console.error('下载失败:', error);
        this.$message.error('文件下载失败');
      }
    },



    triggerAvatarUpload() {
      this.$refs.avatarInput.click();
    },
    async handleAvatarUpload(event) {
      const file = event.target.files[0];
      if (!file) return;
      if (!file.type.includes('png')) {
        this.$message.error("请上传 PNG 格式图片");
        return;
      }
      const formData = new FormData();
      formData.append("file", file);

      try {
        const uploadRes = await this.$request.post("http://localhost:9090/files/upload", formData, {
          headers: { "Content-Type": "multipart/form-data" }
        });

        if (uploadRes.code === '200') {
          this.seekerInfo.avatarUrl = uploadRes.data; // 更新头像链接
          await this.saveDescriptionEdit(); // 调用你的保存方法
          this.$message.success("头像已更新");
          this.loadData();
        } else {
          this.$message.error(uploadRes.message || "头像上传失败");
        }
      } catch (e) {
        console.error("头像上传异常：", e);
        this.$message.error("头像上传失败");
      }
    },
    loadIndustryOptions() {
      this.$request.get('http://localhost:9090/industry/categoryMap').then(res => {
        if (res.code === '200') {
          this.industryOptions = res.data;
        }
      });
    },
    loadCityOptions() {
      this.$request.get('http://localhost:9090/province/categoryMap').then(res => {
        if (res.code === '200') {
          this.cityOptions = res.data;
        }
      });
    },
    handleProvinceChange() {
      this.expectedInfo.city = '';
    }


  }

}
</script>


<style scoped>

.content {
  padding: 20px;
}
.section {
  background: #fff;
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 20px;
}
.section-title {
  display: inline-block; /* 让它和文字等宽 */
  background: #eee;
  padding: 5px 10px;
  border-radius: 4px;
  font-weight: bold;
  font-size: 18px;
  margin-bottom: 10px;
}
.basic-info, .expectation, .experience, .education, .attachment {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.photo {
  width: 80px;
  height: 80px;
  border-radius: 50%;
}
.info {
  flex-grow: 1;
}
.textarea-box {
  background: #f5f5f5;
  padding: 10px;
  flex-grow: 1;
}
.edit-btn, .del-btn, .add-btn {
  margin-left: 10px;
  padding: 2px 8px;
  cursor: pointer;
}
.add-btn {
  width: 30px;
  height: 30px;
  font-size: 20px;
}
.exp-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}
.file-icon {
  width: 40px;
  height: 40px;
  margin-right: 10px;
}
.content-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}
.left-group {
  display: flex;
  align-items: center;
}
/* 页面整体背景色 */
.resume-page {
  background-color: #f5f5f5;
  min-height: 100vh; /* 保证铺满高度 */
}
.edit-btn {
  border: none;
  background: none;
  color: #2c3e90; /* 蓝色 */
  font-size: 14px;
}

.line-with-edit {
  display: flex;
  align-items: center;
}
.line-with-edit .textarea-box {
  flex: 1; /* 占满宽度 */
  margin-right: 10px;
}
.line-with-edit .line {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  gap: 4px;
}


.expectation {
  flex-direction: row;      /* 横向排列 */
  align-items: center;      /* 上下居中 */
  justify-content: space-between; /* 左右分散：左边三行，右边按钮 */
}

.expectation .line label {
  width: 50px;
  font-weight: 600;
  text-align: right;
  flex-shrink: 0;
}
.expectation .line-wrap {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.expectation .line-wrap > .line:not(:nth-child(3)) .textarea-box {
  flex-grow: 1;
  min-width: 300px;
}

.expectation .line-wrap > .line:nth-child(3) .textarea-box {
  flex-grow: 0 !important;
  width: 100px;
  min-width: unset;
  max-width: 100px;
}

.experience.exp-box {
  flex-direction: column;
  width: 100%;
  margin-bottom: 16px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0,0,0,0.03);
  border: none;
}
.exp-header-dark {
  background: rgba(51, 51, 51, 0.74);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px;
  font-weight: bold;
  font-size: 16px;
}
.exp-title {
  flex: 1;
  word-break: break-all;
}
.exp-header-dark .actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.exp-header-dark .edit-btn {
  color: #fff;
  background: rgba(255,255,255,0.08);
  border-radius: 4px;
  padding: 2px 10px;
  font-size: 14px;
}
.exp-header-dark .del-btn {
  color: #fff;
  background: transparent;
  font-size: 20px;
  border: none;
  margin-left: 8px;
}
.exp-content-light {
  background: #f5f5f5;
  padding: 16px;
  width: 100%;
}
.exp-content-text {
  color: #333;
  font-size: 15px;
  line-height: 1.7;
  word-break: break-all;
}
.education.edu-box {
  flex-direction: column;
  width: 100%;
  margin-bottom: 16px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0,0,0,0.03);
  border: none;
}
.edu-header-light {
  width: 100%;
  background: rgba(51, 51, 51, 0.74);
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  font-weight: bold;
  font-size: 16px;
}
.edu-header-light .edit-btn {
  color: #fff;
  background: rgba(255,255,255,0.08);
  border-radius: 4px;
  padding: 2px 10px;
  font-size: 14px;
}
.edu-header-light .del-btn {
  color: #fff;
  background: transparent;
  font-size: 20px;
  border: none;
  margin-left: 8px;
}
.avatar-container {
  position: relative;
  width: 80px;
  height: 80px;
}
.upload-avatar-btn {
  position: absolute;
  bottom: 4px;
  right: 4px;
  background: rgba(0,0,0,0.6);
  color: #fff;
  border: none;
  border-radius: 4px;
  padding: 2px 6px;
  font-size: 12px;
  cursor: pointer;
}
.upload-avatar-btn:hover {
  background: rgba(0,0,0,0.8);
}

</style>