<template>
  <div class="order-page">
    <AppHeader />
    <div class="content">
      <h2 class="page-title">我的订单</h2>

      <el-tabs v-model="activeStatus">
        <el-tab-pane label="全部" name="" />
        <el-tab-pane label="待支付" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="已发货" name="2" />
        <el-tab-pane label="已完成" name="3" />
        <el-tab-pane label="已关闭" name="4" />
      </el-tabs>

      <div v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span>订单号: {{ order.orderSn }}</span>
          <span>{{ order.createTime }}</span>
          <el-tag :type="statusMap[order.status]?.type" size="small">{{ statusMap[order.status]?.label }}</el-tag>
        </div>
        <div class="order-items">
          <div class="order-item" v-for="item in order.items" :key="item.id">
            <img :src="item.productPic || placeholder" />
            <div class="item-info">
              <p>{{ item.productName }}</p>
              <p>x{{ item.productQuantity }}</p>
            </div>
            <p class="item-price">&yen;{{ item.totalPrice }}</p>
          </div>
        </div>
        <div class="order-footer">
          <span>共 {{ order.items.length }} 件商品</span>
          <span>实付: <b>&yen;{{ order.payAmount }}</b></span>
          <el-button v-if="order.status === 0" type="primary" size="small" @click="pay(order)">去支付</el-button>
          <el-button v-if="order.status === 0" type="danger" size="small" @click="cancel(order)">取消订单</el-button>
          <el-button v-if="order.status === 3" type="success" size="small">评价</el-button>
        </div>
      </div>

      <el-empty v-if="orders.length === 0" description="暂无订单" />
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const placeholder = 'https://via.placeholder.com/80x80?text=Item'
const activeStatus = ref('')

const statusMap = {
  0: { label: '待支付', type: 'warning' },
  1: { label: '待发货', type: '' },
  2: { label: '已发货', type: 'success' },
  3: { label: '已完成', type: 'info' },
  4: { label: '已关闭', type: 'danger' },
}

const orders = ref([
  {
    id: 1, orderSn: '20260716000001', status: 0, payAmount: 9999, createTime: '2026-07-16 12:00:00',
    items: [
      { id: 1, productName: 'iPhone 15 Pro Max', productPic: '', productQuantity: 1, totalPrice: 9999 },
    ]
  },
  {
    id: 2, orderSn: '20260716000002', status: 2, payAmount: 1799, createTime: '2026-07-15 09:30:00',
    items: [
      { id: 2, productName: 'AirPods Pro 2', productPic: '', productQuantity: 1, totalPrice: 1799 },
    ]
  }
])

const pay = (order) => { /* 跳转支付 */ }
const cancel = (order) => { /* 取消订单 */ }
</script>

<style scoped>
.content { max-width: 1000px; margin: 0 auto; padding: 20px; }
.page-title { margin-bottom: 20px; }
.order-card { background: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 16px; overflow: hidden; }
.order-header { display: flex; align-items: center; gap: 20px; padding: 12px 20px; background: #fafafa; font-size: 13px; color: #909399; }
.order-items { padding: 16px 20px; }
.order-item { display: flex; align-items: center; gap: 12px; padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
.order-item img { width: 60px; height: 60px; border-radius: 4px; background: #f5f7fa; object-fit: contain; }
.item-info { flex: 1; }
.item-info p { margin: 0; font-size: 14px; }
.item-info p:last-child { color: #909399; font-size: 12px; }
.item-price { color: #f56c6c; font-weight: 600; min-width: 80px; text-align: right; }
.order-footer { display: flex; align-items: center; gap: 20px; padding: 12px 20px; border-top: 1px solid #f0f0f0; justify-content: flex-end; font-size: 14px; }
.order-footer b { color: #f56c6c; font-size: 16px; }
</style>
