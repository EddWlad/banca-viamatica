package com.emorocho.banca_backend.entity;

import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "cuentas", uniqueConstraints = {
	@UniqueConstraint(name = "uk_cuenta_numero_cuenta", columnNames = "numero_cuenta")
})
public class Cuenta {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "numero_cuenta", nullable = false, length = 40, unique = true)
	private String numeroCuenta;

	@Enumerated(EnumType.STRING)
	@Column(name = "tipo_cuenta", nullable = false, length = 20)
	private TipoCuenta tipoCuenta;

	@Column(name = "saldo_inicial", nullable = false, precision = 19, scale = 2)
	private BigDecimal saldoInicial;

	@Column(name = "saldo_actual", nullable = false, precision = 19, scale = 2)
	private BigDecimal saldoActual;

	@Column(nullable = false)
	private Boolean estado = true;

	@Column(nullable = false)
	private boolean deleted = false;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cliente_id_fk", nullable = false)
	private Cliente cliente;

	@OneToMany(mappedBy = "cuenta")
	private List<Movimiento> movimientos = new ArrayList<>();

	@PrePersist
	void prePersist() {
		if (saldoActual == null) {
			saldoActual = saldoInicial;
		}
	}
}
