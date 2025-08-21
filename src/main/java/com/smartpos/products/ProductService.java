package com.smartpos.products;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
	private static final Logger log = LoggerFactory.getLogger(ProductService.class);
	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Transactional
	public Product create(Product product) {
		if (productRepository.existsBySku(product.getSku())) {
			throw new IllegalArgumentException("SKU already exists");
		}
		Product saved = productRepository.save(product);
		log.info("Created product id={} sku={}", saved.getId(), saved.getSku());
		return saved;
	}

	@Transactional
	public Product update(Long id, Product updates) {
		Product p = productRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Product not found"));
		if (!p.getSku().equals(updates.getSku()) && productRepository.existsBySku(updates.getSku())) {
			throw new IllegalArgumentException("SKU already exists");
		}
		p.setName(updates.getName());
		p.setSku(updates.getSku());
		p.setPrice(updates.getPrice());
		return productRepository.save(p);
	}

	@Transactional
	public void delete(Long id) {
		if (!productRepository.existsById(id)) {
			throw new EntityNotFoundException("Product not found");
		}
		productRepository.deleteById(id);
	}

	public Product get(Long id) {
		return productRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Product not found"));
	}

	public List<Product> list() {
		return productRepository.findAll();
	}
} 