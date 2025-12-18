<template>
  <div 
    class="product-card"
    @click="$emit('selectProduct', product)"
  >
    <div class="product-image">
      <button
        class="favorite-toggle"
        :class="{ active: isFavorite }"
        @click.stop="$emit('toggleFavorite', product)"
        :title="isFavorite ? '取消收藏' : '加入收藏'"
      >
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path
            :fill="isFavorite ? '#facc15' : 'none'"
            :stroke="isFavorite ? '#eab308' : '#fbbf24'"
            stroke-width="2"
            stroke-linecap="round"
            stroke-linejoin="round"
            d="M12 17.27L18.18 21L16.54 13.97L22 9.23999L14.81 8.62999L12 2L9.19 8.62999L2 9.23999L7.46 13.97L5.82 21L12 17.27Z"
          />
        </svg>
      </button>

      <img
        v-if="product.image"
        :src="product.image"
        :alt="product.productName"
        class="product-photo"
      />
      <div v-else class="image-placeholder">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M20 7H4C2.89543 7 2 7.89543 2 9V20C2 21.1046 2.89543 22 4 22H20C21.1046 22 22 21.1046 22 20V9C22 7.89543 21.1046 7 20 7Z" stroke="#9ca3af" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M16 21V5C16 4.46957 15.7893 3.96086 15.4142 3.58579C15.0391 3.21071 14.5304 3 14 3H10C9.46957 3 8.96086 3.21071 8.58579 3.58579C8.21071 3.96086 8 4.46957 8 5V21" stroke="#9ca3af" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>

    </div>
    
    <div class="product-content">
      <div class="product-info">
        <div class="product-header">
          <h3 class="product-name">{{ product.productName }}</h3>
          <div class="view-detail">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M1 12S5 4 12 4s11 8 11 8-4 8-11 8S1 12 1 12z" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="12" cy="12" r="3" stroke="#6b7280" stroke-width="2"/>
            </svg>
            <span>查看详情</span>
          </div>
        </div>
        <div class="product-details">
          <span class="product-sku">SKU: {{ product.sku }}</span>
          <span class="product-id">ID: {{ product.productId }}</span>
        </div>
      </div>
      
      <div class="product-stock">
        <div class="stock-info">
          <div class="stock-quantity">
            <span class="quantity-value">{{ product.quantity }}</span>
            <span class="quantity-unit">{{ product.unit }}</span>
          </div>
          <div class="stock-status">
            <span class="status-badge status-normal">
              库存正常
            </span>
          </div>
        </div>
        
        <div class="product-actions" @click.stop>
          <!-- 用户模式：只能查看 -->
          <div v-if="userRole === 'user'" class="user-only">
            <button class="view-only-btn" @click="$emit('selectProduct', product)">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M1 12S5 4 12 4s11 8 11 8-4 8-11 8S1 12 1 12z" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="12" cy="12" r="3" stroke="#6b7280" stroke-width="2"/>
              </svg>
              查看详情
            </button>
          </div>
          
          <!-- 管理员模式：可以操作 -->
          <div v-else class="admin-actions">
            <button 
              class="action-btn sales" 
              @click="$emit('openSalesModal', product)"
              title="商品售出"
              :disabled="product.quantity <= 0"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M9 11L12 14L22 4" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M21 12V19C21 20.1046 20.1046 21 19 21H5C3.89543 21 3 20.1046 3 19V5C3 3.89543 3.89543 3 5 3H16" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              售出
            </button>
            
            <button 
              class="action-btn inbound" 
              @click="$emit('openInboundModal', product)"
              title="商品入库"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M21 15V19C21 20.1046 20.1046 21 19 21H5C3.89543 21 3 20.1046 3 19V15" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <polyline points="17 8 12 3 7 8" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <line x1="12" y1="3" x2="12" y2="15" stroke="white" stroke-width="2" stroke-linecap="round"/>
              </svg>
              入库
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  product: {
    type: Object,
    required: true
  },
  lowStockThreshold: {
    type: Number,
    default: 50
  },
  userRole: {
    type: String,
    required: true
  },
  isFavorite: {
    type: Boolean,
    default: false
  }
})

defineEmits(['selectProduct', 'openSalesModal', 'openInboundModal', 'toggleFavorite'])
</script>

<style scoped>
.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid #f3f4f6;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  cursor: pointer;
  position: relative;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
  border-color: #e5e7eb;
}



.product-image {
  height: 140px;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #f3f4f6;
  position: relative;
}

.product-photo {
  max-width: 70%;
  max-height: 80%;
  object-fit: contain;
  filter: drop-shadow(0 10px 15px rgba(15, 23, 42, 0.25));
  transition: transform 0.25s ease;
}

.product-card:hover .product-photo {
  transform: translateY(-4px) scale(1.03);
}

.image-placeholder {
  color: #9ca3af;
}

.favorite-toggle {
  position: absolute;
  top: 10px;
  right: 10px;
  width: 32px;
  height: 32px;
  border-radius: 9999px;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background-color 0.15s ease;
}

.favorite-toggle:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.15);
}

.favorite-toggle.active {
  background-color: #fffbeb;
}



.product-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.product-info {
  padding: 20px 20px 12px 20px;
}

.product-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.product-name {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.4;
}

.view-detail {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #6b7280;
  font-size: 12px;
  transition: color 0.2s;
}

.product-card:hover .view-detail {
  color: #2563eb;
}

.product-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.product-sku, .product-id {
  font-size: 13px;
  color: #6b7280;
  font-family: 'Courier New', monospace;
}

.product-stock {
  padding: 12px 20px 20px 20px;
  margin-top: auto;
}

.stock-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.stock-quantity {
  display: flex;
  flex-direction: column;
}

.quantity-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
  color: #1f2937;
}

.quantity-unit {
  font-size: 13px;
  color: #6b7280;
  margin-top: 2px;
}

.status-badge {
  padding: 6px 12px;
  border-radius: 9999px;
  font-size: 12px;
  font-weight: 600;
}

.status-normal {
  background-color: #ecfdf5;
  color: #059669;
  border: 1px solid #a7f3d0;
}



.product-actions {
  display: flex;
  gap: 8px;
}

.user-only {
  width: 100%;
}

.view-only-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 40px;
  background-color: #6b7280;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.2s;
}

.view-only-btn:hover {
  background-color: #4b5563;
  box-shadow: 0 4px 12px rgba(107, 114, 128, 0.3);
}

.admin-actions {
  display: flex;
  gap: 8px;
  width: 100%;
}

.action-btn {
  flex: 1;
  height: 40px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.2s;
  color: white;
}

.action-btn:active {
  transform: scale(0.95);
}

.action-btn.sales {
  background-color: #f59e0b;
}

.action-btn.sales:hover {
  background-color: #d97706;
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.action-btn.sales:disabled {
  background-color: #d1d5db;
  cursor: not-allowed;
  opacity: 0.6;
}

.action-btn.inbound {
  background-color: #059669;
}

.action-btn.inbound:hover {
  background-color: #047857;
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.3);
}
</style>