package com.emorocho.banca_backend.repository;

import com.emorocho.banca_backend.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long>, JpaSpecificationExecutor<Cliente> {

	Optional<Cliente> findByIdAndDeletedFalse(Long id);

	Optional<Cliente> findByClienteIdIgnoreCaseAndDeletedFalse(String clienteId);

	boolean existsByClienteIdIgnoreCaseAndDeletedFalse(String clienteId);

	boolean existsByClienteIdIgnoreCaseAndDeletedFalseAndIdNot(String clienteId, Long id);

	boolean existsByIdentificacionAndDeletedFalse(String identificacion);

	boolean existsByIdentificacionAndDeletedFalseAndIdNot(String identificacion, Long id);

	@Query("select c.clienteId from Cliente c where c.clienteId is not null")
	List<String> findAllClienteIds();
}
