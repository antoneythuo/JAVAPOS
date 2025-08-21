package com.smartpos;

import com.smartpos.products.Product;
import com.smartpos.products.ProductRepository;
import com.smartpos.products.ProductService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	private ProductService productService;

	@BeforeEach
	void setUp() {
		productService = new ProductService(productRepository);
	}

	@Test
	void create_ShouldCreateProduct_WhenValidProduct() {
		// Given
		Product product = Product.builder()
			.name("Test Product")
			.sku("TEST001")
			.price(BigDecimal.valueOf(99.99))
			.build();

		when(productRepository.existsBySku("TEST001")).thenReturn(false);
		when(productRepository.save(any(Product.class))).thenReturn(product);

		// When
		Product result = productService.create(product);

		// Then
		assertNotNull(result);
		assertEquals("TEST001", result.getSku());
		verify(productRepository).existsBySku("TEST001");
		verify(productRepository).save(product);
	}

	@Test
	void create_ShouldThrowException_WhenSkuExists() {
		// Given
		Product product = Product.builder()
			.name("Test Product")
			.sku("EXISTING")
			.price(BigDecimal.valueOf(99.99))
			.build();

		when(productRepository.existsBySku("EXISTING")).thenReturn(true);

		// When & Then
		assertThrows(IllegalArgumentException.class, () -> productService.create(product));
		verify(productRepository).existsBySku("EXISTING");
		verify(productRepository, never()).save(any());
	}

	@Test
	void get_ShouldReturnProduct_WhenExists() {
		// Given
		Product product = Product.builder()
			.id(1L)
			.name("Test Product")
			.sku("TEST001")
			.price(BigDecimal.valueOf(99.99))
			.build();

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));

		// When
		Product result = productService.get(1L);

		// Then
		assertNotNull(result);
		assertEquals(1L, result.getId());
	}

	@Test
	void get_ShouldThrowException_WhenProductNotFound() {
		// Given
		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		// When & Then
		assertThrows(EntityNotFoundException.class, () -> productService.get(999L));
	}

	@Test
	void list_ShouldReturnAllProducts() {
		// Given
		List<Product> products = List.of(
			Product.builder().id(1L).name("Product 1").sku("SKU1").price(BigDecimal.ONE).build(),
			Product.builder().id(2L).name("Product 2").sku("SKU2").price(BigDecimal.TEN).build()
		);

		when(productRepository.findAll()).thenReturn(products);

		// When
		List<Product> result = productService.list();

		// Then
		assertEquals(2, result.size());
		verify(productRepository).findAll();
	}
} 