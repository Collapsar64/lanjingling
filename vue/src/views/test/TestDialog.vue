<template>
  <div>
    <el-button @click="citySelector.open()">选择城市</el-button>
    <div v-if="selectedCity.primary">
      已选择: {{ selectedCity.primary }} - {{ selectedCity.secondary }}
    </div>

    <GenericSelector
        ref="citySelector"
        title="选择城市"
        :data="cityData"
        v-model="selectedCity"
        @confirm="handleCityConfirm"
    />
  </div>
</template>

<script setup>
import { ref } from 'vue';
import GenericSelector from '@/components/GenericSelector.vue';

const citySelector = ref(null);
const selectedCity = ref({});
const cityData = ref({
  "全部": ["全部"],
  "上海市": ["浦东新区"],
  "广东省": ["广州市", "深圳市"],
  // 其他省份数据...
});

const handleCityConfirm = (city) => {
  console.log('选中的城市:', city);
  // 这里可以执行其他逻辑
};
</script>