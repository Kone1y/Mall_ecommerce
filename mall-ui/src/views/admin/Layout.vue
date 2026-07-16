<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="admin-aside">
      <div class="admin-logo">
        <el-icon size="20" color="#409EFF"><Shop /></el-icon>
        <span>Mall 后台管理</span>
      </div>
      <el-menu :default-active="route.path" router background-color="#304156" text-color="#bfcbd9" active-text-color="#409EFF">
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataAnalysis /></el-icon><span>数据看板</span>
        </el-menu-item>
        <el-sub-menu index="product">
          <template #title><el-icon><Goods /></el-icon><span>商品管理</span></template>
          <el-menu-item index="/admin/brand">品牌管理</el-menu-item>
          <el-menu-item index="/admin/category">分类管理</el-menu-item>
          <el-menu-item index="/admin/spu">SPU管理</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/admin/coupon">
          <el-icon><Ticket /></el-icon><span>优惠券管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/order">
          <el-icon><List /></el-icon><span>订单管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header">
        <span>欢迎，管理员</span>
        <router-link to="/"><el-button size="small">回到前台</el-button></router-link>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { Shop, DataAnalysis, Goods, Ticket, List } from '@element-plus/icons-vue'
const route = useRoute()
</script>

<style scoped>
.admin-layout { height: 100vh; }
.admin-aside { background: #304156; overflow-y: auto; }
.admin-logo { display: flex; align-items: center; gap: 8px; padding: 20px; color: #fff; font-size: 16px; font-weight: 600; }
.admin-header { display: flex; align-items: center; justify-content: space-between; background: #fff; box-shadow: 0 1px 4px rgba(0,0,0,0.08); font-size: 14px; color: #606266; }
.admin-main { background: #f5f7fa; padding: 20px; overflow-y: auto; }
</style>
