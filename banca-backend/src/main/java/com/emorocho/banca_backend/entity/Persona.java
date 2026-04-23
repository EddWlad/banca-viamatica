package com.emorocho.banca_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "personas", uniqueConstraints = {
	@UniqueConstraint(name = "uk_persona_identificacion", columnNames = "identificacion")
})
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Persona {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String nombre;

	@Column(nullable = false, length = 30)
	private String genero;

	@Column(nullable = false)
	private Integer edad;

	@Column(nullable = false, length = 30, unique = true)
	private String identificacion;

	@Column(nullable = false, length = 200)
	private String direccion;

	@Column(nullable = false, length = 25)
	private String telefono;

	@Column(nullable = false)
	private boolean deleted = false;
}
