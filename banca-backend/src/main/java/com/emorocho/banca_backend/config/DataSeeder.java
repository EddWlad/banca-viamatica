package com.emorocho.banca_backend.config;

import com.emorocho.banca_backend.entity.Cliente;
import com.emorocho.banca_backend.entity.Cuenta;
import com.emorocho.banca_backend.entity.Movimiento;
import com.emorocho.banca_backend.entity.enums.TipoCuenta;
import com.emorocho.banca_backend.entity.enums.TipoMovimiento;
import com.emorocho.banca_backend.repository.ClienteRepository;
import com.emorocho.banca_backend.repository.CuentaRepository;
import com.emorocho.banca_backend.repository.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

	private final ClienteRepository clienteRepository;
	private final CuentaRepository cuentaRepository;
	private final MovimientoRepository movimientoRepository;

	@Override
	@Transactional
	public void run(String... args) {
		if (clienteRepository.count() > 0 || cuentaRepository.count() > 0 || movimientoRepository.count() > 0) {
			return;
		}

		Cliente jose = createCliente("Jose Lema", "MASCULINO", 35, "1104680136", "Otavalo sn y principal", "098254785", "CLI-001", "1234");
		Cliente mariana = createCliente("Mariana Montalvo", "FEMENINO", 30, "1718137159", "Amazonas y NNUU", "0987654321", "CLI-002", "5789");
		Cliente juan = createCliente("Juan Osorio", "MASCULINO", 41, "0502552552", "13 junio y Equinoccial", "098874587", "CLI-003", "1245");
		Cliente leyner = createCliente("Leyner Rivera", "MASCULINO", 28, "1709998887", "Otavalo sn y principal", "0987654322", "CLI-004", "0856");

		clienteRepository.save(jose);
		clienteRepository.save(mariana);
		clienteRepository.save(juan);
		clienteRepository.save(leyner);

		Cuenta cuentaJoseAhorro = createCuenta(jose, "478758", TipoCuenta.AHORRO, "2000.00");
		Cuenta cuentaMarianaCorriente = createCuenta(mariana, "225487", TipoCuenta.CORRIENTE, "100.00");
		Cuenta cuentaJuanAhorro = createCuenta(juan, "495878", TipoCuenta.AHORRO, "0.00");
		Cuenta cuentaLeynerAhorro = createCuenta(leyner, "496825", TipoCuenta.AHORRO, "540.00");
		Cuenta cuentaJoseCorriente = createCuenta(jose, "585545", TipoCuenta.CORRIENTE, "1000.00");

		cuentaRepository.save(cuentaJoseAhorro);
		cuentaRepository.save(cuentaMarianaCorriente);
		cuentaRepository.save(cuentaJuanAhorro);
		cuentaRepository.save(cuentaLeynerAhorro);
		cuentaRepository.save(cuentaJoseCorriente);

		movimientoRepository.save(createMovimiento(cuentaJoseAhorro, TipoMovimiento.DEBITO, "575.00", LocalDateTime.of(2026, 4, 1, 10, 0)));
		movimientoRepository.save(createMovimiento(cuentaMarianaCorriente, TipoMovimiento.CREDITO, "600.00", LocalDateTime.of(2026, 4, 1, 11, 0)));
		movimientoRepository.save(createMovimiento(cuentaJuanAhorro, TipoMovimiento.CREDITO, "150.00", LocalDateTime.of(2026, 4, 1, 12, 0)));
		movimientoRepository.save(createMovimiento(cuentaLeynerAhorro, TipoMovimiento.DEBITO, "540.00", LocalDateTime.of(2026, 3, 25, 8, 30)));

		cuentaRepository.save(cuentaJoseAhorro);
		cuentaRepository.save(cuentaMarianaCorriente);
		cuentaRepository.save(cuentaJuanAhorro);
		cuentaRepository.save(cuentaLeynerAhorro);
		cuentaRepository.save(cuentaJoseCorriente);
	}

	private Cliente createCliente(
		String nombre,
		String genero,
		Integer edad,
		String identificacion,
		String direccion,
		String telefono,
		String clienteId,
		String contrasena
	) {
		Cliente cliente = new Cliente();
		cliente.setNombre(nombre);
		cliente.setGenero(genero);
		cliente.setEdad(edad);
		cliente.setIdentificacion(identificacion);
		cliente.setDireccion(direccion);
		cliente.setTelefono(telefono);
		cliente.setClienteId(clienteId);
		cliente.setContrasena(contrasena);
		cliente.setEstado(true);
		cliente.setDeleted(false);
		return cliente;
	}

	private Cuenta createCuenta(Cliente cliente, String numeroCuenta, TipoCuenta tipoCuenta, String saldoInicial) {
		Cuenta cuenta = new Cuenta();
		cuenta.setCliente(cliente);
		cuenta.setNumeroCuenta(numeroCuenta);
		cuenta.setTipoCuenta(tipoCuenta);
		cuenta.setSaldoInicial(new BigDecimal(saldoInicial));
		cuenta.setSaldoActual(new BigDecimal(saldoInicial));
		cuenta.setEstado(true);
		cuenta.setDeleted(false);
		return cuenta;
	}

	private Movimiento createMovimiento(Cuenta cuenta, TipoMovimiento tipoMovimiento, String valorAbsoluto, LocalDateTime fecha) {
		BigDecimal amount = new BigDecimal(valorAbsoluto);
		BigDecimal signedAmount = tipoMovimiento == TipoMovimiento.DEBITO ? amount.negate() : amount;

		Movimiento movimiento = new Movimiento();
		movimiento.setCuenta(cuenta);
		movimiento.setFecha(fecha);
		movimiento.setTipoMovimiento(tipoMovimiento);
		movimiento.setValor(signedAmount);
		movimiento.setSaldo(cuenta.getSaldoActual().add(signedAmount));
		movimiento.setEstado(true);
		movimiento.setDeleted(false);

		cuenta.setSaldoActual(movimiento.getSaldo());
		return movimiento;
	}
}
