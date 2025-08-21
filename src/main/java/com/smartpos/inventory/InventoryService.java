package com.smartpos.inventory;

import com.smartpos.products.Product;
import com.smartpos.products.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
	private final InventoryRepository inventoryRepository;
	private final ProductRepository productRepository;

	public InventoryService(InventoryRepository inventoryRepository, ProductRepository productRepository) {
		this.inventoryRepository = inventoryRepository;
		this.productRepository = productRepository;
	}

	public List<InventoryItem> listAll() {
		return inventoryRepository.findAll();
	}

	public List<InventoryItem> lowStock() {
		return inventoryRepository.findByQuantityLessThanEqual(5);
	}

	@Transactional
	public InventoryItem restock(Long productId, int amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Restock amount must be positive");
		}
		Product product = productRepository.findById(productId)
			.orElseThrow(() -> new EntityNotFoundException("Product not found"));
		InventoryItem item = inventoryRepository.findByProduct(product)
			.orElse(InventoryItem.builder()
				.product(product)
				.quantity(0)
				.lowStockThreshold(5)
				.build());
		item.setQuantity(item.getQuantity() + amount);
		return inventoryRepository.save(item);
	}

	@Transactional
	public void setThreshold(Long productId, int threshold) {
		if (threshold < 0) {
			throw new IllegalArgumentException("Threshold must be >= 0");
		}
		Product product = productRepository.findById(productId)
			.orElseThrow(() -> new EntityNotFoundException("Product not found"));
		InventoryItem item = inventoryRepository.findByProduct(product)
			.orElseThrow(() -> new EntityNotFoundException("Inventory item not found"));
		item.setLowStockThreshold(threshold);
		inventoryRepository.save(item);
	}

	@Transactional
	public void decrementStock(Product product, int quantity) {
		InventoryItem item = inventoryRepository.findByProduct(product)
			.orElseThrow(() -> new EntityNotFoundException("Inventory item not found"));
		if (item.getQuantity() < quantity) {
			throw new IllegalArgumentException("Insufficient stock for product " + product.getSku());
		}
		item.setQuantity(item.getQuantity() - quantity);
		inventoryRepository.save(item);
	}
} 