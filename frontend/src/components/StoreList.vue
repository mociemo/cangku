<template>
  <div class="store-list">
    <div class="list-header">
      <h2>
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M21 10C21 17 12 23 12 23C12 23 3 17 3 10C3 7.61305 3.94821 5.32387 5.63604 3.63604C7.32387 1.94821 9.61305 1 12 1C14.3869 1 16.6761 1.94821 18.3639 3.63604C20.0518 5.32387 21 7.61305 21 10Z" stroke="#2563eb" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <circle cx="12" cy="10" r="3" stroke="#2563eb" stroke-width="2"/>
        </svg>
        门店列表
      </h2>
      <button class="btn-refresh" @click="$emit('refreshStores')" title="刷新门店列表">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M23 4V10H17" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M1 20V14H7" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M3.51 9C4.26766 7.20534 5.56992 5.68408 7.24839 4.65427C8.92685 3.62446 10.8849 3.13477 12.8513 3.25102C14.8177 3.36727 16.7018 4.0839 18.2363 5.30115C19.7708 6.5184 20.8801 8.17687 21.41 10.05" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M20.49 15C19.7323 16.7947 18.4301 18.3159 16.7516 19.3457C15.0731 20.3755 13.1151 20.8652 11.1487 20.749C9.18233 20.6327 7.29818 19.9161 5.76369 18.6989C4.22919 17.4816 3.11993 15.8231 2.58997 13.95" stroke="#6b7280" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </button>
    </div>
    
    <div v-if="stores.length" class="store-items">
      <div
        v-for="store in stores"
        :key="store.id"
        class="store-item"
        :class="{ 'active': selectedStore && selectedStore.id === store.id }"
        @click="$emit('selectStore', store)"
      >
        <div class="store-info">
          <div class="store-name">{{ store.name }}</div>
          <div class="store-id">ID: {{ store.id }}</div>
        </div>
        <div class="store-arrow">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
            <polyline points="9 18 15 12 9 6" stroke="#9ca3af" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
      </div>
    </div>
    <div v-else class="empty-state">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M21 10C21 17 12 23 12 23C12 23 3 17 3 10C3 7.61305 3.94821 5.32387 5.63604 3.63604C7.32387 1.94821 9.61305 1 12 1C14.3869 1 16.6761 1.94821 18.3639 3.63604C20.0518 5.32387 21 7.61305 21 10Z" stroke="#d1d5db" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        <circle cx="12" cy="10" r="3" stroke="#d1d5db" stroke-width="2"/>
      </svg>
      <p>暂无门店数据</p>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  stores: {
    type: Array,
    default: () => []
  },
  selectedStore: {
    type: Object,
    default: null
  }
})

defineEmits(['selectStore', 'refreshStores'])
</script>

<style scoped>
.store-list {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px;
  border-bottom: 1px solid #f3f4f6;
}

.list-header h2 {
  margin: 0;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
}

.btn-refresh {
  background: transparent;
  border: none;
  padding: 8px;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  transition: background-color 0.2s;
}

.btn-refresh:hover {
  background-color: #f3f4f6;
}

.store-items {
  max-height: 600px;
  overflow-y: auto;
}

.store-item {
  padding: 16px 20px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #f9fafb;
}

.store-item:hover {
  background-color: #f8fafc;
}

.store-item.active {
  background-color: #eff6ff;
  border-left: 3px solid #2563eb;
}

.store-info {
  flex: 1;
}

.store-name {
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 4px;
  font-size: 15px;
}

.store-id {
  font-size: 13px;
  color: #6b7280;
}

.store-arrow svg {
  transition: transform 0.2s;
}

.store-item:hover .store-arrow svg {
  transform: translateX(3px);
}

.empty-state {
  padding: 48px 24px;
  text-align: center;
  color: #9ca3af;
}

.empty-state p {
  margin: 16px 0 0 0;
  font-size: 14px;
}
</style>