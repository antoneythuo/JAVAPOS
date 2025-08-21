package com.smartpos.inventory;

import com.smartpos.products.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
	Optional<InventoryItem> findByProduct(Product product);
	List<InventoryItem> findByQuantityLessThanEqual(Integer quantity);
} 