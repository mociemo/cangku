package com.example.warehouse.repository;

import com.example.warehouse.model.Inventory;
import com.example.warehouse.model.Store;
import com.example.warehouse.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    List<Inventory> findByStore(Store store);

    Inventory findByStoreAndProduct(Store store, Product product);
}


