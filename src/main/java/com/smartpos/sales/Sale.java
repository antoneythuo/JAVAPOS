package com.smartpos.sales;

import com.smartpos.users.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sale {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "sale_time", nullable = false)
	private OffsetDateTime saleTime;

	@Column(nullable = false, precision = 15, scale = 2)
	private BigDecimal total;

	@ManyToOne(optional = true)
	@JoinColumn(name = "cashier_id")
	private User cashier;

	@OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
	@Builder.Default
	private List<SaleItem> items = new ArrayList<>();

	@PrePersist
	public void onCreate() {
		if (saleTime == null) {
			saleTime = OffsetDateTime.now();
		}
	}
} 