<template>
  <div class="cart-page">
    <AppHeader />
    <div class="content">
      <h2 class="page-title">我的购物车</h2>

      <el-table :data="cartItems" style="width:100%" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="商品" min-width="300">
          <template #default="{ row }">
            <div class="cart-product">
              <img :src="row.pic || placeholder" class="cart-thumb" />
              <div>
                <p class="name">{{ row.productName }}</p>
                <p class="sku">规格: {{ row.specs || '默认' }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120" align="center">
          <template #default="{ row }">&yen;{{ row.productPrice }}</template>
        </el-table-column>
        <el-table-column label="数量" width="160" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.quantity" :min="1" :max="99" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120" align="center">
          <template #default="{ row }">
            <span class="subtotal">&yen;{{ (row.productPrice * row.quantity).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" align="center">
          <template #default="{ row }">
            <el-button type="danger" link @click="removeItem(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="cartItems.length === 0" description="购物车是空的" />

      <div class="cart-footer">
        <div class="cart-summary">
          <span>已选 <b>{{ selectedItems.length }}</b> 件商品</span>
          <span>合计: <b class="total-price">&yen;{{ totalPrice }}</b></span>
        </div>
        <el-button type="primary" size="large" :disabled="selectedItems.length === 0" @click="checkout">
          去结算 ({{ selectedItems.length }})
        </el-button>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const placeholder = 'https://via.placeholder.com/80x80?text=Item'

const cartItems = ref([
  { skuId: 1, productName: 'iPhone 15 Pro Max 256GB', specs: '暗夜紫', productPrice: 9999, quantity: 1, pic: '' },
  { skuId: 2, productName: 'AirPods Pro 2', specs: '白色', productPrice: 1799, quantity: 2, pic: '' },
])

const selectedItems = ref([])
const handleSelectionChange = (val) => { selectedItems.value = val }

const totalPrice = computed(() =>
  selectedItems.value.reduce((sum, item) => sum + item.productPrice * item.quantity, 0).toFixed(2)
)

const removeItem = (row) => {
  cartItems.value = cartItems.value.filter(i => i.skuId !== row.skuId)
}
const checkout = () => { /* 跳转订单确认 */ }
</script>

<style scoped>
.content { max-width: 1200px; margin: 0 auto; padding: 20px; }
.page-title { margin-bottom: 20px; }
.cart-product { display: flex; align-items: center; gap: 12px; }
.cart-thumb { width: 60px; height: 60px; border-radius: 4px; object-fit: contain; background: #f5f7fa; }
.cart-product .name { font-size: 14px; margin: 0 0 4px; }
.cart-product .sku { font-size: 12px; color: #909399; margin: 0; }
.subtotal { color: #f56c6c; font-weight: 600; }
.cart-footer {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
  margin-top: 20px;
}
.cart-summary { color: #606266; font-size: 14px; }
.total-price { color: #f56c6c; font-size: 22px; }
</style>
