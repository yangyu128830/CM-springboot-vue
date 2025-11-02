<template>
  <v-app style="background:#fff;">
    <v-app-bar flat color="#fff" style="box-shadow:none;">
      <v-btn icon @click="$router.back()">
        <v-icon color="orange">mdi-arrow-left</v-icon>
      </v-btn>
      <v-toolbar-title style="font-weight:bold; color:#222; text-align:center;">
        收藏
      </v-toolbar-title>
      <v-spacer></v-spacer>
    </v-app-bar>
    <v-main>
      <v-container class="d-flex align-center justify-center" style="height:100%;">
        <div style="color:#888; font-size:18px;">收藏功能开发中...</div>
      </v-container>
    </v-main>
  </v-app>
</template>

<script setup>
// No script needed for now
</script>

<style scoped>
/* No styles needed for now */
</style> 


