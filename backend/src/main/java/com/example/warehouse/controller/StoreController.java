package com.example.warehouse.controller;

import com.example.warehouse.model.Inventory;
import com.example.warehouse.model.Store;
import com.example.warehouse.model.Product;
import com.example.warehouse.repository.InventoryRepository;
import com.example.warehouse.repository.StoreRepository;
import com.example.warehouse.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stores")
public class StoreController {

    private final StoreRepository storeRepository;
    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    public StoreController(StoreRepository storeRepository,
                           InventoryRepository inventoryRepository,
                           ProductRepository productRepository) {
        this.storeRepository = storeRepository;
        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Store> listStores() {
        return storeRepository.findAll();
    }

    @GetMapping("/{storeId}/inventory")
    public ResponseEntity<?> getInventoryByStore(@PathVariable Long storeId) {
        Optional<Store> optionalStore = storeRepository.findById(storeId);
        if (optionalStore.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Store store = optionalStore.get();
        List<Inventory> inventories = inventoryRepository.findByStore(store);
        List<InventoryDto> result = inventories.stream().map(inv -> {
            InventoryDto dto = new InventoryDto();
            dto.setProductId(inv.getProduct().getId());
            dto.setProductName(inv.getProduct().getName());
            dto.setSku(inv.getProduct().getSku());
            dto.setUnit(inv.getProduct().getUnit());
            dto.setQuantity(inv.getQuantity());
            return dto;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /**
     * 调整库存（入库/出库）
     * @param storeId 门店ID
     * @param productId 商品ID
     * @param request delta 为正数表示入库，负数表示出库
     */
    @PostMapping("/{storeId}/inventory/{productId}/adjust")
    public ResponseEntity<?> adjustInventory(@PathVariable Long storeId,
                                             @PathVariable Long productId,
                                             @RequestBody AdjustRequest request) {
        Optional<Store> optionalStore = storeRepository.findById(storeId);
        if (optionalStore.isEmpty()) {
            return ResponseEntity.status(404).body("门店不存在");
        }
        Optional<Product> optionalProduct = productRepository.findById(productId);
        if (optionalProduct.isEmpty()) {
            return ResponseEntity.status(404).body("商品不存在");
        }
        Store store = optionalStore.get();
        Product product = optionalProduct.get();

        Inventory inventory = inventoryRepository.findByStoreAndProduct(store, product);
        if (inventory == null) {
            // 如果没有库存记录，且是入库，则新建；如果是出库则报错
            if (request.getDelta() <= 0) {
                return ResponseEntity.badRequest().body("当前无库存记录，无法出库");
            }
            inventory = new Inventory();
            inventory.setStore(store);
            inventory.setProduct(product);
            inventory.setQuantity(request.getDelta());
        } else {
            int newQty = inventory.getQuantity() + request.getDelta();
            if (newQty < 0) {
                return ResponseEntity.badRequest().body("库存不足，无法出库");
            }
            inventory.setQuantity(newQty);
        }
        inventoryRepository.save(inventory);
        return ResponseEntity.ok().build();
    }

    public static class InventoryDto {
        private Long productId;
        private String productName;
        private String sku;
        private String unit;
        private Integer quantity;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public String getSku() {
            return sku;
        }

        public void setSku(String sku) {
            this.sku = sku;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }

    public static class AdjustRequest {
        private Integer delta;

        public Integer getDelta() {
            return delta;
        }

        public void setDelta(Integer delta) {
            this.delta = delta;
        }
    }
}

