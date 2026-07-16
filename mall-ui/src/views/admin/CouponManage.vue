<template>
  <div>
    <div class="page-header">
      <h3>优惠券管理</h3>
      <el-button type="primary"><el-icon><Plus /></el-icon> 添加优惠券</el-button>
    </div>
    <el-table :data="coupons" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="type" label="类型" width="100">
        <template #default="{ row }">{{ row.type === 0 ? '满减券' : '折扣券' }}</template>
      </el-table-column>
      <el-table-column label="面额/折扣" width="100">
        <template #default="{ row }">{{ row.type === 0 ? '¥' + row.amount : row.amount * 10 + '折' }}</template>
      </el-table-column>
      <el-table-column prop="minAmount" label="使用门槛" width="100">
        <template #default="{ row }">满¥{{ row.minAmount }}</template>
      </el-table-column>
      <el-table-column prop="publishCount" label="发行量" width="80" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button size="small">编辑</el-button>
          <el-button size="small" type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
const coupons = ref([
  { id: 1, name: '新人满减券', type: 0, amount: 50, minAmount: 200, publishCount: 100, status: 1 },
  { id: 2, name: '全品类折扣券', type: 1, amount: 0.9, minAmount: 0, publishCount: 200, status: 1 },
  { id: 3, name: '限时优惠券', type: 0, amount: 100, minAmount: 500, publishCount: 50, status: 0 },
])
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; }
</style>
