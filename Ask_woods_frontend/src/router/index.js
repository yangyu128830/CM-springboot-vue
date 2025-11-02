import { createRouter, createWebHistory } from 'vue-router'
// import HomeView from '../views/HomeView.vue'
// import ProfileView from '../views/ProfileView.vue'
import MapView from '../views/MapView.vue'
// import MessageListView from '../views/MessageListView.vue'
// import ContactsView from '../views/ContactsView.vue'
import CollectionView from '../views/CollectionView.vue'
// import FeedView from '../views/FeedView.vue'
// import FriendCircleView from '../views/FriendCircleView.vue'
import CommunityActivity from '../views/CommunityActivity.vue'
import authManager from '../utils/auth.js'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // {
    //   path: '/',
    //   name: 'home',
    //   component: HomeView,
    // },
    // {
    //   path: '/profile',
    //   name: 'profile',
    //   component: ProfileView,
    // },
    {
      path: '/',
      redirect: '/login1',
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
    },
    {
      path: '/map',
      name: 'map',
      component: MapView
    },
    {
      path: '/menu',
      name: 'menu',
      component: () => import('../views/MenuView.vue'),
    },
    {
      path: '/collection',
      name: 'collection',
      component: () => import('../views/CollectionView.vue'),
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView1.vue'),
    },
    {
      path: '/login1',
      name: 'login1',
      component: () => import('../views/LoginView1.vue'),
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterPage.vue'),
    },
    {
      path: '/community-activity',
      name: 'community-activity',
      component: CommunityActivity,
    },
    {
      path: '/chatbox',
      name: 'chatbox',
      component: () => import('../views/ChatBox.vue'),
    },
    {
      path: '/mycommunity',
      name: 'mycommunity',
      component: () => import('../views/MyCommunity.vue'),
    },
    {
      path: '/servicerequest',
      name: 'servicerequest',
      component: () => import('../views/ServiceRequest.vue'),
    },
    {
      path: '/repair',
      name: 'repair',
      component: () => import('../views/Repair.vue'),
    },
    {
      path: '/activity-detail/:id',
      name: 'activity-detail',
      component: () => import('../views/ActivityDetail.vue'),
    },
    {
      path: '/edit-activity/:id',
      name: 'edit-activity',
      component: () => import('../views/EditActivity.vue'),
    },
    {
      path: '/feedback-success',
      name: 'feedback-success',
      component: () => import('../views/FeedbackSuccess.vue'),
    },
    {
      path: '/guide',
      name: 'guide',
      component: () => import('../views/Guide.vue'),
    },
    {
      path: '/problem',
      name: 'problem',
      component: () => import('../views/problem.vue'),
    },
    {
      path: '/payment',
      name: 'payment',
      component: () => import('../views/Payment.vue'),
    },
    {
      path: '/myservice',
      name: 'myservice',
      component: () => import('../views/MyService.vue'),
    },
    {
      path: '/route-search',
      name: 'route-search',
      component: () => import('../views/RouteSearch.vue'),
    },
    {
      path: '/building-detail/:id',
      name: 'building-detail',
      component: () => import('../views/BuildingDetail.vue'),
    },
    {
      path: '/map-summary',
      name: 'map-summary',
      component: () => import('../views/MapSummary.vue'),
    },
    {
      path: '/utils',
      name: 'utils',
      component: () => import('../views/Utils.vue'),
    },
    {
      path: '/changePassword',
      name: 'changePassword',
      component: () => import('../views/changePassword.vue'),
    },
    {
      path: '/editUserInfo',
      name: 'editUserInfo',
      component: () => import('../views/editUserInfo.vue'),
    },
    {
      path: '/chat-history',
      name: 'chat-history',
      component: () => import('../views/ChatHistory.vue'),
    },
    {
      path: '/route-debug',
      name: 'route-debug',
      component: () => import('../views/RouteDebug.vue'),
    },
    // {
    //   path: '/friendcircle',
    //   name: 'friendcircle',
    //   component: FriendCircleView
    // },
  ],
})

// 添加全局路由错误处理
router.onError((error) => {
  console.error('路由错误:', error);
  // 如果是404错误，重定向到首页
  if (error.name === 'NavigationFailure' || error.message.includes('404')) {
    router.replace('/map-summary');
  }
});

// Define protected routes that require authentication
const protectedRoutes = [
  'chatbox', 'mycommunity', 'servicerequest', 'repair', 'activity-detail',
  'edit-activity', 'problem', 'myservice', 'payment', 'utils', 'changePassword',
  'editUserInfo', 'chat-history'
];

// 添加全局前置守卫
router.beforeEach((to, from, next) => {
  // 确保路由参数正确
  if (to.name === 'building-detail' && !to.params.id) {
    next('/map-summary');
    return;
  }

  // Check if route requires authentication
  if (protectedRoutes.includes(to.name)) {
    if (!authManager.isAuthenticated()) {
      // Token is expired or missing, redirect to login
      console.log('Authentication required for route:', to.name);
      authManager.redirectToLogin('请先登录后访问此页面');
      return;
    }
  }

  // Allow public routes and authenticated users
  next();
});

export default router
