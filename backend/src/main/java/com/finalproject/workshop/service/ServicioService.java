package com.finalproject.workshop.service;

import com.finalproject.workshop.dto.ServicioRequest;
import com.finalproject.workshop.dto.ServicioResponse;
import com.finalproject.workshop.entity.Servicio;
import com.finalproject.workshop.repository.ServicioRepository;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ServicioService {

    private final ServicioRepository repo;

    public ServicioService(ServicioRepository repo) {
        this.repo = repo;
    }

    private Servicio buscar(Integer id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no existe"));
    }

    private ServicioResponse respuesta(Servicio e) {
        return new ServicioResponse(e.getId(), e.getNombre(), e.getDescripcion(), e.getPrecioBase(), e.getActivo());
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> listar(String buscar) {
        return repo.findByActivoTrueAndNombreContainingIgnoreCaseOrderByNombreAsc(buscar == null ? "" : buscar.trim()).stream().map(this::respuesta).toList();
    }

    private void aplicar(Servicio e, ServicioRequest r) {
        String nombre = r.nombre().trim();
        if (e.getId() == null ? repo.existsByNombreIgnoreCase(nombre) : repo.existsByNombreIgnoreCaseAndIdNot(nombre, e.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Nombre de servicio duplicado");
        }
        e.setNombre(nombre);
        e.setDescripcion(r.descripcion());
        e.setPrecioBase(r.precioBase());
    }

    public ServicioResponse crear(ServicioRequest r) {
        Servicio e = new Servicio();
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public ServicioResponse actualizar(Integer id, ServicioRequest r) {
        Servicio e = buscar(id);
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public void desactivar(Integer id) {
        Servicio e = buscar(id);
        e.setActivo(false);
        repo.saveAndFlush(e);
    }
}