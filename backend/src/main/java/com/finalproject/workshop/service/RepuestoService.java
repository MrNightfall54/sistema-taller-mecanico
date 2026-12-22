package com.finalproject.workshop.service;

import com.finalproject.workshop.dto.*;
import com.finalproject.workshop.entity.*;
import com.finalproject.workshop.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@Transactional
public class RepuestoService {

    private final RepuestoRepository repo;

    public RepuestoService(RepuestoRepository repo) {
        this.repo = repo;
    }

    private Repuesto buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Repuesto no existe"));
    }

    private RepuestoResponse respuesta(Repuesto e) {
        return new RepuestoResponse(e.getId(), e.getCodigo(), e.getNombre(), e.getCategoria(), e.getStock(), e.getStockMinimo(), e.getPrecioVenta(), e.getActivo());
    }

    private String txt(String s) {
        return s == null ? "" : s.trim();
    }

    @Transactional(readOnly = true)
    public Page<RepuestoResponse> listar(String buscar, String categoria, boolean stockBajo, Pageable p) {
        return repo.filtrar(txt(buscar), txt(categoria), stockBajo, p).map(this::respuesta);
    }

    @Transactional(readOnly = true)
    public RepuestoResponse obtener(Long id) {
        return respuesta(buscar(id));
    }

    private void aplicar(Repuesto e, RepuestoRequest r) {
        String valor = r.codigo().trim();
        if (e.getId() == null ? repo.existsByCodigoIgnoreCase(valor) : repo.existsByCodigoIgnoreCaseAndIdNot(valor, e.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "codigo duplicado");
        e.setCodigo(valor);
        e.setNombre(r.nombre());
        e.setCategoria(r.categoria());
        e.setStock(r.stock());
        e.setStockMinimo(r.stockMinimo());
        e.setPrecioVenta(r.precioVenta());
    }

    public RepuestoResponse crear(RepuestoRequest r) {
        Repuesto e = new Repuesto();
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public RepuestoResponse actualizar(Long id, RepuestoRequest r) {
        Repuesto e = buscar(id);
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public void desactivar(Long id) {
        Repuesto e = buscar(id);
        e.setActivo(false);
        repo.saveAndFlush(e);
    }
}