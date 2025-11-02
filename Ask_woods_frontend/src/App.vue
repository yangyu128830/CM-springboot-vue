<script setup>
import { RouterView } from 'vue-router'
</script>

<template>
  <div class="global-bg">
    <!-- <div class="breath-border"></div> -->
    <RouterView />
  </div>
</template>

<style scoped>
.global-bg {
  min-height: 100vh;
  width: 100%;
  background: #fff;
}

.breath-border {
  display: none;
}
</style>
