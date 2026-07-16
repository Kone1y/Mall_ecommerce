<template>
  <div>
    <div class="page-header">
      <h3>SPU 商品管理</h3>
      <el-button type="primary"><el-icon><Plus /></el-icon> 添加商品</el-button>
    </div>
    <el-table :data="spus" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="商品名称" min-width="200" />
      <el-table-column prop="brandName" label="品牌" width="100" />
      <el-table-column label="价格" width="100">
        <template #default="{ row }">&yen;{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="publishStatus" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.publishStatus === 1 ? 'success' : 'warning'" size="small">{{ row.publishStatus === 1 ? '已上架' : '未上架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button size="small">编辑</el-button>
          <el-button v-if="row.publishStatus === 0" size="small" type="success">上架</el-button>
          <el-button v-else size="small" type="warning">下架</el-button>
          <el-button size="small" type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="total, prev, pager, next" :total="20" style="margin-top:16px;justify-content:center" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
const spus = ref([
  { id: 1, name: 'iPhone 15 Pro Max 256GB', brandName: 'Apple', price: 9999, publishStatus: 1 },
  { id: 2, name: 'MacBook Air M3', brandName: 'Apple', price: 8999, publishStatus: 1 },
  { id: 3, name: 'Mate 60 Pro', brandName: 'Huawei', price: 6999, publishStatus: 0 },
])
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; }
</style>
