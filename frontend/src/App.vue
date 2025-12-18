<script setup>
import { ref, computed, onMounted } from 'vue'
import LoginForm from './components/LoginForm.vue'
import RegisterForm from './components/RegisterForm.vue'
import Navbar from './components/Navbar.vue'
import StoreList from './components/StoreList.vue'
import InventoryGrid from './components/InventoryGrid.vue'
import ProductDetailModal from './components/ProductDetailModal.vue'
import InboundModal from './components/InboundModal.vue'
import SalesModal from './components/SalesModal.vue'
import { validateUser, getRoleFromUsername } from './utils/auth.js'
import { fetchStores, fetchInventory, adjustInventory } from './api.js'
import { initDefaultAdmin } from './utils/auth.js'

// 应用状态
const currentUser = ref(null)
const userRole = ref('')
const selectedStore = ref(null)
const stores = ref([])
const inventory = ref([])
const selectedProduct = ref(null)

// 收藏商品（按当前登录用户）
const favoriteIds = ref([])

// 界面状态
const showLogin = ref(true)
const showRegister = ref(false)
const showProductDetail = ref(false)
const showInboundModal = ref(false)
const showSalesModal = ref(false)

// 筛选条件
const filters = ref({
  keyword: '',
  minQty: '',
  maxQty: '',
  favoritesOnly: false
})

// 低库存阈值
const lowStockThreshold = ref(50)

// 表单数据（由弹窗提交时填充）
const inboundForm = ref({
  productId: '',
  productName: '',
  sku: '',
  quantity: 0,
  unit: '件'
})

const salesForm = ref({
  productId: '',
  productName: '',
  quantity: 0
})

// 计算属性
const selectedProductDetail = computed(() => {
  if (!selectedProduct.value) return null
  return inventory.value.find(item => item.productId === selectedProduct.value?.productId)
})

// 方法
async function handleLoginSuccess(response) {
  try {
    const user = response.data
    currentUser.value = user
    userRole.value = user.role
    localStorage.setItem('currentUser', JSON.stringify(user))
    // 加载该用户的收藏
    loadFavoritesForUser(user.username)
    showLogin.value = false
    await loadStores()
    // 自动选择第一个门店
    if (stores.value.length > 0) {
      await selectStore(stores.value[0])
    }
    return true
  } catch (e) {
    console.error('Login error:', e)
    return false
  }
}

function handleLogout() {
  localStorage.removeItem('currentUser')
  favoriteIds.value = []
  currentUser.value = null
  userRole.value = ''
  selectedStore.value = null
  inventory.value = []
  selectedProduct.value = null
  showProductDetail.value = false
  showInboundModal.value = false
  showSalesModal.value = false
  filters.value = { keyword: '', minQty: '', maxQty: '', favoritesOnly: false }
  showLogin.value = true
}

function showRegisterForm() {
  showLogin.value = false
  showRegister.value = true
}

function showLoginForm() {
  showRegister.value = false
  showLogin.value = true
}

async function handleRegistration(userData) {
  try {
    // 模拟登录API调用
    const response = { data: { username: userData.username, role: userData.role || 'user' } }
    const success = await handleLoginSuccess(response)
    if (success) {
      showRegister.value = false
    }
    return success
  } catch (e) {
    console.error('Registration login error:', e)
    return false
  }
}

async function loadStores() {
  try {
    const res = await fetchStores()
    stores.value = res.data
  } catch (e) {
    console.error('Failed to load stores:', e)
    // 如果API调用失败，使用模拟数据
    stores.value = [
      { id: 1, name: '北京朝阳店', address: '北京市朝阳区建国路88号' },
      { id: 2, name: '上海徐汇店', address: '上海市徐汇区淮海中路1号' },
      { id: 3, name: '广州天河店', address: '广州市天河区天河路123号' }
    ]
  }
}

