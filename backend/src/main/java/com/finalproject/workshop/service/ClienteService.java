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
public class ClienteService {

    private final ClienteRepository repo;

    private final VehiculoRepository vehiculos;

    public ClienteService(ClienteRepository repo, VehiculoRepository vehiculos) {
        this.repo = repo;
        this.vehiculos = vehiculos;
    }

    private Cliente buscar(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no existe"));
    }

    private ClienteResponse respuesta(Cliente e) {
        return new ClienteResponse(e.getId(), e.getTipoDocumento(), e.getNumeroDocumento(), e.getNombres(), e.getTelefono(), e.getCorreo(), e.getDireccion());
    }

    private String txt(String s) {
        return s == null ? "" : s.trim();
    }

    @Transactional(readOnly = true)
    public Page<ClienteResponse> listar(String buscar, Pageable p) {
        return repo.findByNombresContainingIgnoreCaseOrNumeroDocumentoContainingIgnoreCase(txt(buscar), txt(buscar), p).map(this::respuesta);
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return respuesta(buscar(id));
    }

    private void aplicar(Cliente e, ClienteRequest r) {
        String valor = r.numeroDocumento().trim();
        if (r.tipoDocumento().trim().equalsIgnoreCase("DNI") && !valor.matches("[0-9]{8}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "DNI debe tener 8 dígitos");
        if (e.getId() == null ? repo.existsByNumeroDocumentoIgnoreCase(valor) : repo.existsByNumeroDocumentoIgnoreCaseAndIdNot(valor, e.getId()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "numeroDocumento duplicado");
        e.setTipoDocumento(r.tipoDocumento());
        e.setNumeroDocumento(valor);
        e.setNombres(r.nombres());
        e.setTelefono(r.telefono());
        e.setCorreo(r.correo());
        e.setDireccion(r.direccion());
    }

    public ClienteResponse crear(ClienteRequest r) {
        Cliente e = new Cliente();
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public ClienteResponse actualizar(Long id, ClienteRequest r) {
        Cliente e = buscar(id);
        aplicar(e, r);
        return respuesta(repo.saveAndFlush(e));
    }

    public void eliminar(Long id) {
        Cliente e = buscar(id);
        if (vehiculos.existsByClienteId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cliente tiene vehículos asociados");
        }
        repo.delete(e);
        repo.flush();
    }
}