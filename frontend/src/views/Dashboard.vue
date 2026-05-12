<template>
  <div>
    <h2>数据概览</h2>
    <el-row :gutter="20">
      <el-col :span="4">
        <el-card shadow="hover">
          <div style="text-align: center">
            <i class="el-icon-office-building" style="font-size: 30px; color: #409EFF"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">仓库数量</div>
            <div style="font-size: 28px; color: #303133">{{ warehouses.length }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div style="text-align: center">
            <i class="el-icon-goods" style="font-size: 30px; color: #67C23A"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">商品数量</div>
            <div style="font-size: 28px; color: #303133">{{ products.length }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div style="text-align: center">
            <i class="el-icon-box" style="font-size: 30px; color: #E6A23C"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">库存总量</div>
            <div style="font-size: 28px; color: #303133">{{ totalStock }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover">
          <div style="text-align: center">
            <i class="el-icon-warning" style="font-size: 30px; color: #F56C6C"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">待处理预警</div>
            <div style="font-size: 28px; color: #303133">{{ pendingAlerts }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" @click.native="goToWarehouses">
          <div style="text-align: center; cursor: pointer">
            <i class="el-icon-snowflake" style="font-size: 30px; color: #E6A23C"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">
              <span style="color: #E6A23C; font-weight: bold">冻结中仓库</span>
            </div>
            <div style="font-size: 28px; color: #E6A23C; font-weight: bold">{{ frozenWarehouses }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" @click.native="goToRiskTransfers">
          <div style="text-align: center; cursor: pointer">
            <i class="el-icon-lock" style="font-size: 30px; color: #F56C6C"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">
              <span style="color: #F56C6C; font-weight: bold">风险调拨单</span>
            </div>
            <div style="font-size: 28px; color: #F56C6C; font-weight: bold">{{ riskTransfersCount }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card shadow="hover" @click.native="goToExceptions">
          <div style="text-align: center; cursor: pointer">
            <i class="el-icon-error" style="font-size: 30px; color: #E6A23C"></i>
            <div style="margin-top: 10px; font-size: 14px; color: #909399">
              <span style="color: #E6A23C; font-weight: bold">待处理异常</span>
            </div>
            <div style="font-size: 28px; color: #E6A23C; font-weight: bold">{{ pendingExceptions }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>最近调拨单</span>
              <el-tag type="danger" v-if="riskTransfersCount > 0" style="cursor: pointer" @click="goToRiskTransfers">
                {{ riskTransfersCount }} 笔风险
              </el-tag>
            </div>
          </template>
          <el-table :data="recentTransfers" style="width: 100%" size="small">
            <el-table-column prop="orderNo" label="单号" width="160" />
            <el-table-column prop="sourceWarehouseId" label="源仓库" width="100" />
            <el-table-column prop="targetWarehouseId" label="目标仓库" width="100" />
            <el-table-column label="状态" width="140">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" :effect="scope.row.status === 'RISK' ? 'dark' : 'light'">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="风险标记" width="100" align="center">
              <template #default="scope">
                <span v-if="scope.row.status === 'RISK'" style="color: #F56C6C; font-weight: bold">
                  ⚠️ 高风险
                </span>
                <span v-else style="color: #67C23A">正常</span>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>风险调拨单明细</span>
          </template>
          <el-table :data="riskTransferList" style="width: 100%" size="small" empty-text="暂无风险调拨单">
            <el-table-column prop="orderNo" label="单号" width="160" />
            <el-table-column prop="sourceWarehouseId" label="源仓库" width="100" />
            <el-table-column prop="targetWarehouseId" label="目标仓库" width="100" />
            <el-table-column label="状态" width="140">
              <template #default="scope">
                <el-tag type="danger" effect="dark">风险</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="更新时间" width="180">
              <template #default="scope">
                {{ formatDate(scope.row.updatedAt) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button type="text" size="small" @click="goToTransfer">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>出库单状态</span>
          </template>
          <el-table :data="outboundStats" style="width: 100%" size="small">
            <el-table-column prop="orderNo" label="单号" width="160" />
            <el-table-column prop="warehouseId" label="仓库" width="100" />
            <el-table-column label="状态" width="120">
              <template #default="scope">
                <el-tag :type="getOutboundStatusType(scope.row.status)">{{ getOutboundStatusText(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>待处理异常任务</span>
          </template>
          <el-table :data="exceptionList" style="width: 100%" size="small" empty-text="暂无待处理异常">
            <el-table-column label="类型" width="100">
              <template #default="scope">
                <el-tag :type="getExceptionType(scope.row.taskType)" size="small">{{ getExceptionText(scope.row.taskType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="transferOrderId" label="关联调拨单" width="180" />
            <el-table-column prop="reason" label="原因" show-overflow-tooltip />
            <el-table-column label="操作" width="100">
              <template #default="scope">
                <el-button type="text" size="small" @click="goToExceptions">处理</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import api from '../api'
import { useRouter } from 'vue-router'

export default {
  name: 'Dashboard',
  setup() {
    const router = useRouter()
    return { router }
  },
  data() {
    return {
      warehouses: [],
      products: [],
      inventories: [],
      transfers: [],
      outbounds: [],
      alerts: [],
      exceptions: []
    }
  },
  computed: {
    totalStock() {
      return this.inventories.reduce((sum, i) => sum + i.quantity, 0)
    },
    pendingAlerts() {
      return this.alerts.filter(a => !a.resolved).length
    },
    frozenWarehouses() {
      return this.warehouses.filter(w => w.frozen).length
    },
    riskTransfersCount() {
      return this.transfers.filter(t => t.status === 'RISK').length
    },
    pendingExceptions() {
      return this.exceptions.filter(e => !e.resolved).length
    },
    recentTransfers() {
      return [...this.transfers].sort((a, b) => 
        new Date(b.createdAt) - new Date(a.createdAt)
      ).slice(0, 5)
    },
    riskTransferList() {
      return this.transfers.filter(t => t.status === 'RISK').slice(0, 5)
    },
    outboundStats() {
      return [...this.outbounds].sort((a, b) => 
        new Date(b.createdAt) - new Date(a.createdAt)
      ).slice(0, 5)
    },
    exceptionList() {
      return this.exceptions.filter(e => !e.resolved).slice(0, 5)
    }
  },
  mounted() {
    this.loadData()
    this.interval = setInterval(() => this.loadData(), 5000)
  },
  beforeUnmount() {
    if (this.interval) clearInterval(this.interval)
  },
  methods: {
    async loadData() {
      try {
        const [w, p, i, t, o, a, e] = await Promise.all([
          api.getWarehouses(),
          api.getProducts(),
          api.getInventories(),
          api.getTransferOrders(),
          api.getOutboundOrders(),
          api.getAlerts(),
          api.getExceptions()
        ])
        this.warehouses = w.data
        this.products = p.data
        this.inventories = i.data
        this.transfers = t.data
        this.outbounds = o.data
        this.alerts = a.data
        this.exceptions = e.data
      } catch (e) {
        console.error(e)
      }
    },
    goToWarehouses() {
      this.$router.push('/warehouses')
    },
    goToRiskTransfers() {
      this.$router.push('/transfer')
    },
    goToTransfer() {
      this.$router.push('/transfer')
    },
    goToExceptions() {
      this.$router.push('/exceptions')
    },
    getStatusType(status) {
      const map = {
        'REQUESTED': 'info',
        'OUTBOUND': 'warning',
        'IN_TRANSIT': 'warning',
        'INBOUND_CONFIRMED': 'success',
        'COMPLETED': 'success',
        'REJECTED': 'danger',
        'RISK': 'danger',
        'RETURNED': 'info'
      }
      return map[status] || 'info'
    },
    getStatusText(status) {
      const map = {
        'REQUESTED': '申请中',
        'OUTBOUND': '已出库',
        'IN_TRANSIT': '运输中',
        'INBOUND_CONFIRMED': '已入库',
        'COMPLETED': '已完成',
        'REJECTED': '已拒收',
        'RISK': '⚠️ 风险',
        'RETURNED': '已退回'
      }
      return map[status] || status
    },
    getOutboundStatusType(status) {
      const map = {
        'CREATED': 'info',
        'LOCKED': 'warning',
        'APPROVED': 'success',
        'SHIPPED': 'success',
        'CANCELLED': 'danger'
      }
      return map[status] || 'info'
    },
    getOutboundStatusText(status) {
      const map = {
        'CREATED': '待锁定',
        'LOCKED': '已锁定',
        'APPROVED': '已出库',
        'SHIPPED': '已发货',
        'CANCELLED': '已取消'
      }
      return map[status] || status
    },
    getExceptionType(type) {
      const map = {
        'SHORTAGE': 'warning',
        'RETURN': 'danger',
        'STALE': 'danger'
      }
      return map[type] || 'info'
    },
    getExceptionText(type) {
      const map = {
        'SHORTAGE': '缺货',
        'RETURN': '退回',
        'STALE': '超时'
      }
      return map[type] || type
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>
