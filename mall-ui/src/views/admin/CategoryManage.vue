<template>
  <div>
    <div class="page-header">
      <h3>分类管理</h3>
      <el-button type="primary"><el-icon><Plus /></el-icon> 添加分类</el-button>
    </div>
    <el-table :data="categories" row-key="id" :tree-props="{ children: 'children' }" stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="level" label="层级" width="80" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column prop="showStatus" label="状态" width="80">
        <template #default="{ row }"><el-tag :type="row.showStatus === 1 ? 'success' : 'info'" size="small">{{ row.showStatus === 1 ? '显示' : '隐藏' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="160">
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
const categories = ref([
  { id: 1, name: '手机数码', level: 0, sort: 0, showStatus: 1, children: [
    { id: 11, name: '手机', level: 1, sort: 0, showStatus: 1 },
    { id: 12, name: '平板', level: 1, sort: 0, showStatus: 1 },
  ]},
  { id: 2, name: '电脑办公', level: 0, sort: 0, showStatus: 1, children: [
    { id: 21, name: '笔记本', level: 1, sort: 0, showStatus: 1 },
  ]},
])
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.page-header h3 { margin: 0; }
</style>
