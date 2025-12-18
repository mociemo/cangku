<template>
  <div class="modal-overlay" @click="$emit('close')">
    <div class="modal-content" @click.stop>
      <div class="modal-header">
        <div class="header-left">
        <h2>商品详细信息</h2>
          <button
            class="favorite-toggle"
            :class="{ active: isFavorite }"
            @click="$emit('toggle-favorite', product)"
            :title="isFavorite ? '取消收藏' : '加入收藏'"
          >
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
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
        </div>
        <button class="modal-close" @click="$emit('close')">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <line x1="18" y1="6" x2="6" y2="18" stroke="#6b7280" stroke-width="2" stroke-linecap="round"/>
            <line x1="6" y1="6" x2="18" y2="18" stroke="#6b7280" stroke-width="2" stroke-linecap="round"/>
          </svg>
        </button>
      </div>
      
      <div class="modal-body">
        <div class="product-detail-card">
          <div class="product-detail-image">
            <img
              v-if="product.image"
              :src="product.image"
              :alt="product.productName"
              class="detail-photo"
            />
            <div v-else class="image-placeholder">
              <svg width="80" height="80" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M20 7H4C2.89543 7 2 7.89543 2 9V20C2 21.1046 2.89543 22 4 22H20C21.1046 22 22 21.1046 22 20V9C22 7.89543 21.1046 7 20 7Z" stroke="#9ca3af" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <path d="M16 21V5C16 4.46957 15.7893 3.96086 15.4142 3.58579C15.0391 3.21071 14.5304 3 14 3H10C9.46957 3 8.96086 3.21071 8.58579 3.58579C8.21071 3.96086 8 4.46957 8 5V21" stroke="#9ca3af" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
          </div>
          
          <div class="product-detail-info">
            <div class="detail-header">
              <h3>{{ product.productName }}</h3>
              <div 
                class="stock-badge"
                :class="product.quantity < lowStockThreshold ? 'low' : 'normal'"
              >
                {{ product.quantity < lowStockThreshold ? '库存紧张' : '库存正常' }}
              </div>
            </div>
            
            <div class="detail-grid">
              <div class="detail-item">
                <label>商品ID</label>
                <span>{{ product.productId }}</span>
              </div>
              <div class="detail-item">
                <label>SKU</label>
                <span>{{ product.sku }}</span>
              </div>
              <div class="detail-item">
                <label>当前库存</label>
                <span class="stock-value">{{ product.quantity }} {{ product.unit }}</span>
              </div>
              <div class="detail-item">
                <label>库存状态</label>
                <span>{{ product.quantity < lowStockThreshold ? '需要补货' : '库存充足' }}</span>
              </div>
              <div class="detail-item">
                <label>所属门店</label>
                <span>{{ selectedStore?.name }}</span>
              </div>
              <div class="detail-item">
                <label>低库存阈值</label>
                <span>&lt; {{ lowStockThreshold }} {{ product.unit }}</span>
              </div>
            </div>
            
            <div class="stock-analysis" v-if="product.quantity < lowStockThreshold">
              <div class="analysis-header">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                  <path d="M10.29 3.86L1.82 18C1.64536 18.3024 1.55296 18.6463 1.55194 18.9964C1.55091 19.3465 1.64131 19.6909 1.81418 19.9943C1.98705 20.2978 2.23606 20.5498 2.53754 20.7264C2.83902 20.9029 3.18231 20.9977 3.5324 21H20.4676C20.8177 20.9977 21.161 20.9029 21.4625 20.7264C21.7639 20.5498 22.0129 20.2978 22.1858 19.9943C22.3587 19.6909 22.4491 19.3465 22.4481 18.9964C22.447 18.6463 22.3546 18.3024 22.18 18L13.71 3.86C13.5314 3.56611 13.2809 3.32312 12.9818 3.15383C12.6827 2.98454 12.3443 2.89459 12 2.89459C11.6557 2.89459 11.3173 2.98454 11.0182 3.15383C10.7191 3.32312 10.4686 3.56611 10.29 3.86Z" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                  <line x1="12" y1="9" x2="12" y2="13" stroke="#ef4444" stroke-width="2" stroke-linecap="round"/>
                  <line x1="12" y1="17" x2="12.01" y2="17" stroke="#ef4444" stroke-width="2" stroke-linecap="round"/>
                </svg>
                <span>库存分析</span>
              </div>
              <div class="analysis-content">
                <p>当前库存 <strong>{{ product.quantity }}</strong> {{ product.unit }}，低于低库存阈值 <strong>{{ lowStockThreshold }}</strong> {{ product.unit }}。</p>
                <p>建议立即补货至少 <strong>{{ lowStockThreshold - product.quantity }}</strong> {{ product.unit }} 以恢复正常库存水平。</p>
              </div>
            </div>
            
            <div v-if="userRole === 'admin'" class="quick-actions">
              <h4>快速库存调整</h4>
              <div class="action-buttons">
                <button class="quick-action-btn decrease" @click="$emit('adjustInventory', -20)">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="12" cy="12" r="10" stroke="white" stroke-width="2"/>
                    <line x1="8" y1="12" x2="16" y2="12" stroke="white" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  减少20
                </button>
                <button class="quick-action-btn decrease" @click="$emit('adjustInventory', -10)">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="12" cy="12" r="10" stroke="white" stroke-width="2"/>
                    <line x1="8" y1="12" x2="16" y2="12" stroke="white" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  减少10
                </button>
                <button class="quick-action-btn increase" @click="$emit('adjustInventory', 10)">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="12" cy="12" r="10" stroke="white" stroke-width="2"/>
                    <line x1="12" y1="8" x2="12" y2="16" stroke="white" stroke-width="2" stroke-linecap="round"/>
                    <line x1="8" y1="12" x2="16" y2="12" stroke="white" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  增加10
                </button>
                <button class="quick-action-btn increase" @click="$emit('adjustInventory', 20)">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <circle cx="12" cy="12" r="10" stroke="white" stroke-width="2"/>
                    <line x1="12" y1="8" x2="12" y2="16" stroke="white" stroke-width="2" stroke-linecap="round"/>
                    <line x1="8" y1="12" x2="16" y2="12" stroke="white" stroke-width="2" stroke-linecap="round"/>
                  </svg>
                  增加20
                </button>
              </div>
            </div>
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
  selectedStore: {
    type: Object,
    default: null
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

defineEmits(['close', 'adjustInventory', 'toggle-favorite'])
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
  backdrop-filter: blur(4px);
}

