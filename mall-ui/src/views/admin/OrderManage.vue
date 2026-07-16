<template>
  <div>
    <div class="page-header"><h3>订单管理</h3></div>
    <el-table :data="orders" stripe>
      <el-table-column prop="orderSn" label="订单号" width="180" />
      <el-table-column prop="totalAmount" label="总金额" width="100">
        <template #default="{ row }">&yen;{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付" width="100">
        <template #default="{ row }">&yen;{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }"><el-tag :type="statusMap[row.status]" size="small">{{ statusLabels[row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="payType" label="支付方式" width="100">
        <template #default="{ row }">{{ row.payType === 0 ? '未支付' : '支付宝' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="170" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" type="primary">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="total, prev, pager, next" :total="50" style="margin-top:16px;justify-content:center" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
const statusMap = { 0: 'warning', 1: '', 2: 'success', 3: 'info', 4: 'danger' }
const statusLabels = { 0: '待支付', 1: '待发货', 2: '已发货', 3: '已完成', 4: '已关闭' }
const orders = ref([
  { orderSn: '20260716000001', totalAmount: 9999, payAmount: 9899, status: 1, payType: 1, createTime: '2026-07-16 12:00' },
  { orderSn: '20260716000002', totalAmount: 1799, payAmount: 1799, status: 0, payType: 0, createTime: '2026-07-16 11:30' },
])
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; }
</style>
