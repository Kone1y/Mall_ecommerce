<template>
  <div class="detail-page">
    <AppHeader />
    <div class="content">
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/product' }">商品列表</el-breadcrumb-item>
        <el-breadcrumb-item>商品详情</el-breadcrumb-item>
      </el-breadcrumb>

      <div class="detail-main">
        <!-- 左侧图片 -->
        <div class="detail-img">
          <img :src="product.pic || placeholder" alt="" />
        </div>

        <!-- 右侧信息 -->
        <div class="detail-info">
          <h1>{{ product.name }}</h1>
          <p class="desc">{{ product.description }}</p>
          <div class="price-box">
            <span class="label">价格</span>
            <span class="price">&yen;{{ product.price }}</span>
          </div>

          <!-- SKU 选择 -->
          <div class="sku-section">
            <p class="label">规格</p>
            <div class="sku-list">
              <el-tag
                v-for="sku in skus"
                :key="sku.id"
                :type="selectedSku?.id === sku.id ? 'danger' : 'info'"
                :effect="selectedSku?.id === sku.id ? 'dark' : 'plain'"
                class="sku-tag"
                @click="selectedSku = sku"
              >
                {{ sku.name }} &nbsp;&yen;{{ sku.price }}
              </el-tag>
            </div>
          </div>

          <div class="qty-section">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="99" />
            <span class="stock">库存: {{ selectedSku?.stock || product.stock || 100 }}</span>
          </div>

          <div class="action-btns">
            <el-button type="primary" size="large" @click="addToCart">
              <el-icon><ShoppingCart /></el-icon> 加入购物车
            </el-button>
            <el-button type="danger" size="large" @click="buyNow">立即购买</el-button>
          </div>
        </div>
      </div>

      <!-- 商品详情 Tab -->
      <el-tabs style="margin-top:30px">
        <el-tab-pane label="商品详情">
          <div class="detail-desc">{{ product.detail || '暂无详情信息' }}</div>
        </el-tab-pane>
        <el-tab-pane label="规格参数">规格参数内容</el-tab-pane>
        <el-tab-pane label="用户评价">暂无评价</el-tab-pane>
      </el-tabs>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import { ShoppingCart } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const placeholder = 'https://via.placeholder.com/500x500?text=Product'
const quantity = ref(1)

const product = reactive({
  id: route.params.id,
  name: 'iPhone 15 Pro Max 256GB',
  description: 'A17 Pro芯片，钛金属设计，超级 Retina XDR 显示屏',
  price: '9999',
  stock: 100,
  pic: ''
})

const skus = ref([
  { id: 1, name: '暗夜紫 256GB', price: 9999, stock: 50 },
  { id: 2, name: '暗夜紫 512GB', price: 10999, stock: 30 },
  { id: 3, name: '原色钛 256GB', price: 9999, stock: 20 },
])
const selectedSku = ref(null)

const addToCart = () => { ElMessage.success('已加入购物车') }
const buyNow = () => { router.push('/cart') }
</script>

<style scoped>
.content { max-width: 1200px; margin: 0 auto; padding: 20px; }
.detail-main { display: flex; gap: 40px; background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 2px 12px rgba(0,0,0,0.06); }
.detail-img { flex-shrink: 0; width: 450px; height: 450px; background: #f5f7fa; border-radius: 8px; display: flex; align-items: center; justify-content: center; }
.detail-img img { max-width: 100%; max-height: 100%; object-fit: contain; }
.detail-info { flex: 1; }
.detail-info h1 { font-size: 22px; margin: 0 0 12px; }
.detail-info .desc { color: #909399; font-size: 14px; margin: 0 0 20px; }
.price-box { background: #fef0f0; padding: 16px 20px; border-radius: 6px; margin-bottom: 20px; }
.price-box .label { color: #909399; margin-right: 10px; }
.price-box .price { color: #f56c6c; font-size: 28px; font-weight: 700; }
.sku-section, .qty-section { margin-bottom: 16px; }
.label { color: #606266; font-size: 14px; margin-bottom: 8px; display: inline-block; }
.sku-list { display: flex; gap: 10px; flex-wrap: wrap; }
.sku-tag { cursor: pointer; transition: all 0.2s; }
.qty-section { display: flex; align-items: center; gap: 12px; }
.stock { color: #909399; font-size: 13px; }
.action-btns { display: flex; gap: 16px; margin-top: 20px; }
.detail-desc { padding: 20px; color: #606266; line-height: 1.8; min-height: 200px; }
</style>
