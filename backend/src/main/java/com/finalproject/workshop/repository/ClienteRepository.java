package com.finalproject.workshop.repository;
import com.finalproject.workshop.entity.Cliente;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import java.util.List;
public interface ClienteRepository extends JpaRepository<Cliente,Long> {
Page<Cliente> findByNombresContainingIgnoreCaseOrNumeroDocumentoContainingIgnoreCase(String nombre,String documento,Pageable p);
 boolean existsByNumeroDocumentoIgnoreCaseAndIdNot(String valor,Long id); boolean existsByNumeroDocumentoIgnoreCase(String valor);
}