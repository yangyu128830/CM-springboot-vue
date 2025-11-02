<template>
  <div class="hidden-scroll-container" :class="containerClass">
    <slot></slot>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  // 容器高度，可以是固定值或CSS值
  height: {
    type: String,
    default: '100%'
  },
  // 是否显示滚动条（调试用）
  showScrollbar: {
    type: Boolean,
    default: false
  },
  // 滚动方向
  direction: {
    type: String,
    default: 'vertical', // vertical, horizontal, both
    validator: (value) => ['vertical', 'horizontal', 'both'].includes(value)
  },
  // 自定义样式类
  customClass: {
    type: String,
    default: ''
  }
})

const containerClass = computed(() => {
  const classes = ['hidden-scroll-container']
  
  if (props.showScrollbar) {
    classes.push('show-scrollbar')
  }
  
  if (props.direction === 'horizontal') {
    classes.push('scroll-horizontal')
  } else if (props.direction === 'both') {
    classes.push('scroll-both')
  }
  
  if (props.customClass) {
    classes.push(props.customClass)
  }
  
  return classes.join(' ')
})
</script>

<style scoped>
.hidden-scroll-container {
  overflow: hidden;
  position: relative;
  height: v-bind(height);
}

/* 垂直滚动 */
.hidden-scroll-container:not(.scroll-horizontal):not(.scroll-both) {
  overflow-y: auto;
  overflow-x: hidden;
}

/* 水平滚动 */
.hidden-scroll-container.scroll-horizontal {
  overflow-x: auto;
  overflow-y: hidden;
}

/* 双向滚动 */
.hidden-scroll-container.scroll-both {
  overflow: auto;
}

/* 隐藏滚动条 - Firefox */
.hidden-scroll-container:not(.show-scrollbar) {
  scrollbar-width: none;
}

/* 隐藏滚动条 - IE and Edge */
.hidden-scroll-container:not(.show-scrollbar) {
  -ms-overflow-style: none;
}

/* 隐藏滚动条 - Webkit浏览器 */
.hidden-scroll-container:not(.show-scrollbar)::-webkit-scrollbar {
  display: none;
}

/* 显示滚动条时的样式 */
.hidden-scroll-container.show-scrollbar::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.hidden-scroll-container.show-scrollbar::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.hidden-scroll-container.show-scrollbar::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.hidden-scroll-container.show-scrollbar::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 平滑滚动 */
.hidden-scroll-container {
  scroll-behavior: smooth;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hidden-scroll-container {
    -webkit-overflow-scrolling: touch; /* iOS平滑滚动 */
  }
}
</style>

