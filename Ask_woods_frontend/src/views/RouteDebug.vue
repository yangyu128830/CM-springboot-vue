<template>
  <div class="debug-container">
    <h1>路由调试页面</h1>
    
    <div class="debug-section">
      <h3>当前路由信息</h3>
      <pre>{{ routeInfo }}</pre>
    </div>
    
    <div class="debug-section">
      <h3>测试路由跳转</h3>
      <button @click="testRoute('/building-detail/property')">测试物业处</button>
      <button @click="testRoute('/building-detail/security')">测试保安处</button>
      <button @click="testRoute('/building-detail/activity')">测试活动中心</button>
      <button @click="testRoute('/map-summary')">测试地图汇总</button>
    </div>
    
    <div class="debug-section">
      <h3>测试结果</h3>
      <pre>{{ testResult }}</pre>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';

const route = useRoute();
const router = useRouter();
const routeInfo = ref('');
const testResult = ref('');

onMounted(() => {
  routeInfo.value = JSON.stringify({
    path: route.path,
    params: route.params,
    query: route.query,
    fullPath: route.fullPath,
    name: route.name,
    meta: route.meta
  }, null, 2);
});

function testRoute(path) {
  testResult.value = `正在测试路由: ${path}\n`;
  
  // 尝试路由跳转
  try {
    router.push(path);
    testResult.value += `路由跳转成功: ${path}`;
  } catch (error) {
    testResult.value += `路由跳转失败: ${error.message}`;
  }
}
</script>

<style scoped>
.debug-container {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.debug-section {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 5px;
}

pre {
  background: #f5f5f5;
  padding: 10px;
  border-radius: 3px;
  overflow-x: auto;
}

button {
  margin: 5px;
  padding: 10px 15px;
  background: #007bff;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
}

button:hover {
  background: #0056b3;
}
</style>
