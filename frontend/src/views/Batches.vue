<template>
  <div>
    <div style="margin-bottom: 20px">
      <el-button type="primary" @click="dialogVisible = true">新增批次</el-button>
    </div>
    <el-table :data="batches" style="width: 100%" border>
      <el-table-column prop="id" label="ID" width="120" />
      <el-table-column prop="batchNo" label="批次号" width="150" />
      <el-table-column prop="productId" label="商品ID" width="120" />
      <el-table-column label="商品名称">
        <template #default="scope">
          {{ getProductName(scope.row.productId) }}
        </template>
      </el-table-column>
      <el-table-column prop="supplier" label="供应商" />
      <el-table-column prop="productionDate" label="生产日期" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.productionDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="expiryDate" label="有效期" width="180">
        <template #default="scope">
          {{ formatDate(scope.row.expiryDate) }}
        </template>
      </el-table-column>
    </el-table>
    
    <el-dialog title="新增批次" v-model="dialogVisible" width="450px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="批次号">
          <el-input v-model="form.batchNo" />
        </el-form-item>
        <el-form-item label="商品">
          <el-select v-model="form.productId" style="width: 100%">
            <el-option v-for="p in products" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="form.supplier" />
        </el-form-item>
        <el-form-item label="生产日期">
          <el-date-picker v-model="form.productionDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker v-model="form.expiryDate" type="date" placeholder="选择日期" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBatch">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import api from '../api'

export default {
  name: 'Batches',
  data() {
    return {
      batches: [],
      products: [],
      dialogVisible: false,
      form: { batchNo: '', productId: '', supplier: '', productionDate: null, expiryDate: null }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const [b, p] = await Promise.all([api.getBatches(), api.getProducts()])
      this.batches = b.data
      this.products = p.data
    },
    getProductName(productId) {
      const p = this.products.find(x => x.id === productId)
      return p ? p.name : productId
    },
    async saveBatch() {
      const data = { ...this.form }
      if (data.productionDate) data.productionDate = new Date(data.productionDate).toISOString()
      if (data.expiryDate) data.expiryDate = new Date(data.expiryDate).toISOString()
      await api.createBatch(data)
      this.dialogVisible = false
      this.form = { batchNo: '', productId: '', supplier: '', productionDate: null, expiryDate: null }
      this.loadData()
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleDateString()
    }
  }
}
</script>
