package com.smartpos.sales;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/sales")
public class SalesController {
	private final SalesService salesService;

	public SalesController(SalesService salesService) {
		this.salesService = salesService;
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
	public SaleDto create(@Valid @RequestBody CreateSaleRequest request, Authentication authentication) {
		String username = authentication != null ? authentication.getName() : null;
		Sale sale = salesService.createSale(request.toLines(), username);
		return SaleDto.from(sale);
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
	public SaleDto get(@PathVariable Long id) {
		return SaleDto.from(salesService.get(id));
	}

	@Data
	public static class CreateSaleRequest {
		@Valid
		@NotNull
		private List<SaleItemRequest> items;

		public List<SalesService.SaleLine> toLines() {
			return items.stream().map(i -> new SalesService.SaleLine(i.getProductId(), i.getQuantity())).toList();
		}
	}

	@Data
	public static class SaleItemRequest {
		@NotNull
		private Long productId;
		@Min(1)
		private int quantity;
	}

	public record SaleItemDto(Long productId, String sku, int quantity, BigDecimal unitPrice, BigDecimal subtotal) { }

	public record SaleDto(Long id, BigDecimal total, List<SaleItemDto> items) {
		public static SaleDto from(Sale sale) {
			List<SaleItemDto> itemDtos = sale.getItems().stream()
				.map(it -> new SaleItemDto(it.getProduct().getId(), it.getProduct().getSku(), it.getQuantity(), it.getUnitPrice(), it.getSubtotal()))
				.toList();
			return new SaleDto(sale.getId(), sale.getTotal(), itemDtos);
		}
	}
} 