package com.smartpos.products;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
	public List<ProductDto> list() {
		return productService.list().stream().map(ProductDto::from).toList();
	}

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ProductDto create(@Valid @RequestBody CreateProductRequest request) {
		Product product = Product.builder()
			.name(request.getName())
			.sku(request.getSku())
			.price(request.getPrice())
			.build();
		return ProductDto.from(productService.create(product));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ProductDto update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
		Product updates = Product.builder()
			.name(request.getName())
			.sku(request.getSku())
			.price(request.getPrice())
			.build();
		return ProductDto.from(productService.update(id, updates));
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public void delete(@PathVariable Long id) {
		productService.delete(id);
	}

	@Data
	public static class CreateProductRequest {
		@NotBlank
		private String name;
		@NotBlank
		private String sku;
		@NotNull
		@DecimalMin("0.00")
		private BigDecimal price;
	}

	@Data
	public static class UpdateProductRequest {
		@NotBlank
		private String name;
		@NotBlank
		private String sku;
		@NotNull
		@DecimalMin("0.00")
		private BigDecimal price;
	}

	public record ProductDto(Long id, String name, String sku, BigDecimal price) {
		public static ProductDto from(Product p) {
			return new ProductDto(p.getId(), p.getName(), p.getSku(), p.getPrice());
		}
	}
} 