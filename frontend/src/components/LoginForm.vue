<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <img src="/logo.png" alt="仓库管理系统 Logo" class="logo-img" />
          <h2>仓库管理系统</h2>
        </div>
        <p class="login-subtitle">请登录以继续</p>
      </div>
      
      <form @submit.prevent="handleLogin" class="login-form">
        <div v-if="loginError" class="error-message">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <circle cx="12" cy="12" r="10" stroke="#b91c1c" stroke-width="2"/>
            <line x1="12" y1="8" x2="12" y2="12" stroke="#b91c1c" stroke-width="2" stroke-linecap="round"/>
            <line x1="12" y1="16" x2="12.01" y2="16" stroke="#b91c1c" stroke-width="2" stroke-linecap="round"/>
          </svg>
          {{ loginError }}
        </div>
        
        <div class="form-group">
          <div class="input-with-icon">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M20 21V19C20 17.9391 19.5786 16.9217 18.8284 16.1716C18.0783 15.4214 17.0609 15 16 15H8C6.93913 15 5.92172 15.4214 5.17157 16.1716C4.42143 16.9217 4 17.9391 4 19V21" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="12" cy="7" r="4" stroke="#6b7280" stroke-width="2"/>
            </svg>
            <input 
              v-model="loginForm.username" 
              type="text" 
              placeholder="用户名" 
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
              v-model="loginForm.password" 
              type="password" 
              placeholder="密码" 
              class="form-input"
              required
            />
          </div>
        </div>
        
        <button type="submit" class="login-button" :disabled="isLogging">
          <span v-if="isLogging">登录中...</span>
          <span v-else>登录</span>
          <svg v-if="!isLogging" width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <line x1="5" y1="12" x2="19" y2="12" stroke="white" stroke-width="2" stroke-linecap="round"/>
            <polyline points="12 5 19 12 12 19" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </button>
        
        <div class="register-link">
          <span>还没有账户？</span>
          <a href="#" @click.prevent="$emit('switchToRegister')" class="link">立即注册</a>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { login } from '../api'

const emit = defineEmits(['switchToRegister', 'loginSuccess'])

const loginForm = ref({ username: 'admin', password: 'admin123' })
const loginError = ref('')
const isLogging = ref(false)

async function handleLogin() {
  loginError.value = ''
  isLogging.value = true
  
  try {
    // 检查本地存储的用户
    const users = JSON.parse(localStorage.getItem('users') || '[]')
    const localUser = users.find(u => 
      u.username === loginForm.value.username && 
      u.password === loginForm.value.password
    )
    
    if (localUser) {
      // 本地用户登录成功
      emit('loginSuccess', {
        data: {
          username: localUser.username,
          role: localUser.role
        }
      })
      return
    }
    
    // 尝试后端登录（保留原有的admin登录）
    const res = await login(loginForm.value.username, loginForm.value.password)
    emit('loginSuccess', res)
    
  } catch (e) {
    loginError.value = '登录失败：用户名或密码错误'
  } finally {
    isLogging.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.login-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.15);
}

.login-header {
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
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

.logo-img {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  object-fit: cover;
  box-shadow: 0 4px 10px rgba(15, 23, 42, 0.45);
}

.logo h2 {
  margin: 0;
  font-size: 26px;
  font-weight: 700;
}

.login-subtitle {
  margin: 0;
  opacity: 0.9;
  font-size: 16px;
  font-weight: 400;
}

.login-form {
  padding: 32px;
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
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.login-button {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #2563eb 0%, #1e40af 100%);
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

.login-button:hover:not(:disabled) {
  background: linear-gradient(135deg, #1d4ed8 0%, #1e3a8a 100%);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(37, 99, 235, 0.25);
}

.login-button:active {
  transform: translateY(0);
}

.login-button:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.register-link {
  text-align: center;
  color: #6b7280;
  font-size: 14px;
}

.link {
  color: #2563eb;
  text-decoration: none;
  font-weight: 600;
  margin-left: 4px;
}

.link:hover {
  text-decoration: underline;
}
</style>