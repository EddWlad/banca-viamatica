package com.emorocho.banca_backend.repository;

import com.emorocho.banca_backend.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long>, JpaSpecificationExecutor<Movimiento> {

	Optional<Movimiento> findByIdAndDeletedFalse(Long id);

	List<Movimiento> findByCuentaIdAndDeletedFalseOrderByFechaAscIdAsc(Long cuentaId);

	@Query("""
		select coalesce(sum(abs(m.valor)), 0)
		from Movimiento m
		where m.deleted = false
		and m.cuenta.deleted = false
		and m.cuenta.cliente.id = :clienteId
		and m.valor < 0
		and m.fecha >= :inicio
		and m.fecha < :fin
		and (:excludeId is null or m.id <> :excludeId)
		""")
	BigDecimal getDailyWithdrawalTotalByCliente(
		@Param("clienteId") Long clienteId,
		@Param("inicio") LocalDateTime inicio,
		@Param("fin") LocalDateTime fin,
		@Param("excludeId") Long excludeId
	);

	@Query("""
		select m
		from Movimiento m
		where m.deleted = false
		and m.cuenta.deleted = false
		and m.cuenta.cliente.id = :clienteId
		and m.fecha between :inicio and :fin
		order by m.fecha asc, m.id asc
		""")
	List<Movimiento> findReportMovements(
		@Param("clienteId") Long clienteId,
		@Param("inicio") LocalDateTime inicio,
		@Param("fin") LocalDateTime fin
	);
}
