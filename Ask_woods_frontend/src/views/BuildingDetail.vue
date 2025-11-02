<template>
  <div class="activity-page activity-mobile-container">
    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="goBack" title="返回汇总">返回</button>
      
      <!-- 顶部标题 -->
      <header class="activity-header">
      </header>
      
      <!-- 艺术字标题 -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">{{ buildingInfo.title }}</h1>
      </div>
    </div>

    <!-- 建筑详情内容 -->
    <section class="activity-list">      
      <!-- 添加小地图预览 -->
      <div class="preview-map-container">
        <div ref="miniMapDiv" class="preview-map"></div>
        <div class="map-label">3D地图预览</div>
      </div>

      <!-- 位置信息 -->
      <div class="building-info-card">
        <div class="info-item">
          <span class="info-label">具体位置：</span>
          <span class="info-value">{{ buildingInfo.location }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">开放时间：</span>
          <span class="info-value">{{ buildingInfo.time }}</span>
        </div>
        <div class="info-item">
          <span class="info-label">联系电话：</span>
          <span class="info-value">{{ buildingInfo.phone }}</span>
        </div>
      </div>

      <!-- 路线指引 -->
      <div class="route-guide">
        <h3 class="guide-title">怎么走？</h3>
        <div class="guide-steps">
          <div class="step-item" v-for="(step, index) in buildingInfo.steps" :key="index">
            <div class="step-number">{{ index + 1 }}</div>
            <div class="step-content">{{ step }}</div>
          </div>
        </div>
      </div>

      <!-- 高德地图导航 -->
      <div class="navigation-options">
        <button class="nav-btn primary" @click="openAmapRoute">
          <span class="nav-icon">🚗</span>
          高德地图导航
        </button>
      </div>
      

    </section>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router';
import { onMounted, ref, nextTick } from 'vue';
import locations from '@/locations';

const router = useRouter();
const route = useRoute();
const buildingInfo = ref({
  title: '',
  imgUrl: '',
  location: '',
  time: '',
  phone: '',
  steps: [],
  coords: null // 添加坐标属性
});

// 小地图DOM引用
const miniMapDiv = ref(null);
let miniMap = null;



// 动态加载高德地图JS API
function loadAmapScript() {
  return new Promise((resolve, reject) => {
    if (window.AMap) {
      return resolve(window.AMap);
    }
    
    // 检查是否已经存在相同的script标签
    const existingScript = document.querySelector('script[src*="webapi.amap.com"]');
    if (existingScript) {
      // 如果已存在，等待它加载完成
      const checkAMap = () => {
        if (window.AMap) {
          resolve(window.AMap);
        } else {
          setTimeout(checkAMap, 100);
        }
      };
      checkAMap();
      return;
    }
    
    const script = document.createElement('script');
    script.type = 'text/javascript';
    script.src = `https://webapi.amap.com/maps?v=2.1Beta&key=1a7f2f1d818d7cc8d4d0561d673b399b&plugin=AMap.ControlBar`;
    
    script.onload = () => {
      console.log('高德地图API加载成功');
      resolve(window.AMap);
    };
    
    script.onerror = (error) => {
      console.error('高德地图API加载失败:', error);
      reject(error);
    };
    
    // 设置超时处理
    const timeout = setTimeout(() => {
      reject(new Error('高德地图API加载超时'));
    }, 10000); // 10秒超时
    
    script.onload = () => {
      clearTimeout(timeout);
      console.log('高德地图API加载成功');
      resolve(window.AMap);
    };
    
    document.head.appendChild(script);
  });
}

// 初始化小地图
function initMiniMap() {
  if (!buildingInfo.value.coords || !miniMapDiv.value) {
    console.log('地图初始化条件不满足:', {
      coords: buildingInfo.value.coords,
      div: miniMapDiv.value
    });
    return;
  }
  
  // 验证坐标数据
  if (!Array.isArray(buildingInfo.value.coords) || buildingInfo.value.coords.length !== 2) {
    console.error('坐标数据格式错误:', buildingInfo.value.coords);
    if (miniMapDiv.value) {
      miniMapDiv.value.innerHTML = '<div style="display: flex; align-items: center; justify-content: center; height: 100%; color: #666; font-size: 14px;">坐标数据错误</div>';
    }
    return;
  }
  
  const [lng, lat] = buildingInfo.value.coords;
  if (typeof lng !== 'number' || typeof lat !== 'number' || isNaN(lng) || isNaN(lat)) {
    console.error('坐标数据无效:', buildingInfo.value.coords);
    if (miniMapDiv.value) {
      miniMapDiv.value.innerHTML = '<div style="display: flex; align-items: center; justify-content: center; height: 100%; color: #666; font-size: 14px;">坐标数据无效</div>';
    }
    return;
  }
  
  loadAmapScript().then((AMap) => {
    try {
      // 优化Canvas性能：设置willReadFrequently属性
      const originalGetContext = HTMLCanvasElement.prototype.getContext;
      HTMLCanvasElement.prototype.getContext = function(type, attributes = {}) {
        if (type === '2d') {
          attributes.willReadFrequently = true;
        }
        return originalGetContext.call(this, type, attributes);
      };
      
      // 检测设备性能，决定使用2D还是3D地图
      const isLowPerformanceDevice = () => {
        const canvas = document.createElement('canvas');
        const gl = canvas.getContext('webgl') || canvas.getContext('experimental-webgl');
        if (!gl) return true;
        
        const debugInfo = gl.getExtension('WEBGL_debug_renderer_info');
        if (debugInfo) {
          const renderer = gl.getParameter(debugInfo.UNMASKED_RENDERER_WEBGL);
          return renderer.includes('Intel') || renderer.includes('Software');
        }
        return false;
      };
      
      const use3D = !isLowPerformanceDevice();
      
      // 创建地图（根据设备性能选择2D或3D）
      miniMap = new AMap.Map(miniMapDiv.value, {
        viewMode: use3D ? '3D' : '2D',
        pitch: use3D ? 50 : 0,
        zoom: 17,
        center: buildingInfo.value.coords,
        rotateEnable: use3D,
        pitchEnable: use3D,
        mapStyle: 'amap://styles/whitesmoke',
        buildingAnimation: use3D,
        expandZoomRange: true,
        // 添加性能优化配置
        renderMode: 'canvas',
        preloadMode: true,
        animateEnable: true,
        dragEnable: true,
        zoomEnable: true,
        doubleClickZoom: true,
        keyboardEnable: false, // 禁用键盘控制以减少性能开销
        jogEnable: false, // 禁用缓动以减少性能开销
        scrollWheel: true,
        touchZoom: true,
        showIndoorMap: false // 禁用室内地图以减少性能开销
      });
      
      // 只在3D模式下添加建筑物图层（优化性能）
      if (use3D) {
        const buildings = new AMap.Buildings({
          zooms: [16, 20],
          zIndex: 10,
          heightFactor: 1.2, // 降低高度因子以减少渲染负担
          opacity: 0.8, // 降低透明度以减少渲染负担
          visible: true
        });
        miniMap.addLayer(buildings);
      }
      
      // 添加目标位置标记（优化性能）
      new AMap.Marker({
        map: miniMap,
        position: buildingInfo.value.coords,
        // 使用默认图标以减少网络请求和渲染负担
        icon: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
        offset: new AMap.Pixel(-10, -20),
        label: {
          content: buildingInfo.value.title,
          direction: 'top',
          offset: new AMap.Pixel(0, -5),
          style: {
            fontSize: '12px',
            color: '#333',
            backgroundColor: 'rgba(255,255,255,0.8)',
            padding: '2px 6px',
            borderRadius: '4px'
          }
        }
      });
      
      // 添加简化版控制栏（优化性能）
      miniMap.addControl(new AMap.ControlBar({
        position: {
          right: '10px',
          top: '10px'
        },
        showControlButton: true,
        showZoomBar: true,
        showRotateButton: false, // 禁用旋转按钮以减少性能开销
        showPitchButton: false   // 禁用倾斜按钮以减少性能开销
      }));
      
      console.log(`地图初始化成功 (${use3D ? '3D' : '2D'}模式)`);
      
      // 更新地图标签
      const mapLabel = document.querySelector('.map-label');
      if (mapLabel) {
        mapLabel.textContent = `${use3D ? '3D' : '2D'}地图预览`;
      }
      
      // 添加性能监控
      if (process.env.NODE_ENV === 'development') {
        miniMap.on('complete', () => {
          console.log('地图渲染完成');
        });
        
        miniMap.on('error', (error) => {
          console.error('地图渲染错误:', error);
        });
      }
    } catch (error) {
      console.error('地图初始化失败:', error);
      // 如果地图初始化失败，显示错误信息
      if (miniMapDiv.value) {
        miniMapDiv.value.innerHTML = '<div style="display: flex; align-items: center; justify-content: center; height: 100%; color: #666; font-size: 14px;">地图加载失败，请检查网络连接</div>';
      }
    }
  }).catch((error) => {
    console.error('高德地图API加载失败:', error);
    // 如果API加载失败，显示错误信息
    if (miniMapDiv.value) {
      miniMapDiv.value.innerHTML = '<div style="display: flex; align-items: center; justify-content: center; height: 100%; color: #666; font-size: 14px;">地图服务暂时不可用</div>';
    }
  });
}

// 页面加载时根据参数获取建筑信息
onMounted(() => {
  const type = route.params.id;
  console.log('BuildingDetail mounted, type:', type);
  console.log('Route params:', route.params);
  console.log('Route path:', route.path);
  
  // 添加路由错误处理
  if (!type) {
    console.error('建筑类型参数缺失');
    router.replace('/map-summary');
    return;
  }
  
  // 不同建筑的详细信息
  switch(type) {
    case 'property':
      buildingInfo.value = {
        title: '物业处',
        imgUrl: 'property.png',
        location: '社区中心广场东侧100米（3号楼一层）',
        time: '周一至周五 9:00-18:00，周六 9:00-12:00',
        phone: '010-88776655',
        coords: locations['物业处'],
        steps: [
          '从社区大门进入后直行30米至中心广场',
          '沿广场东侧步行50米看到3号楼',
          '一层大厅左侧即为物业办公室'
        ]
      };
      break;
    case 'security':
      buildingInfo.value = {
        title: '保安处',
        imgUrl: 'security.png',
        location: '社区东、西、南、北四个大门均有值班室',
        time: '24小时全天值班',
        phone: '010-88776644（紧急情况可直接拨打）',
        coords: locations['保安处'],
        steps: [
          '就近前往社区任意大门',
          '大门旁玻璃值班室即为保安处',
          '北门为主值班室，可处理复杂问题'
        ]
      };
      break;
    case 'activity':
      buildingInfo.value = {
        title: '社区活动中心',
        imgUrl: 'activity_center.png',
        location: '7号楼与8号楼之间的文化广场旁',
        time: '上午 8:30-12:00，下午 14:00-21:00（节假日无休）',
        phone: '010-88776633',
        coords: locations['社区活动中心'],
        steps: [
          '从中心广场向西步行150米',
          '看到红色屋顶的独立建筑即为活动中心',
          '门口有"社区文化活动中心"标识'
        ]
      };
      break;
    case 'parking':
      buildingInfo.value = {
        title: '停车场',
        imgUrl: 'parking.png',
        location: '地下一层（全社区连通）+ 地面南侧停车场',
        time: '24小时开放',
        phone: '010-88776622（缴费咨询）',
        coords: locations['停车场'],
        steps: [
          '地下停车场：各楼栋电梯直达负一层',
          '地面停车场：从南门进入后右转50米',
          '新能源汽车充电桩在地面停车场东侧'
        ]
      };
      break;
    case 'hospital':
      buildingInfo.value = {
        title: '社区医院',
        imgUrl: 'hospital.png',
        location: '社区西北角（10号楼旁）',
        time: '周一至周六 8:30-17:30，周日休息',
        phone: '010-88776611',
        coords: locations['社区医院'],
        steps: [
          '从中心广场向北步行200米',
          '路过9号楼后继续向北50米',
          '白色建筑带红十字标识即为社区医院'
        ]
      };
      break;
    case 'locker':
      buildingInfo.value = {
        title: '快递柜',
        imgUrl: 'locker.png',
        location: '各楼栋单元门口、中心广场西侧',
        time: '24小时自助使用',
        phone: '400-123-4567（快递柜客服）',
        coords: locations['快递柜'],
        steps: [
          '1号楼、2号楼、5号楼单元门口均有',
          '中心广场西侧有大型快递柜群（支持顺丰、京东等）',
          '取件码可在手机短信中查看'
        ]
      };
      break;
    default:
      buildingInfo.value = {
        title: '建筑信息',
        imgUrl: '@/assets/logo.jpg',
        location: '未找到位置信息',
        time: '暂无',
        phone: '暂无',
        coords: [121.6180, 38.9145], // 默认位置
        steps: ['请返回汇总页重新选择']
      };
  }
  
  // 等待DOM挂载完成后初始化小地图
  nextTick(() => {
    setTimeout(() => {
      try {
        initMiniMap();
      } catch (error) {
        console.error('地图初始化过程中发生错误:', error);
        // 显示错误信息
        if (miniMapDiv.value) {
          miniMapDiv.value.innerHTML = '<div style="display: flex; align-items: center; justify-content: center; height: 100%; color: #666; font-size: 14px;">地图初始化失败</div>';
        }
      }
    }, 500);
  });
  
  // 处理从外部窗口返回时的状态恢复
  window.visibilityChangeHandler = () => {
    if (!document.hidden) {
      // 页面重新可见时，确保路由状态正确
      const currentPath = router.currentRoute.value.fullPath;
      if (currentPath && !currentPath.includes('building-detail')) {
        // 如果路由状态异常，重新导航到正确的页面
        const type = route.params.id;
        if (type) {
          router.replace(`/building-detail/${type}`);
        }
      }
    }
  };
  
  document.addEventListener('visibilitychange', window.visibilityChangeHandler);
});

// 页面销毁时清理地图资源
import { onBeforeUnmount } from 'vue';
onBeforeUnmount(() => {
  if (miniMap) {
    miniMap.destroy();
    miniMap = null;
  }
  
  // 清理页面可见性监听器
  if (window.visibilityChangeHandler) {
    document.removeEventListener('visibilitychange', window.visibilityChangeHandler);
    delete window.visibilityChangeHandler;
  }
});

// 返回上一页（汇总页面）
const goBack = () => {
  try {
    // 尝试使用浏览器历史记录返回
    if (window.history.length > 1) {
      window.history.back();
    } else {
      // 如果没有历史记录，直接跳转到汇总页面
      router.push('/map-summary');
    }
  } catch (error) {
    console.error('返回操作失败:', error);
    // 确保能返回到汇总页面
    router.push('/map-summary');
  }
};

// 跳转到路线查询页（携带起点和终点参数）
const goToRouteSearch = () => {
  router.push({
    path: '/route-search',
    query: {
      start: '大连',
      end: buildingInfo.value.title
    }
  });
};



// 获取当前窗口尺寸的通用函数
function getWindowSize() {
  // 获取当前窗口尺寸，但设置最小和最大限制
  let width = window.innerWidth || 393;
  let height = window.innerHeight || 852;
  
  // 设置合理的尺寸范围
  width = Math.max(320, Math.min(width, 1200)); // 最小320px，最大1200px
  height = Math.max(480, Math.min(height, 800)); // 最小480px，最大800px
  
  // 如果是移动设备，使用固定尺寸
  if (window.innerWidth <= 768) {
    width = 393;
    height = 852;
  }
  
  return { width, height };
}

// 打开新窗口的通用函数
function openWindowWithSize(url, title = '导航') {
  const { width, height } = getWindowSize();
  const windowFeatures = `width=${width},height=${height},scrollbars=yes,resizable=yes,status=yes,location=yes,menubar=yes,toolbar=yes,left=0,top=0`;
  
  const navWindow = window.open(url, '_blank', windowFeatures);
  
  if (!navWindow || navWindow.closed || typeof navWindow.closed === 'undefined') {
    console.log('新窗口打开失败，尝试在当前窗口打开');
    window.location.href = url;
  } else {
    try {
      navWindow.resizeTo(width, height);
      navWindow.moveTo(0, 0);
      navWindow.focus();
    } catch (e) {
      console.log('无法调整窗口尺寸:', e);
    }
  }
  
  return navWindow;
}

function openAmapRoute() {
  // 使用高德地图网页版导航，避免URI scheme问题
  const fromLoc = '121.614682,38.914003'; // 默认起点（大连）
  const fromName = encodeURIComponent('大连');
  const toLoc = buildingInfo.value.coords.join(',');
  const toName = encodeURIComponent(buildingInfo.value.title);
  
  // 使用高德地图网页版
  const webUrl = `https://uri.amap.com/navigation?from=${fromLoc},${fromName}&to=${toLoc},${toName}&mode=car&policy=1&src=myapp&callnative=1`;
  
  // 在打开新窗口前，确保当前页面状态正确
  const currentPath = router.currentRoute.value.fullPath;
  
  // 直接打开网页版，设置合适的尺寸
  const navWindow = openWindowWithSize(webUrl, '高德地图导航');
  
  // 监听新窗口关闭事件，确保返回时页面状态正确
  if (navWindow) {
    const checkClosed = setInterval(() => {
      if (navWindow.closed) {
        clearInterval(checkClosed);
        // 确保当前页面路由状态正确
        if (router.currentRoute.value.path !== currentPath) {
          router.replace(currentPath);
        }
      }
    }, 1000);
  }
}


</script>

<style scoped>
/* 基础容器样式 */
.activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow:
    0 12px 32px rgba(255, 167, 38, 0.15),
    0 4px 16px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
}



