package com.smartpos.sales;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface SaleRepository extends JpaRepository<Sale, Long> {
	@Query("select s from Sale s where s.saleTime between :start and :end order by s.saleTime asc")
	List<Sale> findBySaleTimeBetween(@Param("start") OffsetDateTime start, @Param("end") OffsetDateTime end);
} 