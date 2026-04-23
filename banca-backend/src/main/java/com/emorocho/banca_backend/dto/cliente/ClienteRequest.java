package com.emorocho.banca_backend.dto.cliente;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClienteRequest {

	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 120, message = "El nombre no puede superar 120 caracteres")
	private String nombre;

	@NotBlank(message = "El genero es obligatorio")
	@Size(max = 30, message = "El genero no puede superar 30 caracteres")
	private String genero;

	@NotNull(message = "La edad es obligatoria")
	@Min(value = 1, message = "La edad debe ser mayor a 0")
	@Max(value = 120, message = "La edad debe ser menor o igual a 120")
	private Integer edad;

	@NotBlank(message = "La identificacion es obligatoria")
	@Size(max = 30, message = "La identificacion no puede superar 30 caracteres")
	private String identificacion;

	@NotBlank(message = "La direccion es obligatoria")
	@Size(max = 200, message = "La direccion no puede superar 200 caracteres")
	private String direccion;

	@NotBlank(message = "El telefono es obligatorio")
	@Size(max = 25, message = "El telefono no puede superar 25 caracteres")
	private String telefono;

	@Size(max = 50, message = "El clienteId no puede superar 50 caracteres")
	private String clienteId;

	@NotBlank(message = "La contrasena es obligatoria")
	@Size(max = 120, message = "La contrasena no puede superar 120 caracteres")
	private String contrasena;

	@NotNull(message = "El estado es obligatorio")
	private Boolean estado;
}
