<template>
  <div class="mobile-frame">
    <!-- 顶部栏 -->
    <div class="custom-header">
      <button class="back-btn" @click="$router.back()" title="返回">
        <v-icon color="orange">mdi-arrow-left</v-icon>
      </button>
      <div class="logo-title-wrap">
        <v-avatar size="32" class="logo-avatar">
          <img src="@/assets/logo.jpg" alt="logo" />
        </v-avatar>
        <span class="header-title">路线详情</span>
      </div>
      <button class="more-btn" title="更多">
        <v-icon color="orange">mdi-dots-horizontal</v-icon>
      </button>
    </div>
    <v-app style="background:transparent; min-width:393px; min-height:852px;">
      <v-main>
        <v-container class="main-content">
          <!-- 路线图片卡片 -->
          <div class="route-img-card">
            <v-img
              src="https://ts1.cn.mm.bing.net/th/id/R-C.e0dd357335c633ed17b51564c5776c53?rik=2w5s5ZpWEYNa5Q&riu=http%3a%2f%2fwww.08lr.cn%2fuploads%2fallimg%2f210519%2f1-210519104F9414.jpg&ehk=t5j4o%2bHj5N4tG0W3j%2fi4hE%2f8B1p53A5LgE2j4g%2b7k8s%3d&risl=&pid=ImgRaw&r=0"
              height="180px"
              cover
              class="route-img"
            ></v-img>
            <div class="img-float-label">当前路线</div>
          </div>

          <!-- 路线信息区 -->
          <div class="info-row">
            <div class="info-card">
              <div class="info-main">18<span class="info-unit">分钟</span></div>
              <div class="info-label">预计时间</div>
            </div>
            <div class="info-card">
              <div class="info-main">5.2<span class="info-unit">公里</span></div>
              <div class="info-label">全程</div>
            </div>
            <div class="info-card">
              <div class="info-main">3<span class="info-unit">个</span></div>
              <div class="info-label">红绿灯</div>
            </div>
          </div>

          <!-- 可选：路线步骤（可后续补充）-->
          <!-- <div class="steps-list">...</div> -->
        </v-container>
      </v-main>
      <!-- 底部按钮 -->
      <div class="footer-btn-wrap">
        <v-btn block color="orange" dark rounded class="start-btn">
          开始导航
        </v-btn>
      </div>
    </v-app>
  </div>
</template>

<script setup>
</script>

<style scoped>
.mobile-frame {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: #FFF9E5;
  box-shadow: 0 0 24px 0 #e0e0e0;
  border-radius: 24px;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
}
.custom-header {
  width: 100%;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 2px solid #FFE082;
  padding: 0 12px;
  box-sizing: border-box;
  z-index: 10;
}
.back-btn, .more-btn {
  background: none;
  border: none;
  padding: 0;
  margin: 0;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.logo-title-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
}
.logo-avatar {
  background: #fff7e3;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #222;
}
.main-content {
  padding: 0 0 0 0;
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  align-items: center;
}
.route-img-card {
  width: 100%;
  max-width: 340px;
  border-radius: 18px;
  overflow: hidden;
  box-shadow: 0 4px 24px var(--primary)22;
  position: relative;
  margin: 0 auto 18px auto;
}
.route-img {
  border-radius: 18px;
}
.img-float-label {
  position: absolute;
  left: 16px;
  top: 14px;
  background: rgba(255, 167, 38, 0.85);
  color: #fff;
  font-size: 15px;
  font-weight: bold;
  border-radius: 12px;
  padding: 2px 14px;
  box-shadow: 0 2px 8px var(--primary)22;
}
.info-row {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  gap: 16px;
  width: 100%;
  max-width: 340px;
  margin: 0 auto 18px auto;
}
.info-card {
  flex: 1;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px var(--primary)11;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 0 10px 0;
}
.info-main {
  font-size: 22px;
  font-weight: bold;
  color: var(--primary);
  margin-bottom: 2px;
}
.info-unit {
  font-size: 13px;
  color: #888;
  margin-left: 2px;
}
.info-label {
  font-size: 13px;
  color: #888;
}
.footer-btn-wrap {
  width: 100%;
  max-width: 340px;
  margin: 0 auto 18px auto;
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 0 26px 24px 26px;
  background: transparent;
  z-index: 20;
}
.start-btn {
  height: 48px !important;
  font-size: 18px !important;
  font-weight: bold !important;
  border-radius: 24px !important;
  background: linear-gradient(90deg, #FFD699 0%, var(--primary) 100%) !important;
  box-shadow: 0 4px 16px var(--primary)33 !important;
  letter-spacing: 2px;
}
body, html, #app {
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%) !important;
}
</style> 


