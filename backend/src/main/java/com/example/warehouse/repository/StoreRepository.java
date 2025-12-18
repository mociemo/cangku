package com.example.warehouse.repository;

import com.example.warehouse.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreRepository extends JpaRepository<Store, Long> {
}


