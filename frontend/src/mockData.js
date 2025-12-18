// 模拟数据服务
export const mockStores = [
  {
    id: 1,
    name: '北京朝阳店',
    address: '北京市朝阳区建国路88号',
    phone: '010-12345678',
    manager: '张经理'
  },
  {
    id: 2,
    name: '上海徐汇店',
    address: '上海市徐汇区淮海中路1号',
    phone: '021-87654321',
    manager: '李经理'
  },
  {
    id: 3,
    name: '广州天河店',
    address: '广州市天河区天河路123号',
    phone: '020-11223344',
    manager: '王经理'
  },
  {
    id: 4,
    name: '深圳南山店',
    address: '深圳市南山区科技园路456号',
    phone: '0755-55667788',
    manager: '陈经理'
  }
]

// 基础库存（与你提供的 9 个货物和图片一一对应）
const baseInventory = [
  { productId: 1, productName: '可乐', sku: 'COLA', quantity: 120, unit: '瓶', category: '饮料', image: '/cola.png' },
  { productId: 2, productName: '水', sku: 'WATER', quantity: 200, unit: '瓶', category: '饮料', image: '/water.png' },
  { productId: 3, productName: '凉鞋', sku: 'FOOT001', quantity: 60, unit: '双', category: '鞋履', image: '/foothold.png' },
  { productId: 4, productName: '鞋子', sku: 'SHOE001', quantity: 80, unit: '双', category: '鞋履', image: '/shoes.png' },
  { productId: 5, productName: '袜子', sku: 'SOCK001', quantity: 150, unit: '双', category: '服饰', image: '/socks.png' },
  { productId: 6, productName: '帽子', sku: 'HAT001', quantity: 90, unit: '顶', category: '服饰', image: '/hat.png' },
  { productId: 7, productName: '外套', sku: 'COAT001', quantity: 40, unit: '件', category: '服饰', image: '/sweater.png' },
  { productId: 8, productName: '裙子', sku: 'SKIRT001', quantity: 55, unit: '件', category: '服饰', image: '/skirt.png' },
  { productId: 9, productName: '玩偶', sku: 'DOLL001', quantity: 35, unit: '个', category: '玩具', image: '/model.png' }
]

// 不同门店复用同一套 9 个货物，数量略有调整
export const mockInventory = {
  1: baseInventory,
  2: baseInventory.map(item => ({ ...item, quantity: Math.round(item.quantity * 0.8) })),
  3: baseInventory.map(item => ({ ...item, quantity: Math.round(item.quantity * 1.2) })),
  4: baseInventory.map(item => ({ ...item, quantity: Math.round(item.quantity * 0.9) }))
}

// 模拟API响应延迟
const delay = (ms = 500) => new Promise(resolve => setTimeout(resolve, ms))

// 模拟API服务
export const mockApi = {
  async login(username, password) {
    await delay(800)
    // 模拟登录验证
    if (username === 'admin' && password === 'admin123') {
      return {
        data: { username: 'admin', role: 'admin' }
      }
    } else if (username === 'user' && password === 'user123') {
      return {
        data: { username: 'user', role: 'user' }
      }
    } else if (username === 'guest' && password === 'guest123') {
      return {
        data: { username: 'guest', role: 'user' }
      }
    } else {
      // 检查本地注册用户
      const users = JSON.parse(localStorage.getItem('users') || '[]')
      const user = users.find(u => u.username === username && u.password === password)
      if (user) {
        return {
          data: { username: user.username, role: user.role }
        }
      }
      throw new Error('用户名或密码错误')
    }
  },

  async fetchStores() {
    await delay(600)
    return {
      data: mockStores
    }
  },

  async fetchInventory(storeId) {
    await delay(400)
    const inventory = mockInventory[storeId] || []
    return {
      data: inventory
    }
  },

  async adjustInventory(storeId, productId, delta) {
    await delay(300)
    
    // 更新模拟数据
    if (mockInventory[storeId]) {
      const item = mockInventory[storeId].find(item => item.productId === productId)
      if (item) {
        item.quantity = Math.max(0, item.quantity + delta)
      }
    }
    
    return {
      data: { success: true, newQuantity: item?.quantity || 0 }
    }
  }
}