/* 内容区域样式 */
.activity-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 0 20px 0;
  /* 确保内容可以正常滚动 */
  min-height: 0;
}



/* 顶部栏样式 */
.activity-top-bg {
  background: linear-gradient(135deg, #FFF3E0 0%, #FFECB3 70%, #FFE082 100%);
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow:
    0 4px 20px rgba(255, 167, 38, 0.2),
    0 2px 8px rgba(255, 193, 7, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  padding-bottom: 8px;
  position: relative;
  z-index: 2;
  animation: headerGlow 2s ease-in-out infinite alternate;
}

/* 小地图容器样式 */
.preview-map-container {
  margin: 16px 20px 0;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  position: relative;
}

.preview-map {
  width: 100%;
  height: 200px;
  background: #f3f3f3;
  /* 性能优化 */
  will-change: transform;
  transform: translateZ(0);
  backface-visibility: hidden;
  perspective: 1000px;
}

.map-label {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(255, 255, 255, 0.8);
  color: var(--primary);
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 标题和logo样式 */
.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 18px 0;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', cursive, sans-serif;
  font-size: 30px;
  font-weight: bold;
  color: var(--primary);
  text-shadow: 0 2px 8px var(--primary)33;
  letter-spacing: 3px;
}

.activity-logo-title {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 8px var(--primary)22;
  margin-left: 10px;
}

/* 退出按钮 */
.exit-btn {
  position: absolute;
  top: 8px;
  left: 18px;
  z-index: 100;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 16px;
  width: 60px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  box-shadow: 0 2px 8px var(--primary)22;
  cursor: pointer;
  transition: all 0.2s;
}

.exit-btn:hover {
  background: var(--primary-light);
  transform: scale(1.08);
}

/* 建筑图片 */
.building-img-container {
  padding: 0 20px;
  margin-top: 10px;
}

.building-img {
  width: 100%;
  height: 180px;
  object-fit: cover;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

/* 建筑信息卡片 */
.building-info-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
  padding: 16px;
  margin: 16px 20px 0;
}

.info-item {
  display: flex;
  margin-bottom: 12px;
  line-height: 1.5;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-label {
  font-weight: bold;
  color: #333;
  min-width: 80px;
}

.info-value {
  color: #666;
  font-size: 14px;
}

/* 路线指引 */
.route-guide {
  margin: 20px 20px 0;
}

.guide-title {
  font-size: 16px;
  color: var(--primary);
  font-weight: bold;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.guide-title::before {
  content: "📍";
  margin-right: 8px;
}

.guide-steps {
  background: #fff8e1;
  border-radius: 16px;
  padding: 16px;
}

.step-item {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-start;
}

.step-item:last-child {
  margin-bottom: 0;
}

.step-number {
  background: var(--primary);
  color: white;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  margin-right: 12px;
  flex-shrink: 0;
}

.step-content {
  color: #333;
  font-size: 14px;
  line-height: 1.5;
}

/* 导航选项样式 */
.navigation-options {
  margin: 20px 20px 0;
  padding-bottom: 20px;
  /* 确保导航选项在滚动时也能正常显示 */
  position: relative;
  z-index: 5;
  /* 居中对齐 */
  display: flex;
  justify-content: center;
  align-items: center;
}

.nav-title {
  font-size: 16px;
  color: var(--primary);
  font-weight: bold;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.nav-title::before {
  content: "🧭";
  margin-right: 8px;
}

.nav-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.nav-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 16px 24px;
  border: none;
  border-radius: 18px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 4px 12px rgba(0,0,0,0.12);
  min-height: 52px;
}

.nav-btn.primary {
  background: var(--primary);
  color: white;
}

.nav-btn.primary:hover {
  background: var(--primary-light);
  transform: translateY(-1px);
  box-shadow: 0 5px 14px rgba(255,167,38,0.25);
}

.nav-icon {
  font-size: 20px;
}

/* 箭头图标 */
.icon-arrow::before {
  content: "←";
  font-size: 18px;
}

/* 顶部发光动画 */
@keyframes headerGlow {
  0% {
    box-shadow:
      0 4px 20px rgba(255, 167, 38, 0.2),
      0 2px 8px rgba(255, 193, 7, 0.15),
      inset 0 1px 0 rgba(255, 255, 255, 0.4);
  }
  100% {
    box-shadow:
      0 6px 24px rgba(255, 167, 38, 0.3),
      0 3px 12px rgba(255, 193, 7, 0.25),
      inset 0 1px 0 rgba(255, 255, 255, 0.6);
  }
}

</style>


