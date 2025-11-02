<template>
  <div class="activity-page activity-mobile-container">
    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="$router.push('/ServiceRequest')" title="退出">退出</button>
      
      <!-- 顶部标题 -->
      <header class="activity-header">
        <button class="back-btn" @click="goBack" title="返回"><i class="icon-arrow"></i></button>
        <span class="header-title">小飞社区导航</span>
        <!-- "我的服务"按钮 -->
        <button class="my-join-btn" @click="goToMyServices" title="我的服务">我的服务</button>
      </header>
  
    </div>
    <!-- 办事类型查询区域 -->
    <section class="activity-list">
      <div class="guide-container">
        <!-- 搜索框 -->
        <div class="search-box">
          <input 
            type="text" 
            placeholder="搜索办事项目..." 
            class="search-input"
            v-model="searchKeyword"
            @input="filterGuides"
          >
        </div>

        <!-- 办事分类标签 -->
        <div class="guide-tabs">
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'all' }"
            @click="activeTab = 'all'"
          >
            全部
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'household' }"
            @click="activeTab = 'household'"
          >
            户籍相关
          </button>
          <button 
            class="tab-btn" 
            :class="{ active: activeTab === 'property' }"
            @click="activeTab = 'property'"
          >
            福利服务
          </button>
        </div>

        <!-- 办事指南列表 -->
        <div class="guides-list">
          <div 
            class="guide-item" 
            v-for="guide in filteredGuides" 
            :key="guide.id"
            @click="showGuideDetail(guide)"
          >
            <div class="guide-icon">
              <i class="icon-file"></i>
            </div>
            <div class="guide-info">
              <h3 class="guide-title">{{ guide.title }}</h3>
              <p class="guide-brief">{{ guide.brief }}</p>
              <div class="guide-meta">
                <span class="guide-category">{{ guide.categoryText }}</span>
                <span class="guide-view">查看详情 →</span>
              </div>
            </div>
          </div>

          <!-- 空状态提示 -->
          <div class="empty-state" v-if="filteredGuides.length === 0">
            <div class="empty-icon">🔍</div>
            <p class="empty-text">未找到相关办事指南</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 自定义弹窗 -->
    <div class="modal-overlay" v-if="showModal" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">{{ selectedGuide?.title }}</h3>
          <button class="modal-close" @click="closeModal">×</button>
        </div>
        <div class="modal-body">
          <div class="guide-detail-content">
            {{ selectedGuide?.detail }}
          </div>
        </div>
        <div class="modal-footer">
          <button class="modal-btn" @click="closeModal">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { ref, computed } from 'vue';

const router = useRouter();

// 搜索关键词
const searchKeyword = ref('');
// 当前激活的标签
const activeTab = ref('all');
// 弹窗状态
const showModal = ref(false);
const selectedGuide = ref(null);

// 办事指南数据
const guidesData = ref([
  {
    id: 1,
    title: '居住证办理',
    brief: '外来人口居住登记及证件办理流程',
    category: 'household',
    categoryText: '户籍相关',
    detail: '1. 准备材料：身份证原件及复印件、租房合同或房产证明；2. 前往社区服务中心填写申请表；3. 提交材料并录入信息；4. 7个工作日后领取证件'
  },
  {
    id: 3,
    title: '老年卡申请',
    brief: '60岁以上老人优待卡办理指南',
    category: 'welfare',
    categoryText: '福利服务',
    detail: '1. 准备材料：身份证原件及复印件、1寸免冠照片2张；2. 社区服务中心填写申请表；3. 审核通过后15个工作日领取'
  },
  {
    id: 4,
    title: '停车位申请',
    brief: '小区固定停车位申请流程',
    category: 'property',
    categoryText: '物业相关',
    detail: '1. 业主携带房产证及身份证前往物业处；2. 填写停车位申请表；3. 抽签或排队分配；4. 签订协议并缴纳费用'
  },
  {
    id: 5,
    title: '户口迁入',
    brief: '购房后户口迁入社区流程',
    category: 'household',
    categoryText: '户籍相关',
    detail: '1. 准备房产证、原户口本、身份证；2. 前往辖区派出所开具准迁证；3. 回原户籍地办理迁出；4. 社区警务室办理迁入'
  },
  {
    id: 6,
    title: '低保申请',
    brief: '最低生活保障申请条件及流程',
    category: 'welfare',
    categoryText: '福利服务',
    detail: '1. 携带家庭收入证明、身份证、户口本；2. 社区填写申请表；3. 社区调查核实；4. 公示后上报街道审批'
  }
]);

// 筛选办事指南
const filteredGuides = computed(() => {
  return guidesData.value.filter(guide => {
    // 标签筛选
    const tabMatch = activeTab.value === 'all' || guide.category === activeTab.value;
    // 关键词筛选
    const keywordMatch = guide.title.includes(searchKeyword.value) || 
                        guide.brief.includes(searchKeyword.value);
    return tabMatch && keywordMatch;
  });
});

