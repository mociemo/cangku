<template>
  <div>
    <!-- 统计和工具栏 -->
    <div class="section-header">
      <div>
        <h2>{{ selectedStore.name }} - 库存明细</h2>
        <div class="stats">
          <div class="stat-item">
            <span class="stat-label">商品种类</span>
            <span class="stat-value">{{ totalItems }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">总库存量</span>
            <span class="stat-value">{{ totalQuantity }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">单位</span>
            <span class="stat-value">{{ filteredInventory[0]?.unit || '件' }}</span>
          </div>
        </div>
      </div>

    </div>

    <!-- 筛选工具栏 -->
    <div class="toolbar">
      <div class="toolbar-group">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <circle cx="11" cy="11" r="8" stroke="#6b7280" stroke-width="2"/>
          <path d="M21 21L16.65 16.65" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <input
          :value="props.filters.keyword"
          @input="$emit('update:filters', { ...props.filters, keyword: $event.target.value })"
          placeholder="按商品名 / SKU 搜索"
          class="search-input"
        />
      </div>
      <div class="toolbar-group">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M12 2V6" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M12 18V22" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M4.93 4.93L7.76 7.76" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M16.24 16.24L19.07 19.07" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M2 12H6" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M18 12H22" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M4.93 19.07L7.76 16.24" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M16.24 7.76L19.07 4.93" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        <input
          :value="props.filters.minQty"
          @input="$emit('update:filters', { ...props.filters, minQty: $event.target.value })"
          type="number"
          min="0"
          class="qty-input"
          placeholder="最小数量"
        />
        <span class="qty-separator">-</span>
        <input
          :value="props.filters.maxQty"
          @input="$emit('update:filters', { ...props.filters, maxQty: $event.target.value })"
          type="number"
          min="0"
          class="qty-input"
          placeholder="最大数量"
        />
      </div>
      <!-- 收藏筛选 -->
      <div class="toolbar-group favorite-toggle" @click="$emit('update:filters', { ...props.filters, favoritesOnly: !props.filters.favoritesOnly })">
        <button
          type="button"
          class="favorite-btn"
          :class="{ active: props.filters.favoritesOnly }"
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path
              :fill="props.filters.favoritesOnly ? '#facc15' : 'none'"
              :stroke="props.filters.favoritesOnly ? '#eab308' : '#fbbf24'"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              d="M12 17.27L18.18 21L16.54 13.97L22 9.23999L14.81 8.62999L12 2L9.19 8.62999L2 9.23999L7.46 13.97L5.82 21L12 17.27Z"
            />
          </svg>
          <span>只看收藏</span>
        </button>
      </div>
      <!-- 管理员专属操作 -->
      <div v-if="userRole === 'admin'" class="toolbar-group admin-actions">
        <button class="action-btn inbound" @click="$emit('openInboundModal')">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M21 15V19C21 20.1046 20.1046 21 19 21H5C3.89543 21 3 20.1046 3 19V15" stroke="#059669" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <polyline points="17 8 12 3 7 8" stroke="#059669" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <line x1="12" y1="3" x2="12" y2="15" stroke="#059669" stroke-width="2" stroke-linecap="round"/>
          </svg>
          货物入库
        </button>
      </div>
    </div>



    <!-- 货物卡片网格 -->
    <div v-if="filteredInventory.length" class="inventory-grid">
      <ProductCard
        v-for="item in filteredInventory"
        :key="item.productId"
        :product="item"
        :lowStockThreshold="lowStockThreshold"
        :userRole="userRole"
        :isFavorite="favoriteIds.includes(item.productId)"
        @selectProduct="$emit('selectProduct', $event)"
        @openSalesModal="$emit('openSalesModal', $event)"
        @openInboundModal="$emit('openInboundModal', $event)"
        @toggleFavorite="emit('toggleFavorite', $event)"
      />
    </div>
    
    <div v-else class="empty-result">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M9 2L6 9H22L19 2H9Z" stroke="#d1d5db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        <path d="M6 9V22H18V9" stroke="#d1d5db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        <path d="M9 22V16H15V22" stroke="#d1d5db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
      <h3>没有找到符合条件的商品</h3>
      <p>请尝试调整筛选条件或检查库存数据</p>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import ProductCard from './ProductCard.vue'



const props = defineProps({
  selectedStore: {
    type: Object,
    required: true
  },
  inventory: {
    type: Array,
    default: () => []
  },
  filters: {
    type: Object,
    default: () => ({
      keyword: '',
      minQty: '',
      maxQty: '',
      favoritesOnly: false
    })
  },
  lowStockThreshold: {
    type: Number,
    default: 50
  },
  userRole: {
    type: String,
    required: true
  },
  favoriteIds: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['selectProduct', 'openSalesModal', 'openInboundModal', 'update:filters', 'toggleFavorite'])

// 计算：筛选后的库存
const filteredInventory = computed(() => {
  return props.inventory.filter((item) => {
    const kw = props.filters.keyword.trim().toLowerCase()
    if (kw) {
      const text = `${item.productName} ${item.sku}`.toLowerCase()
      if (!text.includes(kw)) return false
    }

    if (props.filters.minQty !== '' && item.quantity < Number(props.filters.minQty)) {
      return false
    }
    if (props.filters.maxQty !== '' && item.quantity > Number(props.filters.maxQty)) {
      return false
    }

    if (props.filters.favoritesOnly && props.favoriteIds.length) {
      if (!props.favoriteIds.includes(item.productId)) return false
    }
    return true
  })
})

// 统计
const totalItems = computed(() => filteredInventory.value.length)
const totalQuantity = computed(() =>
  filteredInventory.value.reduce((sum, item) => sum + item.quantity, 0)
)
</script>

<style scoped>
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 24px;
  border-bottom: 1px solid #f3f4f6;
}

.section-header h2 {
  margin: 0 0 12px 0;
  color: #1f2937;
  font-size: 20px;
}

.stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
}



.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  padding: 20px 24px;
  background-color: #f8fafc;
  border-bottom: 1px solid #f3f4f6;
}

