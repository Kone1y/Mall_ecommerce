<template>
  <div class="center-page">
    <AppHeader />
    <div class="content">
      <div class="center-layout">
        <!-- 左侧菜单 -->
        <div class="center-sidebar">
          <div class="user-avatar">
            <el-avatar :size="64" icon="UserFilled" />
            <p>用户名</p>
          </div>
          <el-menu :default-active="activeMenu">
            <el-menu-item index="info">个人信息</el-menu-item>
            <el-menu-item index="order">我的订单</el-menu-item>
            <el-menu-item index="coupon">我的优惠券</el-menu-item>
            <el-menu-item index="collect">我的收藏</el-menu-item>
            <el-menu-item index="address">收货地址</el-menu-item>
          </el-menu>
        </div>

        <!-- 右侧内容 -->
        <div class="center-main">
          <h3>个人信息</h3>
          <el-form label-width="100px" style="max-width:400px">
            <el-form-item label="用户名">
              <el-input value="testuser" disabled />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input placeholder="未绑定" />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary">保存修改</el-button>
            </el-form-item>
          </el-form>

          <h3 style="margin-top:30px">我的优惠券</h3>
          <el-row :gutter="16">
            <el-col :span="8" v-for="c in coupons" :key="c.id">
              <div class="coupon-card" :class="{ used: c.status === 1 }">
                <div class="coupon-amount">
                  <b>&yen;{{ c.amount }}</b>
                  <p>满{{ c.minAmount }}可用</p>
                </div>
                <div class="coupon-info">
                  <p>{{ c.name }}</p>
                  <p>{{ c.endTime }}</p>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </div>
    </div>
    <AppFooter />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const activeMenu = ref('info')

const coupons = ref([
  { id: 1, name: '新人优惠券', amount: 50, minAmount: 200, endTime: '2026-12-31', status: 0 },
  { id: 2, name: '满减券', amount: 100, minAmount: 500, endTime: '2026-08-31', status: 0 },
  { id: 3, name: '已使用', amount: 30, minAmount: 100, endTime: '2026-07-01', status: 1 },
])
</script>

<style scoped>
.content { max-width: 1200px; margin: 0 auto; padding: 20px; }
.center-layout { display: flex; gap: 20px; }
.center-sidebar { width: 200px; flex-shrink: 0; }
.user-avatar { text-align: center; padding: 20px; background: #fff; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 12px; }
.user-avatar p { margin: 10px 0 0; font-size: 16px; }
.center-main { flex: 1; background: #fff; padding: 30px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); }
.coupon-card {
  display: flex;
  border: 2px solid #f56c6c;
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 16px;
  background: #fff;
}
.coupon-card.used { border-color: #dcdfe6; opacity: 0.6; }
.coupon-amount {
  padding: 16px 20px;
  background: linear-gradient(135deg, #f56c6c, #f89898);
  color: #fff;
  text-align: center;
  min-width: 90px;
}
.coupon-card.used .coupon-amount { background: #c0c4cc; }
.coupon-amount b { font-size: 24px; }
.coupon-amount p { margin: 4px 0 0; font-size: 12px; opacity: 0.9; }
.coupon-info { padding: 12px 16px; display: flex; flex-direction: column; justify-content: center; }
.coupon-info p { margin: 0; font-size: 13px; color: #606266; }
.coupon-info p:last-child { color: #909399; font-size: 12px; margin-top: 4px; }
</style>
