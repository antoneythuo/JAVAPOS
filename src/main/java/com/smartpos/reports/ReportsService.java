package com.smartpos.reports;

import com.smartpos.sales.Sale;
import com.smartpos.sales.SaleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
public class ReportsService {
	private final SaleRepository saleRepository;

	public ReportsService(SaleRepository saleRepository) {
		this.saleRepository = saleRepository;
	}

	public SalesReport report(String period, LocalDate referenceDate) {
		LocalDate ref = referenceDate != null ? referenceDate : LocalDate.now();
		OffsetDateTime start;
		OffsetDateTime end;
		switch (period.toLowerCase()) {
			case "daily" -> {
				start = ref.atStartOfDay().atOffset(ZoneOffset.UTC);
				end = ref.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC).minusNanos(1);
			}
			case "weekly" -> {
				LocalDate weekStart = ref.minusDays((ref.getDayOfWeek().getValue() % 7));
				start = weekStart.atStartOfDay().atOffset(ZoneOffset.UTC);
				end = weekStart.plusDays(7).atStartOfDay().atOffset(ZoneOffset.UTC).minusNanos(1);
			}
			case "monthly" -> {
				LocalDate monthStart = ref.with(TemporalAdjusters.firstDayOfMonth());
				LocalDate monthEnd = ref.with(TemporalAdjusters.lastDayOfMonth());
				start = monthStart.atStartOfDay().atOffset(ZoneOffset.UTC);
				end = monthEnd.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC).minusNanos(1);
			}
			default -> throw new IllegalArgumentException("Invalid period: " + period);
		}
		List<Sale> sales = saleRepository.findBySaleTimeBetween(start, end);
		BigDecimal total = sales.stream().map(Sale::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new SalesReport(period, ref.toString(), total, sales.size());
	}

	public record SalesReport(String period, String referenceDate, BigDecimal totalSales, int numSales) {}
} 