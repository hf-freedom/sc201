<template>
  <div>
    <div style="margin-bottom: 20px; display: flex; align-items: center; gap: 15px">
      <el-button type="primary" @click="dialogVisible = true">新增调拨单</el-button>
      <el-select v-model="filterStatus" placeholder="按状态筛选" clearable @change="applyFilter">
        <el-option label="全部" value="" />
        <el-option label="申请中" value="REQUESTED" />
        <el-option label="已出库" value="OUTBOUND" />
        <el-option label="运输中" value="IN_TRANSIT" />
        <el-option label="已入库" value="INBOUND_CONFIRMED" />
        <el-option label="已完成" value="COMPLETED" />
        <el-option label="已拒收" value="REJECTED" />
        <el-option label="已退回" value="RETURNED" />
      </el-select>
      <el-button 
        :type="showRiskOnly ? 'danger' : 'warning'" 
        @click="toggleRiskFilter"
        style="margin-left: 10px"
      >
        <span v-if="showRiskOnly">🔴 只看风险调拨</span>
        <span v-else>⚠️ 显示全部</span>
      </el-button>
      <el-tag v-if="riskCount > 0" type="danger" effect="dark" style="margin-left: auto">
        有 {{ riskCount }} 笔调拨单存在风险，请及时处理
      </el-tag>
    </div>
    
    <el-table :data="filteredOrders" style="width: 100%" border>
      <el-table-column prop="orderNo" label="单号" width="180" />
      <el-table-column prop="sourceWarehouseId" label="源仓库" width="120" />
      <el-table-column prop="targetWarehouseId" label="目标仓库" width="120" />
      <el-table-column label="商品明细" min-width="200">
        <template #default="scope">
          <el-tag v-for="item in scope.row.items" :key="item.id" style="margin-right: 5px" size="small">
            {{ getProductName(item.productId) }} x{{ item.quantity }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态流转" width="450">
        <template #default="scope">
          <el-steps :active="getStepIndex(scope.row.status)" finish-status="success" size="small" direction="horizontal">
            <el-step title="申请" />
            <el-step title="出库" />
            <el-step title="运输中" />
            <el-step title="入库确认" />
            <el-step title="完成" />
          </el-steps>
        </template>
      </el-table-column>
      <el-table-column label="当前状态" width="140">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)" :effect="scope.row.status === 'RISK' ? 'dark' : 'light'">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="风险标记" width="120" align="center">
        <template #default="scope">
          <el-tag v-if="scope.row.status === 'RISK'" type="danger" effect="dark" size="small">
            ⚠️ 高风险
          </el-tag>
          <el-tag v-else type="success" size="small">正常</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="scope">
          <el-dropdown v-if="canOperate(scope.row.status)" trigger="click" @command="(cmd) => handleOperation(cmd, scope.row)">
            <el-button size="small" type="primary">
              操作 <i class="el-icon-arrow-down el-icon--right"></i>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-if="scope.row.status === 'REQUESTED'" command="outbound">
                  <span style="color: #e6a23c">➡️ 调拨出库</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="scope.row.status === 'OUTBOUND'" command="intransit">
                  <span style="color: #409eff">🚚 标记运输中</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="scope.row.status === 'IN_TRANSIT'" command="confirm">
                  <span style="color: #67c23a">📥 确认入库</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="scope.row.status === 'IN_TRANSIT'" command="reject">
                  <span style="color: #f56c6c">❌ 拒收入库</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="scope.row.status === 'INBOUND_CONFIRMED'" command="complete">
                  <span style="color: #67c23a">✅ 完成调拨</span>
                </el-dropdown-item>
                <el-dropdown-item v-if="scope.row.status === 'INBOUND_CONFIRMED'" command="viewConfirm">
                  <span>📋 查看入库详情</span>
                </el-dropdown-item>
                <el-dropdown-item command="view">
                  <span>👁️ 查看调拨单</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-button v-else size="small" @click="viewDetail(scope.row)">查看</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog title="新增调拨单" v-model="dialogVisible" width="650px">
      <el-alert title="提示" type="info" :closable="false" style="margin-bottom: 15px">
        调拨单创建后，将依次经过：申请 → 出库 → 运输中 → 入库确认 → 完成
      </el-alert>
      <el-form :model="form" label-width="100px">
        <el-form-item label="源仓库">
          <el-select v-model="form.sourceWarehouseId" style="width: 100%">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标仓库">
          <el-select v-model="form.targetWarehouseId" style="width: 100%">
            <el-option v-for="w in warehouses" :key="w.id" :label="w.name" :value="w.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input type="textarea" v-model="form.remark" :rows="2" />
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
        <el-button type="primary" @click="saveOrder">创建调拨申请</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="调拨出库确认" v-model="outboundDialogVisible" width="500px">
      <el-alert title="出库确认" type="warning" :closable="false" style="margin-bottom: 15px">
        出库后，源仓库库存将扣减，调拨单状态将变为"已出库"
      </el-alert>
      <div v-if="currentOrder">
        <p><strong>调拨单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>源仓库：</strong>{{ currentOrder.sourceWarehouseId }}</p>
        <p><strong>目标仓库：</strong>{{ currentOrder.targetWarehouseId }}</p>
        <h4 style="margin-top: 15px">出库商品：</h4>
        <ul>
          <li v-for="item in currentOrder.items" :key="item.id">
            {{ getProductName(item.productId) }} - 批次 {{ item.batchId }} - 数量：{{ item.quantity }}
          </li>
        </ul>
      </div>
      <template #footer>
        <el-button @click="outboundDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="doOutbound">确认出库</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="标记运输中" v-model="intransitDialogVisible" width="500px">
      <el-alert title="运输确认" type="info" :closable="false" style="margin-bottom: 15px">
        确认后，调拨单状态将变为"运输中"
      </el-alert>
      <div v-if="currentOrder">
        <p><strong>调拨单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>运输路线：</strong>{{ currentOrder.sourceWarehouseId }} → {{ currentOrder.targetWarehouseId }}</p>
      </div>
      <template #footer>
        <el-button @click="intransitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="doIntransit">确认发货</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="入库确认" v-model="confirmDialogVisible" width="600px">
      <el-alert title="重要提示" type="warning" :closable="false" style="margin-bottom: 15px">
        请仔细核对实际收货数量，如有差异将自动生成异常任务。确认后状态将变为"已入库"。
      </el-alert>
      <div v-if="currentOrder">
        <p><strong>调拨单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>目标仓库：</strong>{{ currentOrder.targetWarehouseId }}</p>
        <h4 style="margin-top: 15px">收货确认：</h4>
        <el-table :data="currentOrder.items" size="small" border>
          <el-table-column label="商品" width="150">
            <template #default="scope">
              {{ getProductName(scope.row.productId) }}
            </template>
          </el-table-column>
          <el-table-column label="批次" width="120" prop="batchId" />
          <el-table-column label="应收数量" width="100" align="right" prop="quantity" />
          <el-table-column label="实收数量" width="150">
            <template #default="scope">
              <el-input-number v-model="confirmQuantities[scope.row.id]" :min="0" :max="scope.row.quantity * 2" />
            </template>
          </el-table-column>
          <el-table-column label="差异" width="80" align="right">
            <template #default="scope">
              <span :style="{color: (confirmQuantities[scope.row.id] - scope.row.quantity) === 0 ? '#67c23a' : '#f56c6c'}">
                {{ confirmQuantities[scope.row.id] - scope.row.quantity }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">取消</el-button>
        <el-button type="success" @click="confirmInbound">确认入库</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="拒收入库" v-model="rejectDialogVisible" width="500px">
      <el-alert title="重要提示" type="error" :closable="false" style="margin-bottom: 15px">
        拒收后，调拨单状态将变为"已拒收"，系统将自动生成退回任务和异常任务。
      </el-alert>
      <div v-if="currentOrder">
        <p><strong>调拨单号：</strong>{{ currentOrder.orderNo }}</p>
        <el-form label-width="80px" style="margin-top: 15px">
          <el-form-item label="拒收原因">
            <el-input type="textarea" v-model="rejectReason" :rows="3" placeholder="请详细说明拒收原因" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="rejectTransfer">确认拒收</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="完成调拨" v-model="completeDialogVisible" width="500px">
      <el-alert title="最终确认" type="success" :closable="false" style="margin-bottom: 15px">
        完成后，调拨流程正式结束，状态将变为"已完成"。
      </el-alert>
      <div v-if="currentOrder">
        <p><strong>调拨单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>源仓库：</strong>{{ currentOrder.sourceWarehouseId }}</p>
        <p><strong>目标仓库：</strong>{{ currentOrder.targetWarehouseId }}</p>
        <h4 style="margin-top: 15px">入库明细：</h4>
        <ul>
          <li v-for="item in currentOrder.items" :key="item.id">
            {{ getProductName(item.productId) }} - 批次 {{ item.batchId }} - 
            应收：{{ item.quantity }} / 实收：<strong>{{ item.receivedQuantity || item.quantity }}</strong>
          </li>
        </ul>
      </div>
      <template #footer>
        <el-button @click="completeDialogVisible = false">取消</el-button>
        <el-button type="success" @click="doComplete">完成调拨</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="入库详情" v-model="viewConfirmDialogVisible" width="600px">
      <div v-if="currentOrder">
        <p><strong>调拨单号：</strong>{{ currentOrder.orderNo }}</p>
        <p><strong>状态：</strong><el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag></p>
        <h4 style="margin-top: 15px">入库明细：</h4>
        <el-table :data="currentOrder.items" size="small" border>
          <el-table-column label="商品" width="150">
            <template #default="scope">
              {{ getProductName(scope.row.productId) }}
            </template>
          </el-table-column>
          <el-table-column label="批次" width="120" prop="batchId" />
          <el-table-column label="应收数量" width="100" align="right" prop="quantity" />
          <el-table-column label="实收数量" width="100" align="right">
            <template #default="scope">
              <strong>{{ scope.row.receivedQuantity || scope.row.quantity }}</strong>
            </template>
          </el-table-column>
          <el-table-column label="差异" width="80" align="right">
            <template #default="scope">
              <span :style="{color: ((scope.row.receivedQuantity || scope.row.quantity) - scope.row.quantity) === 0 ? '#67c23a' : '#f56c6c'}">
                {{ (scope.row.receivedQuantity || scope.row.quantity) - scope.row.quantity }}
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="viewConfirmDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <el-dialog title="调拨单详情" v-model="detailDialogVisible" width="700px">
      <div v-if="currentOrder">
        <el-steps :active="getStepIndex(currentOrder.status)" finish-status="success" size="small" style="margin-bottom: 20px">
          <el-step title="申请" :description="formatDate(currentOrder.createdAt)" />
          <el-step title="出库" />
          <el-step title="运输中" />
          <el-step title="入库确认" />
          <el-step title="完成" />
        </el-steps>
        
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="调拨单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="源仓库">{{ currentOrder.sourceWarehouseId }}</el-descriptions-item>
          <el-descriptions-item label="目标仓库">{{ currentOrder.targetWarehouseId }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ formatDate(currentOrder.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="风险状态" :span="2">
            <el-tag v-if="currentOrder.status === 'RISK'" type="danger" effect="dark">高风险</el-tag>
            <el-tag v-else type="success">正常</el-tag>
          </el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.remark" label="备注" :span="2">{{ currentOrder.remark }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.rejectReason" label="拒收原因" :span="2">
            <span style="color: #f56c6c">{{ currentOrder.rejectReason }}</span>
          </el-descriptions-item>
        </el-descriptions>
        
        <h4 style="margin-top: 20px">商品明细：</h4>
        <el-table :data="currentOrder.items" size="small" border>
          <el-table-column label="商品" width="150">
            <template #default="scope">
              {{ getProductName(scope.row.productId) }}
            </template>
          </el-table-column>
          <el-table-column label="批次" width="120" prop="batchId" />
          <el-table-column label="数量" width="100" align="right" prop="quantity" />
          <el-table-column v-if="currentOrder.status === 'INBOUND_CONFIRMED' || currentOrder.status === 'COMPLETED'" label="实收数量" width="100" align="right">
            <template #default="scope">
              <strong>{{ scope.row.receivedQuantity || scope.row.quantity }}</strong>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Transfer',
  data() {
    return {
      orders: [],
      warehouses: [],
      products: [],
      batches: [],
      dialogVisible: false,
      outboundDialogVisible: false,
      intransitDialogVisible: false,
      confirmDialogVisible: false,
      rejectDialogVisible: false,
      completeDialogVisible: false,
      viewConfirmDialogVisible: false,
      detailDialogVisible: false,
      form: { sourceWarehouseId: '', targetWarehouseId: '', remark: '', items: [] },
      currentOrder: null,
      confirmQuantities: {},
      rejectReason: '',
      filterStatus: '',
      showRiskOnly: false
    }
  },
  computed: {
    riskCount() {
      return this.orders.filter(t => t.status === 'RISK').length
    },
    filteredOrders() {
      let list = [...this.orders]
      if (this.filterStatus) {
        list = list.filter(o => o.status === this.filterStatus)
      }
      if (this.showRiskOnly) {
        list = list.filter(o => o.status === 'RISK')
      }
      return list.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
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
      const [o, w, p, b] = await Promise.all([
        api.getTransferOrders(),
        api.getWarehouses(),
        api.getProducts(),
        api.getBatches()
      ])
      this.orders = o.data
      this.warehouses = w.data
      this.products = p.data
      this.batches = b.data
    },
    applyFilter() {
      // 触发computed重新计算
    },
    toggleRiskFilter() {
      this.showRiskOnly = !this.showRiskOnly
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
      if (!this.form.sourceWarehouseId || !this.form.targetWarehouseId || this.form.items.length === 0) {
        this.$message.warning('请填写完整信息')
        return
      }
      const data = { ...this.form }
      await api.createTransferOrder(data)
      this.$message.success('调拨申请已创建')
      this.dialogVisible = false
      this.form = { sourceWarehouseId: '', targetWarehouseId: '', remark: '', items: [] }
      this.loadData()
    },
    handleOperation(command, order) {
      this.currentOrder = order
      switch (command) {
        case 'outbound':
          this.outboundDialogVisible = true
          break
        case 'intransit':
          this.intransitDialogVisible = true
          break
        case 'confirm':
          this.confirmQuantities = {}
          order.items.forEach(item => {
            this.confirmQuantities[item.id] = item.quantity
          })
          this.confirmDialogVisible = true
          break
        case 'reject':
          this.rejectReason = ''
          this.rejectDialogVisible = true
          break
        case 'complete':
          this.completeDialogVisible = true
          break
        case 'viewConfirm':
          this.viewConfirmDialogVisible = true
          break
        case 'view':
          this.detailDialogVisible = true
          break
      }
    },
    canOperate(status) {
      return ['REQUESTED', 'OUTBOUND', 'IN_TRANSIT', 'INBOUND_CONFIRMED', 'RISK'].includes(status)
    },
    getStepIndex(status) {
      const map = {
        'REQUESTED': 0,
        'OUTBOUND': 1,
        'IN_TRANSIT': 2,
        'INBOUND_CONFIRMED': 3,
        'COMPLETED': 4,
        'REJECTED': 0,
        'RISK': 2,
        'RETURNED': 0
      }
      return map[status] ?? 0
    },
    async doOutbound() {
      try {
        await api.processTransferOutbound(this.currentOrder.id)
        this.$message.success('调拨出库成功')
        this.outboundDialogVisible = false
        this.loadData()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '出库失败')
      }
    },
    async doIntransit() {
      await api.markInTransit(this.currentOrder.id)
      this.$message.success('已标记运输中，货物正在配送')
      this.intransitDialogVisible = false
      this.loadData()
    },
    async confirmInbound() {
      try {
        await api.confirmInbound({
          transferId: this.currentOrder.id,
          receivedQuantities: this.confirmQuantities
        })
        this.$message.success('入库确认成功，可在操作菜单中查看入库详情或完成调拨')
        this.confirmDialogVisible = false
        this.loadData()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '确认失败')
      }
    },
    async rejectTransfer() {
      if (!this.rejectReason.trim()) {
        this.$message.warning('请填写拒收原因')
        return
      }
      try {
        await api.rejectTransfer({
          transferId: this.currentOrder.id,
          reason: this.rejectReason
        })
        this.$message.warning('已拒收，系统已生成退回/异常任务')
        this.rejectDialogVisible = false
        this.loadData()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '操作失败')
      }
    },
    async doComplete() {
      await api.completeTransfer(this.currentOrder.id)
      this.$message.success('🎉 调拨流程已完成！')
      this.completeDialogVisible = false
      this.loadData()
    },
    viewDetail(order) {
      this.currentOrder = order
      this.detailDialogVisible = true
    },
    getStatusType(status) {
      const map = {
        'REQUESTED': 'info',
        'OUTBOUND': 'warning',
        'IN_TRANSIT': 'primary',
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
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>
