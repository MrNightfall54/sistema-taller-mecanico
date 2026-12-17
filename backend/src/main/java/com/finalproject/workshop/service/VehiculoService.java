package com.finalproject.workshop.service;

import com.finalproject.workshop.dto.*;
import com.finalproject.workshop.entity.*;
import com.finalproject.workshop.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.Year;
import java.util.List;

@Service
@Transactional
public class VehiculoService {
    private final VehiculoRepository repo;
    private final ClienteRepository clientes;

    public VehiculoService(VehiculoRepository repo, ClienteRepository clientes) {
        this.repo = repo;
        this.clientes = clientes;
    }

    private Vehiculo buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehiculo no existe"));
    }

    private VehiculoResponse respuesta(Vehiculo e) {
        return new VehiculoResponse(e.getId(), e.getCliente().getId(), e.getCliente().getNombres(), e.getPlaca(), e.getMarca(), e.getModelo(), e.getAnio(), e.getColor(), e.getCombustible());
    }

    private String txt(String s) {
        return s == null ? "" : s.trim();
    }

    @Transactional(readOnly = true)
    public Page<VehiculoResponse> listar(String placa, Pageable p) {
        return repo.findByPlacaContainingIgnoreCase(txt(placa), p).map(this::respuesta);
    }

    @Transactional(readOnly = true)
    public VehiculoResponse obtener(Long id) {
        return respuesta(buscar(id));
    }

    private void aplicar(Vehiculo e, VehiculoRequest r) {
        String valor = r.placa().trim().toUpperCase(java.util.Locale.ROOT);
        if (!valor.matches("[A-Z0-9]{2,4}-?[A-Z0-9]{2,4}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Placa inválida");
        if (r.anio() != null && r.anio() > Year.now().getValue())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Año futuro");
        e.setCliente(clientes.findById(r.clienteId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no existe")));
        if (e.getId() == null ? repo.existsByPlacaIgnoreCase(valor) : repo.existsByPlacaIgnoreCaseAndIdNot(valor, e.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "placa duplicado");
        e.setPlaca(valor);
        e.setMarca(r.marca());
        e.setModelo(r.modelo());
        e.setAnio(r.anio());
        e.setColor(r.color());
        e.setCombustible(r.combustible());
    }

    @Transactional(readOnly = true)
    public List<VehiculoResponse> listarPorCliente(Long clienteId) {
        if (!clientes.existsById(clienteId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no existe");
        }
        return repo.findByClienteId(clienteId).stream().map(this::respuesta).toList();
    }

    public VehiculoResponse crear(VehiculoRequest r) {
        Vehiculo e = new Vehiculo();
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public VehiculoResponse actualizar(Long id, VehiculoRequest r) {
        Vehiculo e = buscar(id);
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public void eliminar(Long id) {
        repo.delete(buscar(id));
        repo.flush();
    }
}