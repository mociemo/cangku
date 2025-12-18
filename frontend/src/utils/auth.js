// 权限管理工具
export const PERMISSIONS = {
  ADMIN: 'admin',
  USER: 'user'
}

export const ROLE_PERMISSIONS = {
  [PERMISSIONS.ADMIN]: [
    'view_inventory',
    'view_stores', 
    'manage_inventory',
    'create_inbound',
    'create_sales',
    'adjust_stock'
  ],
  [PERMISSIONS.USER]: [
    'view_inventory',
    'view_stores'
  ]
}

/**
 * 检查用户是否有指定权限
 * @param {string} userRole - 用户角色
 * @param {string} permission - 权限名称
 * @returns {boolean} 是否有权限
 */
export function hasPermission(userRole, permission) {
  const permissions = ROLE_PERMISSIONS[userRole] || []
  return permissions.includes(permission)
}

/**
 * 检查用户是否为管理员
 * @param {string} userRole - 用户角色
 * @returns {boolean} 是否为管理员
 */
export function isAdmin(userRole) {
  return userRole === PERMISSIONS.ADMIN
}

/**
 * 检查用户是否为普通用户
 * @param {string} userRole - 用户角色
 * @returns {boolean} 是否为普通用户
 */
export function isUser(userRole) {
  return userRole === PERMISSIONS.USER
}

/**
 * 根据用户名获取角色（临时解决方案，实际应该从后端获取）
 * @param {string} username - 用户名
 * @returns {string} 用户角色
 */
export function getRoleFromUsername(username) {
  // 管理员用户名列表
  const adminUsernames = ['admin', 'administrator', 'root']
  
  if (adminUsernames.includes(username.toLowerCase())) {
    return PERMISSIONS.ADMIN
  }
  
  // 检查本地存储的用户数据
  const users = JSON.parse(localStorage.getItem('users') || '[]')
  const user = users.find(u => u.username === username)
  
  return user?.role || PERMISSIONS.USER
}

/**
 * 验证用户登录信息
 * @param {string} username - 用户名
 * @param {string} password - 密码
 * @returns {Object|null} 用户信息或null
 */
export function validateUser(username, password) {
  // 检查本地存储的用户
  const users = JSON.parse(localStorage.getItem('users') || '[]')
  const user = users.find(u => 
    u.username === username && u.password === password
  )
  
  if (user) {
    return {
      username: user.username,
      role: user.role
    }
  }
  
  // 内置管理员账户
  if (username === 'admin' && password === 'admin123') {
    return {
      username: 'admin',
      role: PERMISSIONS.ADMIN
    }
  }
  
  return null
}

/**
 * 获取角色的显示名称
 * @param {string} role - 角色代码
 * @returns {string} 角色显示名称
 */
export function getRoleDisplayName(role) {
  const roleNames = {
    [PERMISSIONS.ADMIN]: '管理员',
    [PERMISSIONS.USER]: '普通用户'
  }
  
  return roleNames[role] || '未知角色'
}

/**
 * 初始化默认管理员账户
 */
export function initDefaultAdmin() {
  const users = JSON.parse(localStorage.getItem('users') || '[]')
  
  // 如果没有管理员账户，创建默认管理员
  if (!users.some(u => u.role === PERMISSIONS.ADMIN)) {
    const defaultAdmin = {
      username: 'admin',
      email: 'admin@warehouse.com',
      password: 'admin123',
      role: PERMISSIONS.ADMIN,
      createdAt: new Date().toISOString()
    }
    
    users.push(defaultAdmin)
    localStorage.setItem('users', JSON.stringify(users))
  }
}