package com.emorocho.banca_backend.specification;

import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class CuentaSpecification {

	private CuentaSpecification() {
	}

	public static Specification<Cuenta> withFilters(
		String numeroCuenta,
		String clienteId,
		TipoCuenta tipoCuenta,
		Boolean estado
	) {
		return (root, query, cb) -> {
			List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
			predicates.add(cb.isFalse(root.get("deleted")));
			predicates.add(cb.isFalse(root.join("cliente").get("deleted")));

			if (numeroCuenta != null && !numeroCuenta.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("numeroCuenta")), "%" + numeroCuenta.toLowerCase() + "%"));
			}
			if (clienteId != null && !clienteId.isBlank()) {
				predicates.add(cb.equal(cb.lower(root.join("cliente").get("clienteId")), clienteId.toLowerCase()));
			}
			if (tipoCuenta != null) {
				predicates.add(cb.equal(root.get("tipoCuenta"), tipoCuenta));
			}
			if (estado != null) {
				predicates.add(cb.equal(root.get("estado"), estado));
			}

			return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
		};
	}
}
