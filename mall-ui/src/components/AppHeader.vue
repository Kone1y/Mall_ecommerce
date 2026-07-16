<template>
  <div class="app-header">
    <div class="header-inner">
      <div class="logo" @click="$router.push('/')">
        <el-icon size="24" color="#409EFF"><Shop /></el-icon>
        <span>Mall商城</span>
      </div>
      <div class="search-bar">
        <el-input
          v-model="keyword"
          placeholder="搜索商品..."
          size="large"
          @keyup.enter="$router.push('/product?keyword=' + keyword)"
        >
          <template #append>
            <el-button @click="$router.push('/product?keyword=' + keyword)">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
      <div class="nav-links">
        <router-link to="/"><el-icon><HomeFilled /></el-icon> 首页</router-link>
        <router-link to="/cart">
          <el-badge :value="cartCount" :hidden="cartCount === 0" type="danger">
            <el-icon><ShoppingCart /></el-icon>
          </el-badge>
          购物车
        </router-link>
        <router-link to="/order"><el-icon><List /></el-icon> 我的订单</router-link>
        <template v-if="userStore.token">
          <router-link to="/center"><el-icon><User /></el-icon> {{ userStore.username || '用户' }}</router-link>
          <a href="#" @click.prevent="userStore.logout(); $router.push('/')">退出</a>
        </template>
        <template v-else>
          <router-link to="/login"><el-icon><User /></el-icon> 登录</router-link>
        </template>
        <router-link to="/admin" class="admin-link">后台管理</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { Shop, Search, HomeFilled, ShoppingCart, List, User } from '@element-plus/icons-vue'

const userStore = useUserStore()
const keyword = ref('')
const cartCount = ref(3)
</script>

<style scoped>
.app-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}
.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 60px;
  display: flex;
  align-items: center;
  gap: 30px;
}
.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: 700;
  color: #409EFF;
  cursor: pointer;
  white-space: nowrap;
}
.search-bar {
  flex: 1;
  max-width: 500px;
}
.nav-links {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: 14px;
}
.nav-links a {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #606266;
  text-decoration: none;
  transition: color 0.2s;
}
.nav-links a:hover, .nav-links a.router-link-active {
  color: #409EFF;
}
.admin-link {
  margin-left: 8px;
  padding: 4px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 12px !important;
}
</style>
