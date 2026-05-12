<template>
  <div>
    <div style="margin-bottom: 20px">
      <el-select v-model="filterWarehouse" placeholder="选择仓库" clearable style="width: 150px; margin-right: 10px" @change="loadData">
        <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
      </el-select>
      <el-select v-model="filterProduct" placeholder="选择商品" clearable style="width: 150px" @change="loadData">
        <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
      </el-select>
      <el-button type="primary" @click="loadSummary">查看汇总</el-button>
    </div>
    
    <el-card v-if="summary" style="margin-bottom: 20px">
      <template #header>
        <span>库存汇总</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div style="font-size: 14px; color: #909399">总库存</div>
          <div style="font-size: 24px; font-weight: bold">{{ summary.totalStock }}</div>
        </el-col>
        <el-col :span="6">
          <div style="font-size: 14px; color: #909399">锁定库存</div>
          <div style="font-size: 24px; font-weight: bold; color: #E6A23C">{{ summary.lockedStock }}</div>
        </el-col>
        <el-col :span="6">
          <div style="font-size: 14px; color: #909399">可用库存</div>
          <div style="font-size: 24px; font-weight: bold; color: #67C23A">{{ summary.availableStock }}</div>
        </el-col>
        <el-col :span="6">
          <div style="font-size: 14px; color: #909399">在途库存</div>
          <div style="font-size: 24px; font-weight: bold; color: #409EFF">{{ summary.inTransitStock }}</div>
        </el-col>
      </el-row>
    </el-card>
    
    <el-table :data="inventories" style="width: 100%" border>
      <el-table-column prop="warehouseId" label="仓库" width="120" />
      <el-table-column prop="productId" label="商品ID" width="120" />
      <el-table-column label="商品名称" width="120">
        <template #default="scope">
          {{ getProductName(scope.row.productId) }}
        </template>
      </el-table-column>
      <el-table-column prop="batchId" label="批次ID" width="120" />
      <el-table-column prop="quantity" label="总数量" width="100" />
      <el-table-column prop="lockedQuantity" label="锁定数量" width="100" />
      <el-table-column label="可用数量" width="100">
        <template #default="scope">
          {{ scope.row.quantity - scope.row.lockedQuantity }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.stockStatus)">{{ getStatusText(scope.row.stockStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="updatedAt" label="更新时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.updatedAt) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Inventory',
  data() {
    return {
      inventories: [],
      warehouses: [],
      products: [],
      filterWarehouse: '',
      filterProduct: '',
      summary: null
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [i, w, p] = await Promise.all([
        api.getInventories(),
        api.getWarehouses(),
        api.getProducts()
      ])
      let data = i.data
      if (this.filterWarehouse) data = data.filter(x => x.warehouseId === this.filterWarehouse)
      if (this.filterProduct) data = data.filter(x => x.productId === this.filterProduct)
      this.inventories = data
      this.warehouses = w.data
      this.products = p.data
    },
    async loadSummary() {
      const res = await api.getInventorySummary(this.filterWarehouse, this.filterProduct)
      this.summary = res.data
    },
    getProductName(id) {
      const p = this.products.find(x => x.id === id)
      return p ? p.name : id
    },
    getStatusType(status) {
      const map = { 'NORMAL': 'success', 'DAMAGED': 'danger', 'FROZEN': 'warning', 'PENDING_INSPECTION': 'info' }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = { 'NORMAL': '正常', 'DAMAGED': '破损', 'FROZEN': '冻结', 'PENDING_INSPECTION': '待检' }
      return map[status] || status
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>
