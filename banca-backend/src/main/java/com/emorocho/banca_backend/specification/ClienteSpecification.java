package com.emorocho.banca_backend.specification;

import com.emorocho.banca_backend.entity.Cliente;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ClienteSpecification {

	private ClienteSpecification() {
	}

	public static Specification<Cliente> withFilters(String nombre, String identificacion, Boolean estado) {
		return (root, query, cb) -> {
			List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
			predicates.add(cb.isFalse(root.get("deleted")));

			if (nombre != null && !nombre.isBlank()) {
				predicates.add(cb.like(cb.lower(root.get("nombre")), "%" + nombre.toLowerCase() + "%"));
			}
			if (identificacion != null && !identificacion.isBlank()) {
				predicates.add(cb.equal(root.get("identificacion"), identificacion));
			}
			if (estado != null) {
				predicates.add(cb.equal(root.get("estado"), estado));
			}

			return cb.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
		};
	}
}
