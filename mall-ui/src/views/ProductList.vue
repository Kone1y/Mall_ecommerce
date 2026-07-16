<template>
  <div class="product-list-page">
    <AppHeader />
    <div class="content">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-input v-model="filters.keyword" placeholder="搜索关键词" style="width:250px" clearable @keyup.enter="search" />
        <el-select v-model="filters.categoryId" placeholder="分类" clearable style="width:150px" @change="search">
          <el-option label="手机数码" :value="1" />
          <el-option label="电脑办公" :value="2" />
        </el-select>
        <el-select v-model="filters.brandId" placeholder="品牌" clearable style="width:150px" @change="search">
          <el-option label="Apple" :value="1" />
          <el-option label="Huawei" :value="2" />
        </el-select>
        <el-radio-group v-model="filters.sort" @change="search">
          <el-radio-button value="">综合</el-radio-button>
          <el-radio-button value="price_asc">价格 ↑</el-radio-button>
          <el-radio-button value="price_desc">价格 ↓</el-radio-button>
          <el-radio-button value="sale_desc">销量</el-radio-button>
        </el-radio-group>
        <span class="result-count">共 {{ total }} 件商品</span>
      </div>

      <!-- 商品网格 -->
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" v-for="p in products" :key="p.id">
          <div class="product-card" @click="$router.push('/product/' + p.id)">
            <div class="product-img"><img :src="p.pic || placeholder" alt="" /></div>
            <div class="product-info">
              <h3>{{ p.name }}</h3>
              <p class="category-tag">{{ p.categoryName || '默认分类' }}</p>
              <p class="price">&yen;{{ p.price }}</p>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-empty v-if="products.length === 0" description="暂无商品" />
      <el-pagination v-else background layout="prev, pager, next" :total="total" v-model:current-page="pageNum" :page-size="12" style="margin-top:20px;justify-content:center" />
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const route = useRoute()
const placeholder = 'https://via.placeholder.com/300x300?text=Product'

const products = ref([
  { id: 1, name: 'iPhone 15 Pro Max', price: '9999', categoryName: '手机数码', pic: '' },
  { id: 2, name: 'MacBook Air M3', price: '8999', categoryName: '电脑办公', pic: '' },
  { id: 3, name: 'AirPods Pro 2', price: '1799', categoryName: '手机数码', pic: '' },
  { id: 4, name: 'iPad Air', price: '4999', categoryName: '手机数码', pic: '' },
])
const total = ref(4)
const pageNum = ref(1)
const filters = reactive({ keyword: '', categoryId: null, brandId: null, sort: '' })

onMounted(() => { filters.keyword = route.query.keyword || '' })

const search = () => { pageNum.value = 1 /* TODO: 调用API */ }
</script>

<style scoped>
.content { max-width: 1200px; margin: 0 auto; padding: 20px; }
.filter-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  margin-bottom: 20px;
  flex-wrap: wrap;
}
.result-count { margin-left: auto; color: #909399; font-size: 13px; }
.product-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  margin-bottom: 20px;
}
.product-card:hover { transform: translateY(-4px); box-shadow: 0 8px 24px rgba(0,0,0,0.12); }
.product-img { height: 200px; background: #f5f7fa; display: flex; align-items: center; justify-content: center; }
.product-img img { max-height: 100%; max-width: 100%; object-fit: contain; }
.product-info { padding: 14px; }
.product-info h3 { font-size: 14px; margin: 0 0 4px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.category-tag { color: #909399; font-size: 12px; margin: 0 0 6px; }
.price { color: #f56c6c; font-size: 18px; font-weight: 700; margin: 0; }
</style>
