package com.emorocho.banca_backend.specification;

import com.emorocho.banca_backend.entity.Movimiento;
import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class MovimientoSpecification {

	private MovimientoSpecification() {
	}

	public static Specification<Movimiento> withFilters(
		String numeroCuenta,
		TipoMovimiento tipoMovimiento,
		LocalDate fechaDesde,
		LocalDate fechaHasta
	) {
		return (root, query, cb) -> {
			List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
			predicates.add(cb.isFalse(root.get("deleted")));
			predicates.add(cb.isFalse(root.join("cuenta").get("deleted")));
			predicates.add(cb.isFalse(root.join("cuenta").join("cliente").get("deleted")));

			if (numeroCuenta != null && !numeroCuenta.isBlank()) {
				predicates.add(cb.equal(root.join("cuenta").get("numeroCuenta"), numeroCuenta));
			}
			if (tipoMovimiento != null) {
				predicates.add(cb.equal(root.get("tipoMovimiento"), tipoMovimiento));
			}
			if (fechaDesde != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("fecha"), fechaDesde.atStartOfDay()));
			}
			if (fechaHasta != null) {
				LocalDateTime endOfDayExclusive = fechaHasta.plusDays(1).atStartOfDay();
				predicates.add(cb.lessThan(root.get("fecha"), endOfDayExclusive));
			}

			return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
		};
	}
}
