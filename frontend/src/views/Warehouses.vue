<template>
  <div>
    <div style="margin-bottom: 20px; display: flex; align-items: center; gap: 15px">
      <el-button type="primary" @click="dialogVisible = true">新增仓库</el-button>
      <el-button type="warning" @click="showStocktakeDialog">
        <i class="el-icon-s-data" /> 开始盘点
      </el-button>
      <el-tag v-if="frozenCount > 0" type="warning" effect="dark" style="margin-left: 10px">
        ⚠️ 有 {{ frozenCount }} 个仓库正在盘点冻结中
      </el-tag>
    </div>
    
    <el-table :data="warehouses" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="120" />
      <el-table-column prop="name" label="仓库名称" />
      <el-table-column prop="location" label="位置" />
      <el-table-column label="盘点状态" width="140">
        <template #default="scope">
          <el-tag :type="scope.row.frozen ? 'warning' : 'success'" effect="dark" size="small">
            <span v-if="scope.row.frozen">❄️ 盘点冻结中</span>
            <span v-else>✅ 正常运营</span>
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="冻结截止时间" width="200">
        <template #default="scope">
          <span v-if="scope.row.frozen" style="color: #E6A23C">
            {{ formatDate(scope.row.frozenUntil) }}
          </span>
          <span v-else style="color: #909399">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button v-if="!scope.row.frozen" size="small" type="warning" @click="freezeWarehouse(scope.row)">
            <i class="el-icon-lock" /> 冻结盘点
          </el-button>
          <el-button v-if="scope.row.frozen" size="small" type="success" @click="unfreezeWarehouse(scope.row)">
            <i class="el-icon-unlock" /> 结束盘点解冻
          </el-button>
          <el-button size="small" type="primary" @click="viewInventory(scope.row)">
            <i class="el-icon-view" /> 查看库存
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog title="新增仓库" v-model="dialogVisible" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveWarehouse">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog title="仓库盘点管理" v-model="stocktakeDialogVisible" width="750px">
      <el-alert title="盘点冻结期间，仓库将无法进行出入库和调拨操作，请谨慎操作！" type="warning" :closable="false" style="margin-bottom: 20px">
        <template #title>
          <i class="el-icon-warning-outline" /> 重要提示
        </template>
      </el-alert>
      
      <el-form :model="stocktakeForm" label-width="100px">
        <el-form-item label="选择仓库">
          <el-select v-model="stocktakeForm.warehouseId" style="width: 100%" @change="loadWarehouseInventory">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id">
              <span>{{ w.name }}</span>
              <el-tag v-if="w.frozen" size="mini" type="warning" style="margin-left: 10px">冻结中</el-tag>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="冻结时长">
          <el-radio-group v-model="stocktakeForm.freezeHours">
            <el-radio :label="1">1小时</el-radio>
            <el-radio :label="4">4小时</el-radio>
            <el-radio :label="8">8小时</el-radio>
            <el-radio :label="24">24小时</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <div v-if="inventoryList.length > 0" style="margin-top: 20px">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px">
          <h4 style="margin: 0">
            <i class="el-icon-box" /> 当前库存盘点表
          </h4>
          <el-tag type="info" size="small">共 {{ inventoryList.length }} 种商品</el-tag>
        </div>
        <el-table :data="inventoryList" size="small" border style="max-height: 350px; overflow-y: auto">
          <el-table-column prop="productId" label="商品ID" width="100" />
          <el-table-column label="商品名称" width="130">
            <template #default="scope">
              {{ getProductName(scope.row.productId) }}
            </template>
          </el-table-column>
          <el-table-column prop="batchId" label="批次" width="120" />
          <el-table-column label="系统库存" width="100" align="right">
            <template #default="scope">
              <span style="font-weight: bold; color: #409EFF">{{ scope.row.quantity }}</span>
            </template>
          </el-table-column>
          <el-table-column label="盘点数量" width="130">
            <template #default="scope">
              <el-input-number v-model="scope.row.stocktakeQty" :min="0" size="small" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="差异" width="80" align="center">
            <template #default="scope">
              <span 
                :style="{color: (scope.row.stocktakeQty - scope.row.quantity) === 0 ? '#67c23a' : '#f56c6c', fontWeight: 'bold'}"
              >
                {{ scope.row.stocktakeQty - scope.row.quantity > 0 ? '+' : '' }}{{ scope.row.stocktakeQty - scope.row.quantity }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="scope">
              <el-tag size="mini" :type="(scope.row.stocktakeQty - scope.row.quantity) === 0 ? 'success' : 'danger'">
                {{ (scope.row.stocktakeQty - scope.row.quantity) === 0 ? '账实相符' : '有差异' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else-if="stocktakeForm.warehouseId" style="margin-top: 20px; text-align: center; padding: 40px; color: #909399">
        <i class="el-icon-empty-data" style="font-size: 48px; display: block; margin-bottom: 15px" />
        <p>该仓库暂无库存数据</p>
      </div>
      
      <template #footer>
        <el-button @click="stocktakeDialogVisible = false">取消</el-button>
        <el-button v-if="stocktakeForm.warehouseId && !isWarehouseFrozen" type="warning" @click="startStocktake">
          <i class="el-icon-lock" /> 开始盘点（冻结仓库）
        </el-button>
        <el-button v-if="stocktakeForm.warehouseId && isWarehouseFrozen" type="success" @click="completeStocktake">
          <i class="el-icon-unlock" /> 完成盘点（解冻仓库）
        </el-button>
      </template>
    </el-dialog>

    <el-dialog title="仓库库存详情" v-model="inventoryDialogVisible" width="750px">
      <template #header>
        <div style="display: flex; align-items: center">
          <i class="el-icon-office-building" style="margin-right: 10px" />
          <span>{{ currentWarehouse?.name }} - 库存清单</span>
          <el-tag v-if="currentWarehouse?.frozen" type="warning" effect="dark" style="margin-left: 15px">
            ❄️ 盘点冻结中
          </el-tag>
        </div>
      </template>
      <el-table :data="warehouseInventories" border>
        <el-table-column prop="productId" label="商品ID" width="100" />
        <el-table-column label="商品名称" width="130">
          <template #default="scope">
            {{ getProductName(scope.row.productId) }}
          </template>
        </el-table-column>
        <el-table-column prop="batchId" label="批次" width="120" />
        <el-table-column label="库存状态" width="120">
          <template #default="scope">
            <el-tag size="small" :type="getStockStatusType(scope.row.stockStatus)">
              {{ getStockStatusText(scope.row.stockStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="总数量" width="100" align="right" />
        <el-table-column prop="lockedQuantity" label="锁定数量" width="100" align="right">
          <template #default="scope">
            <span style="color: #E6A23C">{{ scope.row.lockedQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column label="可用数量" width="100" align="right">
          <template #default="scope">
            <span style="color: #67C23A; font-weight: bold">{{ scope.row.quantity - scope.row.lockedQuantity }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="inventoryDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Warehouses',
  data() {
    return {
      warehouses: [],
      products: [],
      inventories: [],
      dialogVisible: false,
      stocktakeDialogVisible: false,
      inventoryDialogVisible: false,
      form: { name: '', location: '' },
      stocktakeForm: { warehouseId: '', freezeHours: 4 },
      inventoryList: [],
      warehouseInventories: [],
      currentWarehouse: null
    }
  },
  computed: {
    frozenCount() {
      return this.warehouses.filter(w => w.frozen).length
    },
    isWarehouseFrozen() {
      const w = this.warehouses.find(x => x.id === this.stocktakeForm.warehouseId)
      return w?.frozen || false
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [w, p, i] = await Promise.all([
        api.getWarehouses(),
        api.getProducts(),
        api.getInventories()
      ])
      this.warehouses = w.data
      this.products = p.data
      this.inventories = i.data
    },
    async saveWarehouse() {
      await api.createWarehouse(this.form)
      this.$message.success('仓库创建成功')
      this.dialogVisible = false
      this.form = { name: '', location: '' }
      this.loadData()
    },
    async freezeWarehouse(warehouse) {
      try {
        const until = new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString()
        await api.freezeWarehouse(warehouse.id, until)
        this.$message.success(`仓库【${warehouse.name}】已冻结，可以开始盘点`)
        this.loadData()
      } catch (e) {
        this.$message.error('冻结失败：' + (e.response?.data?.message || e.message))
      }
    },
    async unfreezeWarehouse(warehouse) {
      try {
        await api.unfreezeWarehouse(warehouse.id)
        this.$message.success(`仓库【${warehouse.name}】已解冻，恢复正常运营`)
        this.loadData()
      } catch (e) {
        this.$message.error('解冻失败：' + (e.response?.data?.message || e.message))
      }
    },
    showStocktakeDialog() {
      this.stocktakeForm = { warehouseId: '', freezeHours: 4 }
      this.inventoryList = []
      this.stocktakeDialogVisible = true
    },
    async loadWarehouseInventory(warehouseId) {
      const res = await api.getInventories()
      this.inventoryList = res.data
        .filter(i => i.warehouseId === warehouseId)
        .map(i => ({ ...i, stocktakeQty: i.quantity }))
    },
    async startStocktake() {
      if (!this.stocktakeForm.warehouseId) {
        this.$message.warning('请选择要盘点的仓库')
        return
      }
      try {
        const until = new Date(Date.now() + this.stocktakeForm.freezeHours * 60 * 60 * 1000).toISOString()
        await api.freezeWarehouse(this.stocktakeForm.warehouseId, until)
        await this.loadWarehouseInventory(this.stocktakeForm.warehouseId)
        const w = this.warehouses.find(x => x.id === this.stocktakeForm.warehouseId)
        this.$message.success(`仓库【${w?.name}】已冻结，冻结时长 ${this.stocktakeForm.freezeHours} 小时，请开始盘点`)
        this.loadData()
      } catch (e) {
        this.$message.error('操作失败：' + (e.response?.data?.message || e.message))
      }
    },
    async completeStocktake() {
      if (!this.stocktakeForm.warehouseId) {
        this.$message.warning('请选择仓库')
        return
      }
      try {
        await api.unfreezeWarehouse(this.stocktakeForm.warehouseId)
        const w = this.warehouses.find(x => x.id === this.stocktakeForm.warehouseId)
        this.$message.success(`✅ 【${w?.name}】盘点完成，仓库已解冻恢复正常运营`)
        this.stocktakeDialogVisible = false
        this.loadData()
      } catch (e) {
        this.$message.error('操作失败：' + (e.response?.data?.message || e.message))
      }
    },
    async viewInventory(warehouse) {
      this.currentWarehouse = warehouse
      const res = await api.getInventories()
      this.warehouseInventories = res.data.filter(i => i.warehouseId === warehouse.id)
      this.inventoryDialogVisible = true
    },
    getProductName(productId) {
      const p = this.products.find(x => x.id === productId)
      return p ? p.name : productId
    },
    getStockStatusType(status) {
      const map = { 'NORMAL': 'success', 'DAMAGED': 'danger', 'FROZEN': 'warning', 'PENDING_INSPECTION': 'info' }
      return map[status] || 'info'
    },
    getStockStatusText(status) {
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
