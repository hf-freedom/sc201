<template>
  <div>
    <div style="margin-bottom: 20px">
      <el-button type="primary" @click="checkAlerts">手动检查预警</el-button>
    </div>
    <el-table :data="alerts" style="width: 100%" border>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.resolved ? 'info' : 'danger'">
            {{ scope.row.resolved ? '已处理' : '待处理' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="warehouseId" label="仓库" width="120" />
      <el-table-column label="商品名称" width="150">
        <template #default="scope">
          {{ getProductName(scope.row.productId) }}
        </template>
      </el-table-column>
      <el-table-column prop="message" label="预警信息" />
      <el-table-column prop="currentStock" label="当前库存" width="100" />
      <el-table-column prop="inTransitQuantity" label="在途" width="80" />
      <el-table-column prop="safetyStock" label="安全库存" width="100" />
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Alerts',
  data() {
    return {
      alerts: [],
      products: []
    }
  },
  mounted() {
    this.loadData()
    this.interval = setInterval(() => this.loadData(), 10000)
  },
  beforeUnmount() {
    if (this.interval) clearInterval(this.interval)
  },
  methods: {
    async loadData() {
      const [a, p] = await Promise.all([api.getAlerts(), api.getProducts()])
      this.alerts = a.data.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
      this.products = p.data
    },
    getProductName(id) {
      const p = this.products.find(x => x.id === id)
      return p ? p.name : id
    },
    async checkAlerts() {
      const res = await api.checkAlerts()
      if (res.data.length > 0) {
        this.$message.warning(`发现 ${res.data.length} 个新预警`)
      } else {
        this.$message.success('库存正常，无预警')
      }
      this.loadData()
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>
