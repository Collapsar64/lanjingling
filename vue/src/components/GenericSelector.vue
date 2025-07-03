<template>
  <el-dialog
      v-model="dialogVisible"
      :title="title"
      width="50%"
      height="500px"
  >
    <div class="selector-container">
      <!-- 左侧一级选项列表 -->
      <div class="primary-list">
        <el-scrollbar>
          <el-menu
              :default-active="selectedPrimary"
              @select="handlePrimarySelect"
          >
            <el-menu-item
                v-for="(items, primaryItem) in data"
                :key="primaryItem"
                :index="primaryItem"
            >
              {{ primaryItem }}
            </el-menu-item>
          </el-menu>
        </el-scrollbar>
      </div>

      <!-- 右侧二级选项列表 -->
      <div class="secondary-list">
        <el-scrollbar>
          <el-radio-group v-model="selectedSecondary">
            <div
                v-for="item in currentSecondaryItems"
                :key="item"
                class="item"
            >
              <el-radio :label="item" border size="small" style="margin: 5px">
                {{ item }}
              </el-radio>
            </div>
          </el-radio-group>
        </el-scrollbar>
      </div>
    </div>

    <template #footer>
      <el-button @click="cancel">取消</el-button>
      <el-button type="primary" @click="confirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed } from 'vue';

const props = defineProps({
  title: {
    type: String,
    default: '请选择'
  },
  data: {
    type: Object,
    required: true
  },
  modelValue: {
    type: Object,
    default: () => ({})
  }
});

const emit = defineEmits(['update:modelValue', 'confirm']);

const dialogVisible = ref(false);
const selectedPrimary = ref('');
const selectedSecondary = ref('');

// 计算当前选中的二级选项列表
const currentSecondaryItems = computed(() => {
  return selectedPrimary.value ? props.data[selectedPrimary.value] : [];
});

// 打开对话框
const open = () => {
  // 初始化选中状态
  if (props.modelValue.primary && props.data[props.modelValue.primary]) {
    selectedPrimary.value = props.modelValue.primary;
    selectedSecondary.value = props.modelValue.secondary || '';
  } else if (Object.keys(props.data).length > 0) {
    // 默认选择第一个一级选项和它的第一个二级选项
    const firstPrimary = Object.keys(props.data)[0];
    selectedPrimary.value = firstPrimary;
    if (props.data[firstPrimary].length > 0) {
      selectedSecondary.value = props.data[firstPrimary][0];
    }
  }
  dialogVisible.value = true;
};

// 选择一级选项
const handlePrimarySelect = (primary) => {
  selectedPrimary.value = primary;
  // 默认选择该一级选项的第一个二级选项
  if (props.data[primary].length > 0) {
    selectedSecondary.value = props.data[primary][0];
  } else {
    selectedSecondary.value = '';
  }
};

// 取消选择
const cancel = () => {
  dialogVisible.value = false;
};

// 确认选择
const confirm = () => {
  const result = {
    primary: selectedPrimary.value,
    secondary: selectedSecondary.value
  };
  emit('update:modelValue', result);
  emit('confirm', result);
  dialogVisible.value = false;
};

// 暴露open方法供父组件调用
defineExpose({ open });
</script>

<style scoped>
.selector-container {
  display: flex;
  //height: 100%;
  height: 400px; /* 设置固定高度，确保滚动条生效 */
}

.primary-list {
  width: 30%;
  border-right: 1px solid var(--el-border-color);
}

.secondary-list {
  flex: 1;
  padding-left: 20px;
}

.item {
  padding: 8px 0;
}

.el-scrollbar {
  height: 100%;
}

.el-menu {
  border-right: none;
}
</style>