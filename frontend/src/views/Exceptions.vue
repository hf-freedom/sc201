<template>
  <div>
    <el-table :data="tasks" style="width: 100%" border>
      <el-table-column label="类型" width="100">
        <template #default="scope">
          <el-tag :type="getTaskType(scope.row.taskType)">
            {{ getTaskText(scope.row.taskType) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.resolved ? 'info' : 'danger'">
            {{ scope.row.resolved ? '已处理' : '待处理' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="transferOrderId" label="调拨单号" width="180" />
      <el-table-column prop="reason" label="原因" />
      <el-table-column prop="sourceWarehouseId" label="源仓库" width="100" />
      <el-table-column prop="targetWarehouseId" label="目标仓库" width="100" />
      <el-table-column prop="quantity" label="数量" width="80" />
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button v-if="!scope.row.resolved" size="small" type="primary" @click="openResolveDialog(scope.row)">
            处理
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog title="处理异常任务" v-model="dialogVisible" width="400px">
      <el-form label-width="80px">
        <el-form-item label="处理方案">
          <el-input type="textarea" v-model="resolution" :rows="3" placeholder="请输入处理方案" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="resolveTask">确认处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Exceptions',
  data() {
    return {
      tasks: [],
      dialogVisible: false,
      currentTask: null,
      resolution: ''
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
      const res = await api.getExceptions()
      this.tasks = res.data.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
    },
    getTaskType(type) {
      const map = { 'SHORTAGE': 'warning', 'RETURN': 'danger', 'STALE': 'info' }
      return map[type] || 'info'
    },
    getTaskText(type) {
      const map = { 'SHORTAGE': '缺货', 'RETURN': '退回', 'STALE': '超时' }
      return map[type] || type
    },
    openResolveDialog(task) {
      this.currentTask = task
      this.resolution = ''
      this.dialogVisible = true
    },
    async resolveTask() {
      await api.resolveException({
        taskId: this.currentTask.id,
        resolution: this.resolution
      })
      this.$message.success('处理完成')
      this.dialogVisible = false
      this.loadData()
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>