async function selectStore(store) {
  selectedStore.value = store
  filters.value = { keyword: '', minQty: '', maxQty: '', favoritesOnly: false }
  try {
    const res = await fetchInventory(store.id)
    inventory.value = res.data
  } catch (e) {
    console.error('Failed to load inventory:', e)
    // 如果API调用失败，使用模拟数据（与 pic 目录中的 9 个货物对应）
    inventory.value = [
      { productId: 1, productName: '可乐', sku: 'COLA', quantity: 120, unit: '瓶', image: '/cola.png' },
      { productId: 2, productName: '水', sku: 'WATER', quantity: 200, unit: '瓶', image: '/water.png' },
      { productId: 3, productName: '凉鞋', sku: 'FOOT001', quantity: 60, unit: '双', image: '/foothold.png' },
      { productId: 4, productName: '鞋子', sku: 'SHOE001', quantity: 80, unit: '双', image: '/shoes.png' },
      { productId: 5, productName: '袜子', sku: 'SOCK001', quantity: 150, unit: '双', image: '/socks.png' },
      { productId: 6, productName: '帽子', sku: 'HAT001', quantity: 90, unit: '顶', image: '/hat.png' },
      { productId: 7, productName: '外套', sku: 'COAT001', quantity: 40, unit: '件', image: '/sweater.png' },
      { productId: 8, productName: '裙子', sku: 'SKIRT001', quantity: 55, unit: '件', image: '/skirt.png' },
      { productId: 9, productName: '玩偶', sku: 'DOLL001', quantity: 35, unit: '个', image: '/model.png' }
    ]
  }
}

function selectProduct(product) {
  selectedProduct.value = product
  showProductDetail.value = true
}

function closeProductDetail() {
  selectedProduct.value = null
  showProductDetail.value = false
}

// 收藏相关
function loadFavoritesForUser(username) {
  if (!username) {
    favoriteIds.value = []
    return
  }
  const key = `favorites_${username}`
  try {
    const saved = JSON.parse(localStorage.getItem(key) || '[]')
    if (Array.isArray(saved)) {
      favoriteIds.value = saved
    } else {
      favoriteIds.value = []
    }
  } catch {
    favoriteIds.value = []
  }
}

function persistFavorites() {
  if (!currentUser.value?.username) return
  const key = `favorites_${currentUser.value.username}`
  localStorage.setItem(key, JSON.stringify(favoriteIds.value))
}

function toggleFavorite(product) {
  if (!product) return
  const id = product.productId
  const index = favoriteIds.value.indexOf(id)
  if (index === -1) {
    favoriteIds.value = [...favoriteIds.value, id]
  } else {
    favoriteIds.value = favoriteIds.value.filter(pid => pid !== id)
  }
  persistFavorites()
}

async function changeInventory(item, delta) {
  if (!selectedStore.value) return
  try {
    await adjustInventory(selectedStore.value.id, item.productId, delta)
    // 重新加载库存数据
    await selectStore(selectedStore.value)
  } catch (e) {
    console.error('调整库存失败:', e)
    // 如果API调用失败，直接修改本地数据
    const itemIndex = inventory.value.findIndex(inv => inv.productId === item.productId)
    if (itemIndex !== -1) {
      inventory.value[itemIndex].quantity += delta
    }
  }
}

function adjustInventoryFromDetail(delta) {
  if (selectedProductDetail.value) {
    changeInventory(selectedProductDetail.value, delta)
  }
}

function openInboundModal(product = null) {
  showInboundModal.value = true
}

// 从入库弹窗接收表单并提交
function handleInboundSubmit(form) {
  inboundForm.value = { ...form }
  handleInbound()
}

async function handleInbound() {
  if (!selectedStore.value) return
  
  try {
    await adjustInventory(selectedStore.value.id, inboundForm.value.productId, inboundForm.value.quantity)
    await selectStore(selectedStore.value)
    showInboundModal.value = false
    alert('商品入库成功！')
  } catch (e) {
    console.error('入库失败:', e)
    // 如果API调用失败，直接修改本地数据
    const itemIndex = inventory.value.findIndex(inv => inv.productId === inboundForm.value.productId)
    if (itemIndex !== -1) {
      inventory.value[itemIndex].quantity += inboundForm.value.quantity
    }
    showInboundModal.value = false
    alert('商品入库成功！')
  }
}

function openSalesModal(product) {
  // 记录当前选中的商品，供售出弹窗显示
  selectedProduct.value = product
  salesForm.value = {
    productId: product.productId,
    productName: product.productName,
    quantity: Math.min(10, product.quantity)
  }
  showSalesModal.value = true
}