.toolbar-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.toolbar-group svg {
  color: #6b7280;
  flex-shrink: 0;
}

.search-input {
  min-width: 280px;
  padding: 10px 14px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.search-input:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.1);
}

.qty-input {
  width: 100px;
  padding: 10px 14px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 14px;
}

.qty-separator {
  color: #6b7280;
  font-weight: 500;
  margin: 0 4px;
}

.inventory-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
  padding: 24px;
}



.empty-result {
  padding: 72px 24px;
  text-align: center;
  color: #6b7280;
}

.empty-result svg {
  color: #d1d5db;
  margin-bottom: 24px;
}

.empty-result h3 {
  margin: 0 0 8px 0;
  color: #374151;
  font-size: 20px;
}

.empty-result p {
  margin: 0;
  font-size: 14px;
}

/* 收藏筛选按钮 */
.favorite-toggle {
  margin-left: auto;
}

.favorite-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 9999px;
  border: 1px solid #fbbf24;
  background-color: #fffbeb;
  color: #92400e;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.favorite-btn svg {
  flex-shrink: 0;
}

.favorite-btn:hover {
  background-color: #fef3c7;
  box-shadow: 0 2px 8px rgba(251, 191, 36, 0.35);
}

.favorite-btn.active {
  background-color: #facc15;
  border-color: #eab308;
  color: #78350f;
  box-shadow: 0 2px 10px rgba(234, 179, 8, 0.5);
}

/* 管理员专属按钮样式 */
.toolbar-group.admin-actions .action-btn {
  background-color: #059669;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 8px 16px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.toolbar-group.admin-actions .action-btn:hover {
  background-color: #047857;
  box-shadow: 0 2px 8px rgba(5, 150, 105, 0.3);
}
</style>