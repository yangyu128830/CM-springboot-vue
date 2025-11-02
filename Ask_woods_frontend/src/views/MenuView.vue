<template>
  <v-app style="background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);">
    <v-app-bar flat color="#fff" style="box-shadow:none;">
      <v-btn icon @click="showDrawer = true">
        <v-icon color="orange">mdi-menu</v-icon>
      </v-btn>
      <v-toolbar-title style="font-weight:bold; color:#222; text-align:center;">
        所有功能
      </v-toolbar-title>
      <v-spacer></v-spacer>
    </v-app-bar>
    <v-main>
      <v-list lines="one" density="comfortable">
        <v-list-item v-for="item in menuItems" :key="item.title" @click="$router.push(item.path)" :prepend-icon="item.icon" :title="item.title" style="color:#222;" />
      </v-list>
    </v-main>
    <SideDrawer :show="showDrawer" @close="showDrawer = false" />
  </v-app>
</template>

<script setup>
import { ref } from 'vue';
import SideDrawer from '../components/SideDrawer.vue';

const showDrawer = ref(false);

const menuItems = ref([
  { title: '信息', path: '/feed', icon: 'mdi-message-text-outline' },
  { title: '个人中心', path: '/profile', icon: 'mdi-account-circle-outline' },
  { title: '收藏', path: '/collection', icon: 'mdi-star-outline' },
  { title: '通讯录', path: '/contacts', icon: 'mdi-card-account-phone-outline' },
  { title: '关于', path: '/about', icon: 'mdi-information-outline' },
]);
</script>

<style scoped>
.v-list-item--prepend .v-list-item__prepend .v-icon {
  color: var(--primary) !important;
}
</style> 


