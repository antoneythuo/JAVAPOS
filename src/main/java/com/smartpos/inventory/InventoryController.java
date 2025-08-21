package com.smartpos.inventory;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
	private final InventoryService inventoryService;

	public InventoryController(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
	public List<InventoryDto> list() {
		return inventoryService.listAll().stream().map(InventoryDto::from).toList();
	}

	@GetMapping("/low-stock")
	@PreAuthorize("hasRole('ADMIN')")
	public List<InventoryDto> lowStock() {
		return inventoryService.lowStock().stream().map(InventoryDto::from).toList();
	}

	@PostMapping("/restock")
	@PreAuthorize("hasRole('ADMIN')")
	public InventoryDto restock(@Valid @RequestBody RestockRequest request) {
		return InventoryDto.from(inventoryService.restock(request.getProductId(), request.getAmount()));
	}

	@PutMapping("/{productId}/threshold")
	@PreAuthorize("hasRole('ADMIN')")
	public void setThreshold(@PathVariable Long productId, @RequestParam int threshold) {
		inventoryService.setThreshold(productId, threshold);
	}

	@Data
	public static class RestockRequest {
		@NotNull
		private Long productId;
		@Min(1)
		private int amount;
	}

	public record InventoryDto(Long productId, String sku, Integer quantity, Integer lowStockThreshold) {
		public static InventoryDto from(InventoryItem item) {
			return new InventoryDto(item.getProduct().getId(), item.getProduct().getSku(), item.getQuantity(), item.getLowStockThreshold());
		}
	}
} 