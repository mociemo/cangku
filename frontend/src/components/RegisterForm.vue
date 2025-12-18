<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <div class="logo">
          <svg width="40" height="40" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M20 7H4C2.89543 7 2 7.89543 2 9V19C2 20.1046 2.89543 21 4 21H20C21.1046 21 22 20.1046 22 19V9C22 7.89543 21.1046 7 20 7Z" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M16 21V5C16 4.46957 15.7893 3.96086 15.4142 3.58579C15.0391 3.21071 14.5304 3 14 3H10C9.46957 3 8.96086 3.21071 8.58579 3.58579C8.21071 3.96086 8 4.46957 8 5V21" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          <h2>用户注册</h2>
        </div>
        <p class="register-subtitle">创建账户查看店铺信息</p>
      </div>
      
      <form @submit.prevent="handleRegister" class="register-form">
        <div v-if="registerError" class="error-message">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="12" cy="12" r="10" stroke="#b91c1c" stroke-width="2"/>
            <line x1="12" y1="8" x2="12" y2="12" stroke="#b91c1c" stroke-width="2" stroke-linecap="round"/>
            <line x1="12" y1="16" x2="12.01" y2="16" stroke="#b91c1c" stroke-width="2" stroke-linecap="round"/>
          </svg>
          {{ registerError }}
        </div>
        
        <div v-if="registerSuccess" class="success-message">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M9 11L12 14L22 4" stroke="#059669" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M21 12V19C21 20.1046 20.1046 21 19 21H5C3.89543 21 3 20.1046 3 19V5C3 3.89543 3.89543 3 5 3H16" stroke="#059669" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          注册成功！请登录
        </div>
        
        <div class="form-group">
          <div class="input-with-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="12" cy="7" r="4" stroke="#6b7280" stroke-width="2"/>
            </svg>
            <input 
              v-model="registerForm.username" 
              type="text" 
              placeholder="用户名" 
              class="form-input"
              required
              minlength="3"
            />
          </div>
        </div>
        
        <div class="form-group">
          <div class="input-with-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" stroke="#6b7280" stroke-width="2"/>
              <polyline points="22,6 12,13 2,6" stroke="#6b7280" stroke-width="2"/>
            </svg>
            <input 
              v-model="registerForm.email" 
              type="email" 
              placeholder="邮箱地址" 
              class="form-input"
              required
            />
          </div>
        </div>
        
        <div class="form-group">
          <div class="input-with-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="#6b7280" stroke-width="2"/>
              <circle cx="12" cy="16" r="1" fill="#6b7280"/>
              <path d="M7 11V7C7 5.67392 7.52678 4.40215 8.46447 3.46447C9.40215 2.52678 10.6739 2 12 2C13.3261 2 14.5979 2.52678 15.5355 3.46447C16.4732 4.40215 17 5.67392 17 7V11" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <input 
              v-model="registerForm.password" 
              type="password" 
              placeholder="密码" 
              class="form-input"
              required
              minlength="6"
            />
          </div>
        </div>
        
        <div class="form-group">
          <div class="input-with-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2" stroke="#6b7280" stroke-width="2"/>
              <circle cx="12" cy="16" r="1" fill="#6b7280"/>
              <path d="M7 11V7C7 5.67392 7.52678 4.40215 8.46447 3.46447C9.40215 2.52678 10.6739 2 12 2C13.3261 2 14.5979 2.52678 15.5355 3.46447C16.4732 4.40215 17 5.67392 17 7V11" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
            <input 
              v-model="registerForm.confirmPassword" 
              type="password" 
              placeholder="确认密码" 
              class="form-input"
              required
              minlength="6"
            />
          </div>
        </div>
        
        <button type="submit" class="register-button" :disabled="isRegistering">
          <span v-if="isRegistering">注册中...</span>
          <span v-else>注册账户</span>
          <svg v-if="!isRegistering" width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M16 21V5C16 4.46957 15.7893 3.96086 15.4142 3.58579C15.0391 3.21071 14.5304 3 14 3H10C9.46957 3 8.96086 3.21071 8.58579 3.58579C8.21071 3.96086 8 4.46957 8 5V21" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M12 11V15" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <path d="M10 13H14" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        
        <div class="login-link">
          <span>已有账户？</span>
          <a href="#" @click.prevent="$emit('switchToLogin')" class="link">立即登录</a>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const emit = defineEmits(['switchToLogin', 'registerSuccess'])

const registerForm = ref({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const registerError = ref('')
const registerSuccess = ref(false)
const isRegistering = ref(false)

async function handleRegister() {
  registerError.value = ''
  registerSuccess.value = false
  
  // 验证密码
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    registerError.value = '两次输入的密码不一致'
    return
  }
  
  if (registerForm.value.password.length < 6) {
    registerError.value = '密码长度至少为6位'
    return
  }
  
  isRegistering.value = true
  
  try {
    // 模拟注册API调用
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 模拟用户数据存储（实际应该调用后端API）
    const users = JSON.parse(localStorage.getItem('users') || '[]')
    
    // 检查用户名是否已存在
    if (users.some(user => user.username === registerForm.value.username)) {
      registerError.value = '用户名已存在'
      return
    }
    
    // 添加新用户（默认为user角色）
    users.push({
      username: registerForm.value.username,
      email: registerForm.value.email,
      password: registerForm.value.password, // 实际应用中应该加密存储
      role: 'user',
      createdAt: new Date().toISOString()
    })
    
    localStorage.setItem('users', JSON.stringify(users))
    
    registerSuccess.value = true
    setTimeout(() => {
      emit('registerSuccess', {
        username: registerForm.value.username,
        password: registerForm.value.password
      })
    }, 1500)
    
  } catch (e) {
    registerError.value = '注册失败，请重试'
  } finally {
    isRegistering.value = false
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
}

.register-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.register-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.register-header {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  padding: 40px 30px;
  text-align: center;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  gap: 12px;
}

.logo h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
}

.register-subtitle {
  margin: 0;
  opacity: 0.9;
  font-size: 16px;
  font-weight: 400;
}

.register-form {
  padding: 32px;
}

.success-message {
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: #f0fdf4;
  color: #059669;
  padding: 14px 16px;
  border-radius: 8px;
  margin-bottom: 24px;
  font-size: 14px;
  border: 1px solid #a7f3d0;
}

.error-message {
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: #fef2f2;
  color: #b91c1c;
  padding: 14px 16px;
  border-radius: 8px;
  margin-bottom: 24px;
  font-size: 14px;
  border: 1px solid #fecaca;
}

.form-group {
  margin-bottom: 20px;
}

.input-with-icon {
  position: relative;
}

.input-with-icon svg {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  color: #6b7280;
  z-index: 1;
}

.form-input {
  width: 100%;
  padding: 14px 16px 14px 46px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 15px;
  transition: border-color 0.2s, box-shadow 0.2s;
  box-sizing: border-box;
  background-color: #ffffff;
}

.form-input:focus {
  outline: none;
  border-color: #10b981;
  box-shadow: 0 0 0 3px rgba(16, 185, 129, 0.1);
}

.register-button {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  border: none;
  border-radius: 8px;
  padding: 16px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s, transform 0.2s, box-shadow 0.2s;
  margin-bottom: 20px;
}

.register-button:hover:not(:disabled) {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(16, 185, 129, 0.25);
}

.register-button:active {
  transform: translateY(0);
}

.register-button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.login-link {
  text-align: center;
  color: #6b7280;
  font-size: 14px;
}

.link {
  color: #10b981;
  text-decoration: none;
  font-weight: 600;
  margin-left: 4px;
}

.link:hover {
  text-decoration: underline;
}
</style>