// 从售出弹窗接收表单并提交
function handleSalesSubmit(form) {
  salesForm.value = { ...form }
  handleSales()
}

async function handleSales() {
  if (!selectedStore.value) return
  
  try {
    await adjustInventory(selectedStore.value.id, salesForm.value.productId, -salesForm.value.quantity)
    await selectStore(selectedStore.value)
    showSalesModal.value = false
    alert('商品售出成功！')
  } catch (e) {
    console.error('售出失败:', e)
    // 如果API调用失败，直接修改本地数据
    const itemIndex = inventory.value.findIndex(inv => inv.productId === salesForm.value.productId)
    if (itemIndex !== -1) {
      inventory.value[itemIndex].quantity -= salesForm.value.quantity
    }
    showSalesModal.value = false
    alert('商品售出成功！')
  }
}

// 生命周期
onMounted(async () => {
  // 初始化默认管理员账户
  initDefaultAdmin()
  // 取消自动登录，始终从登录页进入
  localStorage.removeItem('currentUser')
})
</script>

<template>
  <div>
    <!-- 未登录：登录/注册页面 -->
    <div v-if="!currentUser" class="auth-container">
      <!-- 登录表单 -->
      <LoginForm 
        v-if="showLogin"
        @loginSuccess="handleLoginSuccess"
        @switchToRegister="showRegisterForm"
      />
      
      <!-- 注册表单 -->
      <RegisterForm 
        v-if="showRegister"
        @registerSuccess="handleRegistration"
        @switchToLogin="showLoginForm"
      />
    </div>

    <!-- 登录后：主应用 -->
    <div v-else>
      <!-- 导航栏 -->
      <Navbar 
        :user="currentUser"
        :user-role="userRole"
        @logout="handleLogout"
      />

      <div class="app-container">
        <div class="layout">
          <!-- 左侧：门店列表 -->
          <div class="layout-left">
            <StoreList 
              :stores="stores"
              :selected-store="selectedStore"
              @select-store="selectStore"
              @refresh-stores="loadStores"
            />
          </div>

          <!-- 右侧：库存管理 -->
          <div class="layout-right">
            <div v-if="!selectedStore" class="empty-state">
              <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M21 10C21 17 12 23 12 23C12 23 3 17 3 10C3 7.61305 3.94821 5.32387 5.63604 3.63604C7.32387 1.94821 9.61305 1 12 1C14.3869 1 16.6761 1.94821 18.3639 3.63604C20.0518 5.32387 21 7.61305 21 10Z" stroke="#d1d5db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="12" cy="10" r="3" stroke="#d1d5db" stroke-width="2"/>
              </svg>
              <h3>请选择一个门店</h3>
              <p>选择左侧门店列表中的门店以查看库存信息</p>
            </div>
            <InventoryGrid
              v-else
              :selected-store="selectedStore"
              :inventory="inventory"
              :low-stock-threshold="lowStockThreshold"
              :filters="filters"
              :user-role="userRole"
              :favorite-ids="favoriteIds"
              @select-product="selectProduct"
              @change-inventory="changeInventory"
              @open-inbound-modal="openInboundModal"
              @open-sales-modal="openSalesModal"
              @update:filters="filters = $event"
              @toggle-favorite="toggleFavorite"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 商品详情弹窗 -->
    <ProductDetailModal
      v-if="showProductDetail && selectedProductDetail"
      :product="selectedProductDetail"
      :selected-store="selectedStore"
      :low-stock-threshold="lowStockThreshold"
      :user-role="userRole"
      :is-favorite="favoriteIds.includes(selectedProductDetail.productId)"
      @close="closeProductDetail"
      @adjust-inventory="adjustInventoryFromDetail"
      @toggle-favorite="toggleFavorite"
    />

    <!-- 入库弹窗 -->
    <InboundModal
      v-if="showInboundModal"
      :product="selectedProductDetail || selectedProduct"
      @submit="handleInboundSubmit"
      @close="showInboundModal = false"
    />

    <!-- 售出弹窗 -->
    <SalesModal
      v-if="showSalesModal && selectedProduct"
      :product="selectedProduct"
      @submit="handleSalesSubmit"
      @close="showSalesModal = false"
    />
  </div>
</template>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}
</style>

