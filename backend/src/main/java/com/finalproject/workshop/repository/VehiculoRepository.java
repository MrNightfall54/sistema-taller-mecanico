package com.finalproject.workshop.repository;

import com.finalproject.workshop.entity.Vehiculo;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;

import java.util.List;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    Page<Vehiculo> findByPlacaContainingIgnoreCase(String placa, Pageable p);

    boolean existsByPlacaIgnoreCaseAndIdNot(String valor, Long id);

    boolean existsByPlacaIgnoreCase(String valor);

    boolean existsByClienteId(Long id);

    List<Vehiculo> findByClienteId(Long id);
}