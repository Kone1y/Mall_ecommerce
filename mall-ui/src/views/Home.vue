<template>
  <div class="home-page">
    <AppHeader />
    <div class="home-content">
      <!-- 轮播 Banner -->
      <section class="banner-section">
        <el-carousel height="360px">
          <el-carousel-item v-for="i in 3" :key="i">
            <div class="banner-slide" :class="'banner-' + i">
              <div class="banner-text">
                <h2>{{ banners[i-1].title }}</h2>
                <p>{{ banners[i-1].desc }}</p>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </section>

      <!-- 热销推荐 -->
      <section class="section">
        <div class="section-title">
          <h2>热销推荐</h2>
          <span>TOP SELLERS</span>
        </div>
        <el-row :gutter="20">
          <el-col :xs="12" :sm="8" :md="6" v-for="p in products" :key="p.id">
            <div class="product-card" @click="$router.push('/product/' + p.id)">
              <div class="product-img">
                <img :src="p.pic || placeholder" alt="" />
              </div>
              <div class="product-info">
                <h3>{{ p.name }}</h3>
                <p class="price">&yen;{{ p.price }}</p>
                <el-button type="primary" size="small" @click.stop>加入购物车</el-button>
              </div>
            </div>
          </el-col>
        </el-row>
      </section>

      <!-- 分类推荐 -->
      <section class="section">
        <div class="section-title">
          <h2>精选分类</h2>
          <span>CATEGORIES</span>
        </div>
        <div class="category-grid">
          <div class="category-item" v-for="c in categories" :key="c.id">
            <el-icon size="32" :color="c.color"><component :is="c.icon" /></el-icon>
            <span>{{ c.name }}</span>
          </div>
        </div>
      </section>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'
import { Cellphone, Monitor, Headset, ShoppingCart, Box } from '@element-plus/icons-vue'

const placeholder = 'https://via.placeholder.com/300x300?text=Mall'

const banners = [
  { title: '夏日特惠', desc: '全场满99包邮，限时抢购' },
  { title: '新品上市', desc: '最新款数码产品，抢先体验' },
  { title: '会员专享', desc: '注册即送100元优惠券' }
]

const products = ref([
  { id: 1, name: 'iPhone 15 Pro Max 256GB', price: '9999', pic: '' },
  { id: 2, name: 'MacBook Air M3', price: '8999', pic: '' },
  { id: 3, name: 'AirPods Pro 2', price: '1799', pic: '' },
  { id: 4, name: 'iPad Air 5', price: '4999', pic: '' },
])

const categories = [
  { id: 1, name: '手机数码', icon: 'Cellphone', color: '#409EFF' },
  { id: 2, name: '电脑办公', icon: 'Monitor', color: '#67C23A' },
  { id: 3, name: '影音娱乐', icon: 'Headset', color: '#E6A23C' },
  { id: 4, name: '服饰鞋包', icon: 'ShoppingBag', color: '#F56C6C' },
  { id: 5, name: '食品生鲜', icon: 'Box', color: '#909399' },
]
</script>

<style scoped>
.home-content { max-width: 1200px; margin: 0 auto; padding: 20px; }
.banner-section { margin-bottom: 30px; border-radius: 8px; overflow: hidden; }
.banner-slide {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
.banner-1 { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.banner-2 { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }
.banner-3 { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.banner-text { color: #fff; text-align: center; }
.banner-text h2 { font-size: 36px; margin-bottom: 10px; }
.banner-text p { font-size: 18px; opacity: 0.9; }

.section { margin-bottom: 40px; }
.section-title {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 10px;
}
.section-title h2 { font-size: 22px; margin: 0; }
.section-title span { color: #909399; font-size: 13px; letter-spacing: 2px; }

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
.product-info h3 { font-size: 14px; margin: 0 0 8px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.product-info .price { color: #f56c6c; font-size: 18px; font-weight: 700; margin: 0 0 10px; }

.category-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}
.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 24px 16px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  cursor: pointer;
  transition: transform 0.3s;
}
.category-item:hover { transform: translateY(-4px); }
.category-item span { font-size: 14px; color: #606266; }
</style>
