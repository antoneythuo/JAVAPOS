package com.smartpos.sales;

import com.smartpos.inventory.InventoryService;
import com.smartpos.products.Product;
import com.smartpos.products.ProductRepository;
import com.smartpos.users.User;
import com.smartpos.users.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SalesService {
	private final SaleRepository saleRepository;
	private final SaleItemRepository saleItemRepository;
	private final ProductRepository productRepository;
	private final UserRepository userRepository;
	private final InventoryService inventoryService;

	public SalesService(SaleRepository saleRepository, SaleItemRepository saleItemRepository, ProductRepository productRepository, UserRepository userRepository, InventoryService inventoryService) {
		this.saleRepository = saleRepository;
		this.saleItemRepository = saleItemRepository;
		this.productRepository = productRepository;
		this.userRepository = userRepository;
		this.inventoryService = inventoryService;
	}

	@Transactional
	public Sale createSale(List<SaleLine> lines, String cashierUsername) {
		if (lines == null || lines.isEmpty()) {
			throw new IllegalArgumentException("Sale must contain at least one item");
		}
		User cashier = null;
		if (cashierUsername != null) {
			cashier = userRepository.findByUsername(cashierUsername).orElse(null);
		}
		Sale sale = new Sale();
		sale.setSaleTime(OffsetDateTime.now());
		sale.setCashier(cashier);
		sale.setItems(new ArrayList<>());

		BigDecimal total = BigDecimal.ZERO;
		for (SaleLine line : lines) {
			Product product = productRepository.findById(line.productId())
				.orElseThrow(() -> new EntityNotFoundException("Product not found: " + line.productId()));
			if (line.quantity() <= 0) {
				throw new IllegalArgumentException("Quantity must be > 0");
			}
			inventoryService.decrementStock(product, line.quantity());
			SaleItem item = new SaleItem();
			item.setSale(sale);
			item.setProduct(product);
			item.setQuantity(line.quantity());
			item.setUnitPrice(product.getPrice());
			item.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
			sale.getItems().add(item);
			total = total.add(item.getSubtotal());
		}
		sale.setTotal(total);
		Sale persisted = saleRepository.save(sale);
		for (SaleItem it : persisted.getItems()) {
			saleItemRepository.save(it);
		}
		return persisted;
	}

	public Sale get(Long id) {
		return saleRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Sale not found"));
	}

	public record SaleLine(Long productId, int quantity) {}
} 