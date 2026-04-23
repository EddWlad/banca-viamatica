package com.emorocho.banca_backend.repository;

import com.emorocho.banca_backend.entity.Cuenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface CuentaRepository extends JpaRepository<Cuenta, Long>, JpaSpecificationExecutor<Cuenta> {

	Optional<Cuenta> findByIdAndDeletedFalse(Long id);

	Optional<Cuenta> findByNumeroCuentaAndDeletedFalse(String numeroCuenta);

	boolean existsByNumeroCuentaAndDeletedFalse(String numeroCuenta);

	boolean existsByNumeroCuentaAndDeletedFalseAndIdNot(String numeroCuenta, Long id);

	List<Cuenta> findByClienteIdAndDeletedFalse(Long clienteId);

	boolean existsByClienteIdAndDeletedFalse(Long clienteId);
}