// 返回上一页
const goBack = () => {
  router.push('/ServiceRequest');
};

// 跳转到服务中心
const goToMyServices  = () => {
  router.push('/myservice');
};

// 查看办事详情
const showGuideDetail = (guide) => {
  selectedGuide.value = guide;
  showModal.value = true;
};

// 关闭弹窗
const closeModal = () => {
  showModal.value = false;
  selectedGuide.value = null;
};
</script>

<style scoped>
/* 基础页面 */
.activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(15px);
}

.activity-top-bg {
  background: #FFF8E1;
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow: 0 2px 12px var(--primary)11;
  padding-bottom: 16px;
  position: relative;
}

/* 顶部栏样式 */
.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  background: #fff;
  border-bottom: 1.5px solid #FFE0A3;
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 0 12px;
  position: relative;
}

.header-title {
  font-size: 15px;
  font-weight: bold;
  color: var(--primary);
  letter-spacing: 1px;
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}

.back-btn, .my-join-btn {
  background: none;
  border: none;
  color: var(--primary);
  font-size: 16px;
  cursor: pointer;
  padding: 4px 6px;
  border-radius: 8px;
  transition: background 0.2s;
  z-index: 10;
  white-space: nowrap;
  width: auto;
  min-width: 60px;
}

.back-btn {
  text-align: left;
  padding-right: 10px;
}

.my-join-btn {
  text-align: right;
  padding-left: 10px;
}

.back-btn:hover, .my-join-btn:hover {
  background: #fff3e0;
}

/* 艺术字标题 */
.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 18px 0;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', cursive;
  font-size: 28px;
  font-weight: bold;
  color: var(--primary);
  text-shadow: 0 2px 8px rgba(255, 167, 38, 0.3);
  letter-spacing: 2px;
  margin-right: 10px;
  line-height: 1.2;
}

.activity-logo-title {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.2);
  margin-left: 2px;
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
  transition: background 0.2s, transform 0.2s;
  padding: 0;
  letter-spacing: 2px;
}

.exit-btn:hover {
  background: var(--primary-light);
  transform: scale(1.08);
}

/* 办事指南容器 */
.guide-container {
  padding: 0 20px;
  margin-top: 10px;
}

/* 搜索框 */
.search-box {
  margin-bottom: 20px;
}

.search-input {
  width: 100%;
  padding: 12px 16px;
  border: 1.5px solid #FFE0A3;
  border-radius: 12px;
  font-size: 15px;
  font-family: inherit;
  background: #fff;
}

.search-input::placeholder {
  color: #ccc;
}

/* 标签 */
.guide-tabs {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 10px;
  margin-bottom: 20px;
  scrollbar-width: none; /* 隐藏滚动条 */
}

.guide-tabs::-webkit-scrollbar {
  display: none;
}

.tab-btn {
  padding: 8px 16px;
  background: #fff;
  border: 1.5px solid #FFE0A3;
  border-radius: 20px;
  color: #666;
  font-size: 14px;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn.active {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}

/* 办事指南列表 */
.guides-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.guide-item {
  display: flex;
  gap: 12px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: transform 0.2s;
}

.guide-item:hover {
  transform: translateY(-2px);
}

.guide-icon {
  width: 40px;
  height: 40px;
  background: #FFF8E1;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary);
  font-size: 20px;
  flex-shrink: 0;
}

.guide-info {
  flex: 1;
}

.guide-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.guide-brief {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.guide-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.guide-category {
  font-size: 12px;
  color: var(--primary);
  background: #FFF8E1;
  padding: 2px 8px;
  border-radius: 4px;
}

.guide-view {
  font-size: 13px;
  color: var(--primary);
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: #ccc;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 15px;
}

/* 自定义弹窗样式 */
.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
  border-radius: 32px;
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  box-sizing: border-box;
  overflow: hidden;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  width: 85%;
  max-width: 340px;
  max-height: 400px;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  animation: modalSlideIn 0.3s ease-out;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: scale(0.8) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #FFF8E1;
}

.modal-title {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary);
  margin: 0;
  flex: 1;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background 0.2s;
}

.modal-close:hover {
  background: #f0f0f0;
}

.modal-body {
  padding: 20px;
  max-height: 300px;
  overflow-y: auto;
}

.guide-detail-content {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  white-space: pre-line;
}

.modal-footer {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
}

.modal-btn {
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 8px 20px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.modal-btn:hover {
  background: var(--primary-light);
}

/* 箭头图标 */
.icon-arrow::before {
  content: "←";
  font-size: 18px;
}

.icon-file::before {
  content: "📄";
}
</style>


