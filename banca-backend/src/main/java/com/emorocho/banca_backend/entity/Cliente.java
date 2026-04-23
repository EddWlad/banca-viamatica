package com.emorocho.banca_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "clientes", uniqueConstraints = {
	@UniqueConstraint(name = "uk_cliente_cliente_id", columnNames = "cliente_id")
})
@PrimaryKeyJoinColumn(name = "persona_id")
public class Cliente extends Persona {

	@Column(name = "cliente_id", nullable = false, length = 50, unique = true)
	private String clienteId;

	@Column(nullable = false, length = 120)
	private String contrasena;

	@Column(nullable = false)
	private Boolean estado = true;

	@OneToMany(mappedBy = "cliente")
	private List<Cuenta> cuentas = new ArrayList<>();
}
