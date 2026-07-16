<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6" v-for="card in statCards" :key="card.title">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" :style="{ background: card.color }">
            <el-icon :size="28" color="#fff"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ card.value }}</p>
            <p class="stat-label">{{ card.title }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top:20px">
      <template #header><span>快捷操作</span></template>
      <el-row :gutter="16">
        <el-col :span="4" v-for="action in quickActions" :key="action.label">
          <div class="quick-action" @click="$router.push(action.path)">
            <el-icon :size="24" :color="action.color"><component :is="action.icon" /></el-icon>
            <p>{{ action.label }}</p>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ShoppingBag, Goods, Ticket, List, Plus, Upload, Promotion, Setting } from '@element-plus/icons-vue'

const statCards = [
  { title: '商品总数', value: '128', icon: 'Goods', color: '#409EFF' },
  { title: '今日订单', value: '56', icon: 'ShoppingBag', color: '#67C23A' },
  { title: '优惠券', value: '12', icon: 'Ticket', color: '#E6A23C' },
  { title: '用户数', value: '1,024', icon: 'List', color: '#F56C6C' },
]

const quickActions = [
  { label: '添加商品', icon: 'Plus', color: '#409EFF', path: '/admin/spu' },
  { label: '上传图片', icon: 'Upload', color: '#67C23A', path: '/admin/spu' },
  { label: '发优惠券', icon: 'Promotion', color: '#E6A23C', path: '/admin/coupon' },
  { label: '系统设置', icon: 'Setting', color: '#909399', path: '/admin/dashboard' },
]
</script>

<style scoped>
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; }
.stat-value { font-size: 28px; font-weight: 700; margin: 0; }
.stat-label { color: #909399; font-size: 13px; margin: 4px 0 0; }
.quick-action { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 16px; cursor: pointer; border-radius: 8px; transition: background 0.2s; }
.quick-action:hover { background: #f5f7fa; }
.quick-action p { font-size: 13px; margin: 0; color: #606266; }
</style>
