<template>
  <div v-if="show" class="drawer-mask" @click.self="close">
    <div class="drawer-panel">
      <div class="drawer-header">
        <span>功能菜单</span>
        <button class="drawer-close" @click="close">×</button>
      </div>
      <ul class="drawer-list">
        <li @click="go('/feed')">通知</li>
        <li @click="go('/profile')">个人中心</li>
        <li @click="go('/collection')">收藏</li>
        <li @click="go('/contacts')">通讯录</li>
        <li @click="go('/about')">关于</li>
      </ul>
    </div>
  </div>
</template>
<script setup>
import { useRouter } from 'vue-router'
const props = defineProps({ show: Boolean })
const emit = defineEmits(['close'])
const router = useRouter()
function close() { emit('close') }
function go(path) {
  router.push(path)
  close()
}
</script>
<style scoped>
.drawer-mask {
  position: fixed; left: 0; top: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.18); z-index: 9999;
  display: flex; align-items: stretch;
}
.drawer-panel {
  width: 240px; background: #fff; height: 100%;
  box-shadow: 2px 0 24px #A074FF22;
  padding: 0; display: flex; flex-direction: column;
  animation: slideIn 0.3s;
}
@keyframes slideIn { from { transform: translateX(-100%);} to { transform: translateX(0);} }
.drawer-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 18px 18px 0 18px; font-weight: bold; font-size: 18px;
}
.drawer-close {
  background: none; border: none; font-size: 24px; cursor: pointer;
}
.drawer-list {
  list-style: none; padding: 24px 0 0 0; margin: 0;
}
.drawer-list li {
  padding: 16px 24px; font-size: 16px; color: #5B6CFF; cursor: pointer;
  transition: background 0.2s;
}
.drawer-list li:active { background: #f3f3ff; }
</style> 