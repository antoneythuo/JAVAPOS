package com.smartpos;

import com.smartpos.inventory.InventoryService;
import com.smartpos.products.Product;
import com.smartpos.products.ProductRepository;
import com.smartpos.sales.Sale;
import com.smartpos.sales.SaleItemRepository;
import com.smartpos.sales.SaleRepository;
import com.smartpos.sales.SalesService;
import com.smartpos.users.User;
import com.smartpos.users.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesServiceTest {

	@Mock
	private SaleRepository saleRepository;
	@Mock
	private SaleItemRepository saleItemRepository;
	@Mock
	private ProductRepository productRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private InventoryService inventoryService;

	private SalesService salesService;

	@BeforeEach
	void setUp() {
		salesService = new SalesService(saleRepository, saleItemRepository, productRepository, userRepository, inventoryService);
	}

	@Test
	void createSale_ShouldCreateSale_WhenValidLines() {
		// Given
		Product product = Product.builder()
			.id(1L)
			.name("Test Product")
			.sku("TEST001")
			.price(BigDecimal.valueOf(10.00))
			.build();

		User cashier = User.builder()
			.id(1L)
			.username("cashier")
			.build();

		Sale savedSale = Sale.builder()
			.id(1L)
			.total(BigDecimal.valueOf(20.00))
			.build();

		when(productRepository.findById(1L)).thenReturn(Optional.of(product));
		when(userRepository.findByUsername("cashier")).thenReturn(Optional.of(cashier));
		when(saleRepository.save(any(Sale.class))).thenReturn(savedSale);

		List<SalesService.SaleLine> lines = List.of(
			new SalesService.SaleLine(1L, 2)
		);

		// When
		Sale result = salesService.createSale(lines, "cashier");

		// Then
		assertNotNull(result);
		assertEquals(1L, result.getId());
		verify(inventoryService).decrementStock(product, 2);
		verify(saleRepository).save(any(Sale.class));
	}

	@Test
	void createSale_ShouldThrowException_WhenEmptyLines() {
		// When & Then
		assertThrows(IllegalArgumentException.class, () -> salesService.createSale(List.of(), "cashier"));
		verify(saleRepository, never()).save(any());
	}

	@Test
	void createSale_ShouldThrowException_WhenProductNotFound() {
		// Given
		when(productRepository.findById(999L)).thenReturn(Optional.empty());

		List<SalesService.SaleLine> lines = List.of(
			new SalesService.SaleLine(999L, 1)
		);

		// When & Then
		assertThrows(RuntimeException.class, () -> salesService.createSale(lines, "cashier"));
		verify(saleRepository, never()).save(any());
	}

	@Test
	void createSale_ShouldThrowException_WhenInvalidQuantity() {
		// Given
		List<SalesService.SaleLine> lines = List.of(
			new SalesService.SaleLine(1L, 0)
		);

		// When & Then
		assertThrows(IllegalArgumentException.class, () -> salesService.createSale(lines, "cashier"));
		verify(saleRepository, never()).save(any());
	}
} 