<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #545c64">
      <el-menu
        :default-active="$route.path"
        class="el-menu-vertical-demo"
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
        router
      >
        <el-menu-item index="/">
          <i class="el-icon-menu"></i>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/warehouses">
          <i class="el-icon-office-building"></i>
          <span>仓库管理</span>
        </el-menu-item>
        <el-menu-item index="/products">
          <i class="el-icon-goods"></i>
          <span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/batches">
          <i class="el-icon-collection-tag"></i>
          <span>批次管理</span>
        </el-menu-item>
        <el-menu-item index="/inventory">
          <i class="el-icon-box"></i>
          <span>库存查询</span>
        </el-menu-item>
        <el-menu-item index="/inbound">
          <i class="el-icon-download"></i>
          <span>入库管理</span>
        </el-menu-item>
        <el-menu-item index="/outbound">
          <i class="el-icon-upload"></i>
          <span>出库管理</span>
        </el-menu-item>
        <el-menu-item index="/transfer">
          <i class="el-icon-sort"></i>
          <span>调拨管理</span>
        </el-menu-item>
        <el-menu-item index="/alerts">
          <i class="el-icon-warning"></i>
          <span>补货预警</span>
        </el-menu-item>
        <el-menu-item index="/exceptions">
          <i class="el-icon-error"></i>
          <span>异常任务</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="text-align: right; font-size: 12px; background-color: #fff">
        <div style="font-size: 20px; font-weight: bold; line-height: 60px; float: left; margin-left: 20px">
          仓库库存调拨系统
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
body {
  margin: 0;
  padding: 0;
}
.el-menu-item {
  height: 50px;
  line-height: 50px;
}
</style>
