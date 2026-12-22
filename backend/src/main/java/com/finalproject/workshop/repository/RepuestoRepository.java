package com.finalproject.workshop.repository;

import com.finalproject.workshop.entity.Repuesto;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;

public interface RepuestoRepository extends JpaRepository<Repuesto, Long> {

    boolean existsByCodigoIgnoreCaseAndIdNot(String valor, Long id);

    boolean existsByCodigoIgnoreCase(String valor);

    @Query("select r from Repuesto r where (:buscar = '' or lower(r.nombre) like lower(concat('%',:buscar,'%')) or lower(r.codigo) like lower(concat('%',:buscar,'%'))) and (:categoria = '' or lower(r.categoria)=lower(:categoria)) and (:bajo=false or r.stock < r.stockMinimo)")
    Page<Repuesto> filtrar(@Param("buscar") String buscar, @Param("categoria") String categoria, @Param("bajo") boolean bajo, Pageable p);
}