import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '../views/Dashboard.vue'
import Warehouses from '../views/Warehouses.vue'
import Products from '../views/Products.vue'
import Batches from '../views/Batches.vue'
import Inventory from '../views/Inventory.vue'
import Inbound from '../views/Inbound.vue'
import Outbound from '../views/Outbound.vue'
import Transfer from '../views/Transfer.vue'
import Alerts from '../views/Alerts.vue'
import Exceptions from '../views/Exceptions.vue'

const routes = [
  { path: '/', component: Dashboard },
  { path: '/warehouses', component: Warehouses },
  { path: '/products', component: Products },
  { path: '/batches', component: Batches },
  { path: '/inventory', component: Inventory },
  { path: '/inbound', component: Inbound },
  { path: '/outbound', component: Outbound },
  { path: '/transfer', component: Transfer },
  { path: '/alerts', component: Alerts },
  { path: '/exceptions', component: Exceptions }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
