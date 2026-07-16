<template>
  <div>
    <div class="page-header">
      <h3>品牌管理</h3>
      <el-button type="primary" @click="dialogVisible = true"><el-icon><Plus /></el-icon> 添加品牌</el-button>
    </div>
    <el-table :data="brands" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="品牌名称" />
      <el-table-column prop="logo" label="Logo" width="100">
        <template #default="{ row }"><el-avatar :size="32" :src="row.logo" icon="Picture" /></template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="showStatus" label="状态" width="80">
        <template #default="{ row }"><el-tag :type="row.showStatus === 1 ? 'success' : 'info'" size="small">{{ row.showStatus === 1 ? '显示' : '隐藏' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="dialogVisible = true">编辑</el-button>
          <el-button size="small" type="danger">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="total, prev, pager, next" :total="50" style="margin-top:16px;justify-content:center" />

    <el-dialog v-model="dialogVisible" title="添加品牌" width="500">
      <el-form label-width="80px">
        <el-form-item label="品牌名称"><el-input placeholder="请输入品牌名称" /></el-form-item>
        <el-form-item label="Logo"><el-input placeholder="Logo URL" /></el-form-item>
        <el-form-item label="排序"><el-input-number :min="0" /></el-form-item>
        <el-form-item label="状态"><el-switch /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
const dialogVisible = ref(false)
const brands = ref([
  { id: 1, name: 'Apple', logo: '', sort: 0, showStatus: 1 },
  { id: 2, name: 'Huawei', logo: '', sort: 0, showStatus: 1 },
  { id: 3, name: 'Xiaomi', logo: '', sort: 0, showStatus: 1 },
])
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; }
</style>
