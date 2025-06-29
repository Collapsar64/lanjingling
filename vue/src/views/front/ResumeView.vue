<template>
  <div class="resume-page">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="left-group">
        <div class="logo-title">
          <div class="logo">蓝</div>
          <span class="brand">蓝精领</span>
        </div>
        <nav class="nav-menu">
          <span class="nav-item">首页</span>
          <span class="nav-item active">我的简历</span>
          <span class="nav-item">已投简历</span>
        </nav>
      </div>
      <div class="user-info">
        <span>{{ userName }}</span>
        <img class="avatar" src="https://via.placeholder.com/30" alt="头像">
      </div>
    </header>
    <div class="content-container">
      <div class="content">
        <!-- 基础信息 -->
        <section class="section">
          <div class="section-title">基础信息</div>
          <div class="basic-info">
            <img class="photo" src="https://via.placeholder.com/80" alt="个人照片">
            <div class="info">
              <div>{{ baseInfo.name }}，{{ baseInfo.gender }}，{{ baseInfo.age }}岁</div>
              <div>{{ baseInfo.industry }}，{{ baseInfo.experience }}，{{ baseInfo.area }}，{{ baseInfo.education }}</div>
              <div>{{ baseInfo.phone }}，{{ baseInfo.email }}，{{ baseInfo.wechat }}</div>
            </div>
            <button class="edit-btn">编辑</button>
          </div>
        </section>

        <!-- 优势介绍 -->
        <section class="section">
          <div class="section-header">
            <div class="section-title">优势介绍</div>
          </div>
          <div class="line-with-edit">
            <div class="textarea-box">{{ advantageText }}</div>
            <button class="edit-btn">编辑</button>
          </div>
        </section>

        <!-- 求职期望 -->
        <section class="section">
          <div class="section-header">
            <div class="section-title">求职期望</div>
          </div>
          <div class="line-with-edit expectation">
            <div class="line-wrap">
              <div class="line">
                <label>行业：</label>
                <div class="textarea-box">{{ expectation.industry }}</div>
              </div>
              <div class="line">
                <label>地区：</label>
                <div class="textarea-box">{{ expectation.area }}</div>
              </div>
              <div class="line">
                <label>月薪：</label>
                <div class="textarea-box">{{ expectation.minSalary }}</div>千元/月 ~
                <div class="textarea-box">{{ expectation.maxSalary }}</div>千元/月
              </div>
            </div>
            <button class="edit-btn">编辑</button>
          </div>
        </section>


        <!-- 工作经历 -->
        <section class="section">
          <div class="section-title">工作经历</div>
          <div v-for="(exp, index) in workExperiences" :key="index" class="experience exp-box">
            <div class="exp-header exp-header-dark">
              <div class="exp-title">{{ exp.title }}</div>
              <div class="actions">
                <button class="edit-btn">编辑</button>
                <button class="del-btn" @click="removeWorkExp(index)">×</button>
              </div>
            </div>
            <div class="exp-content-light">
              <div class="exp-content-text">{{ exp.content }}</div>
            </div>
          </div>
          <button class="add-btn" @click="addWorkExp">+</button>
        </section>

        <!-- 教育经历 -->
        <section class="section">
          <div class="section-title">教育经历</div>
          <div v-for="(edu, index) in educations" :key="index" class="education edu-box">
            <div class="edu-header edu-header-light">
              <div class="edu-title">{{ edu }}</div>
              <div class="actions">
                <button class="edit-btn">编辑</button>
                <button class="del-btn" @click="removeEdu(index)">×</button>
              </div>
            </div>
          </div>
          <button class="add-btn" @click="addEdu">+</button>
        </section>

        <!-- 其他附件 -->
        <section class="section">
          <div class="section-title">其他附件</div>
          <div class="attachment">
            <div v-if="attachment" class="attachment-item">
              <img v-if="isPdf" src="https://cdn-icons-png.flaticon.com/512/337/337946.png" alt="PDF" class="file-icon" />
              <img v-else-if="isWord" src="https://cdn-icons-png.flaticon.com/512/337/337932.png" alt="Word" class="file-icon" />
              <span class="file-name">{{ attachment }}</span>
              <button class="del-btn" @click="removeAttachment">×</button>
            </div>
            <button v-else class="add-btn" @click="uploadAttachment">+</button>
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const userName = ref('李刚')
const baseInfo = ref({
  name: '李刚',
  gender: '男',
  age: 44,
  industry: '建筑行业',
  experience: '从业23年',
  area: '北京-西城区',
  education: '专科',
  phone: '151****3321',
  email: '16****18@163.com',
  wechat: 'wx****22'
})
const advantageText = ref('我熟悉施工、拆除流程与细节...注重安全高质量完成。')

const expectation = ref({
  industry: '建筑行业',
  area: '北京',
  minSalary: 8,
  maxSalary: 12
})

const workExperiences = ref([
  { title: '2000年3月-2004年7月 北京 中铁七局 工人', content: '在工地上搬砖、和水泥、抗钢筋。' },
  { title: '2004年9月-2012年12月 北京 中建五局 挖掘车司机', content: '开挖掘机做拆除。' },
  { title: '2013年1月-2023年5月 北京 丽家装饰有限公司 叉车司机', content: '开挖掘机和叉车做拆除。' }
])

const educations = ref([
  '大专 李树林乡高等技术学院 1997.9~1999.6'
])

const attachment = ref('resume.docx')
const isWord = computed(() => attachment.value && attachment.value.endsWith('.docx'))
const isPdf = computed(() => attachment.value && attachment.value.endsWith('.pdf'))

function addWorkExp() {
  workExperiences.value.push({ title: '新工作经历', content: '详细内容...' })
}
function removeWorkExp(index) {
  workExperiences.value.splice(index, 1)
}

function addEdu() {
  educations.value.push('新教育经历')
}
function removeEdu(index) {
  educations.value.splice(index, 1)
}

function uploadAttachment() {
  alert('模拟上传文件')
  attachment.value = 'resume.pdf'
}
function removeAttachment() {
  attachment.value = ''
}
</script>

<style scoped>
.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #2c3e90;
  padding: 10px 20px;
  color: #fff;
}
.logo-title {
  display: flex;
  align-items: center;
}
.logo {
  width: 30px;
  height: 30px;
  background-color: #fff;
  color: #2c3e90;
  font-weight: bold;
  text-align: center;
  line-height: 30px;
  border-radius: 50%;
  margin-right: 8px;
}
.brand {
  font-size: 18px;
}
.nav-menu {
  display: flex;
  gap: 20px;
  margin-left: 30px;
}.nav-item {
   margin: 0 10px;
   cursor: pointer;
 }
.nav-menu .active {
  font-weight: bold;
  border-bottom: 2px solid #fff;
}
.user-info {
  display: flex;
  align-items: center;
}
.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  margin-left: 8px;
}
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
  border: 1px solid #ccc;
  margin-right: 15px;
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
  font-weight: 600;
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
  background: #f5f5f5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 16px;
  font-weight: bold;
  font-size: 16px;
}
.edu-title {
  flex: 1;
  word-break: break-all;
}
.edu-header-light .actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.edu-header-light .edit-btn {
  color: #2c3e90;
  background: none;
  border: none;
  font-size: 14px;
}
.edu-header-light .del-btn {
  color: #2c3e90;
  background: none;
  font-size: 20px;
  border: none;
}
</style>