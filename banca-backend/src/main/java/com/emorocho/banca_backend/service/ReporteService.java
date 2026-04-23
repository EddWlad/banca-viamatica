package com.emorocho.banca_backend.service;

import com.emorocho.banca_backend.dto.reporte.ReporteEstadoCuentaResponse;

import java.time.LocalDate;

public interface ReporteService {
	ReporteEstadoCuentaResponse generateEstadoCuenta(String clienteId, LocalDate fechaInicio, LocalDate fechaFin);
}