.modal-content {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 700px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  animation: modalFadeIn 0.3s ease-out;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 24px 16px 24px;
  border-bottom: 1px solid #f3f4f6;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.modal-header h2 {
  margin: 0;
  color: #1f2937;
  font-size: 20px;
}

.favorite-toggle {
  width: 34px;
  height: 34px;
  border-radius: 9999px;
  border: none;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  background-color: #fffbeb;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, background-color 0.15s ease;
}

.favorite-toggle:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.favorite-toggle.active {
  background-color: #facc15;
}

.modal-close {
  background: transparent;
  border: none;
  padding: 8px;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
  color: #6b7280;
}

.modal-close:hover {
  background-color: #f3f4f6;
  color: #374151;
}

.modal-body {
  padding: 24px;
}

.product-detail-card {
  display: flex;
  gap: 24px;
}

.product-detail-image {
  flex-shrink: 0;
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #e5e7eb;
}

.detail-photo {
  max-width: 80%;
  max-height: 80%;
  object-fit: contain;
  filter: drop-shadow(0 15px 20px rgba(15, 23, 42, 0.35));
}

.product-detail-info {
  flex: 1;
  min-width: 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-header h3 {
  margin: 0;
  color: #1f2937;
  font-size: 22px;
  font-weight: 700;
  line-height: 1.3;
}

.stock-badge {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.stock-badge.normal {
  background-color: #ecfdf5;
  color: #059669;
  border: 1px solid #a7f3d0;
}

.stock-badge.low {
  background-color: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-item label {
  font-size: 13px;
  color: #6b7280;
  font-weight: 500;
}

.detail-item span {
  font-size: 15px;
  color: #1f2937;
  font-weight: 600;
}

.stock-value {
  font-size: 18px !important;
  color: #2563eb !important;
}

.stock-analysis {
  background-color: #fef2f2;
  border: 1px solid #fecaca;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
}

.analysis-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-weight: 600;
  color: #b91c1c;
}

.analysis-content p {
  margin: 0 0 8px 0;
  color: #7f1d1d;
  line-height: 1.6;
}

.analysis-content p:last-child {
  margin-bottom: 0;
}

.quick-actions h4 {
  margin: 0 0 16px 0;
  color: #1f2937;
  font-size: 16px;
  font-weight: 600;
}

.action-buttons {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 44px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-weight: 600;
  font-size: 14px;
  transition: all 0.2s;
  color: white;
}

.quick-action-btn:active {
  transform: scale(0.95);
}

.quick-action-btn.decrease {
  background-color: #ef4444;
}

.quick-action-btn.decrease:hover {
  background-color: #dc2626;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.quick-action-btn.increase {
  background-color: #10b981;
}

.quick-action-btn.increase:hover {
  background-color: #059669;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

@media (max-width: 768px) {
  .product-detail-card {
    flex-direction: column;
  }
  
  .product-detail-image {
    width: 100%;
    height: 200px;
  }
  
  .detail-grid {
    grid-template-columns: 1fr;
  }
  
  .action-buttons {
    grid-template-columns: 1fr;
  }
}
</style>