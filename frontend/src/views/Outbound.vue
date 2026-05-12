<template>
  <div>
    <div style="margin-bottom: 20px">
      <el-button type="primary" @click="dialogVisible = true">新增出库单</el-button>
    </div>
    <el-table :data="orders" style="width: 100%" border>
      <el-table-column prop="orderNo" label="单号" width="180" />
      <el-table-column prop="warehouseId" label="仓库" width="120" />
      <el-table-column prop="customer" label="客户" />
      <el-table-column label="商品明细">
        <template #default="scope">
          <el-tag v-for="item in scope.row.items" :key="item.id" style="margin-right: 5px">
            {{ getProductName(item.productId) }} x{{ item.quantity }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <el-button v-if="scope.row.status === 'CREATED'" size="small" type="warning" @click="lockOrder(scope.row)">
            锁定库存
          </el-button>
          <el-button v-if="scope.row.status === 'LOCKED'" size="small" type="success" @click="approveOrder(scope.row)">
            审核出库
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog title="新增出库单" v-model="dialogVisible" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="仓库">
          <el-select v-model="form.warehouseId" style="width: 100%">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="客户">
          <el-input v-model="form.customer" />
        </el-form-item>
        <el-form-item label="商品明细">
          <el-button size="small" type="primary" @click="addItem">添加商品</el-button>
          <el-table :data="form.items" style="margin-top: 10px" size="small">
            <el-table-column label="商品" width="200">
              <template #default="scope">
                <el-select v-model="scope.row.productId" style="width: 100%">
                  <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="批次" width="200">
              <template #default="scope">
                <el-select v-model="scope.row.batchId" style="width: 100%">
                  <el-option v-for="b in getProductBatches(scope.row.productId)" :key="b.id" :label="b.batchNo" :value="b.id" />
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="数量">
              <template #default="scope">
                <el-input-number v-model="scope.row.quantity" :min="1" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="scope">
                <el-button size="mini" type="danger" @click="removeItem(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveOrder">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Outbound',
  data() {
    return {
      orders: [],
      warehouses: [],
      products: [],
      batches: [],
      dialogVisible: false,
      form: { warehouseId: '', customer: '', items: [] }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [o, w, p, b] = await Promise.all([
        api.getOutboundOrders(),
        api.getWarehouses(),
        api.getProducts(),
        api.getBatches()
      ])
      this.orders = o.data
      this.warehouses = w.data
      this.products = p.data
      this.batches = b.data
    },
    getProductName(id) {
      const p = this.products.find(x => x.id === id)
      return p ? p.name : id
    },
    getProductBatches(productId) {
      if (!productId) return []
      return this.batches.filter(b => b.productId === productId)
    },
    addItem() {
      this.form.items.push({ productId: '', batchId: '', quantity: 1 })
    },
    removeItem(index) {
      this.form.items.splice(index, 1)
    },
    async saveOrder() {
      const data = { ...this.form }
      await api.createOutboundOrder(data)
      this.$message.success('出库单已创建，请先锁定库存')
      this.dialogVisible = false
      this.form = { warehouseId: '', customer: '', items: [] }
      this.loadData()
    },
    async lockOrder(order) {
      try {
        await api.lockOutboundOrder(order.id)
        this.$message.success('库存已锁定')
        this.loadData()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '锁定失败')
      }
    },
    async approveOrder(order) {
      try {
        await api.approveOutboundOrder(order.id)
        this.$message.success('审核通过，已扣减库存')
        this.loadData()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '审核失败')
      }
    },
    getStatusType(status) {
      const map = { 'CREATED': 'info', 'LOCKED': 'warning', 'APPROVED': 'success', 'CANCELLED': 'danger' }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = { 'CREATED': '待锁定', 'LOCKED': '已锁定', 'APPROVED': '已出库', 'CANCELLED': '已取消' }
      return map[status] || status
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>
