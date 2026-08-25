package com.torresalarcon.backend.service;

import com.torresalarcon.backend.dto.*;
import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Service @RequiredArgsConstructor
public class ClienteService {
    private final ClienteRepository repository;

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar(String buscar) {
        String filtro = limpiar(buscar);
        return repository.findAll().stream()
                .filter(c -> filtro == null || coincide(c, filtro.toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(Cliente::getId).reversed())
                .map(ClienteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) { return ClienteResponse.from(buscar(id)); }

    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        String numero = validarDocumento(request.tipoDocumento(), request.numeroDocumento());
        validarDuplicado(numero, null);
        Cliente cliente = new Cliente();
        aplicar(cliente, request, numero); cliente.setActivo(true);
        return ClienteResponse.from(repository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscar(id);
        String numero = validarDocumento(request.tipoDocumento(), request.numeroDocumento());
        validarDuplicado(numero, id); aplicar(cliente, request, numero);
        return ClienteResponse.from(repository.save(cliente));
    }

    @Transactional
    public ClienteResponse cambiarEstado(Long id, boolean activo) {
        Cliente cliente = buscar(id); cliente.setActivo(activo);
        return ClienteResponse.from(repository.save(cliente));
    }

    private void aplicar(Cliente c, ClienteRequest r, String numero) {
        c.setTipoDocumento(numero == null ? null : r.tipoDocumento()); c.setNumeroDocumento(numero);
        c.setRazonSocial(r.razonSocial().trim()); c.setNombreComercial(limpiar(r.nombreComercial()));
        c.setDireccion(limpiar(r.direccion())); c.setTelefono(limpiar(r.telefono()));
        c.setCorreo(limpiar(r.correo())); c.setContacto(limpiar(r.contacto()));
    }

    private String validarDocumento(TipoDocumentoCliente tipo, String value) {
        String numero = limpiar(value);
        if (tipo == null && numero == null) return null;
        if (tipo == null || numero == null) throw badRequest("Tipo y número de documento deben informarse juntos");
        boolean valido = switch (tipo) {
            case RUC -> numero.matches("[0-9]{11}");
            case DNI -> numero.matches("[0-9]{8}");
            case CE -> numero.matches("[A-Za-z0-9-]{6,20}");
            case OTRO -> numero.length() <= 30;
        };
        if (!valido) throw badRequest("Número de documento inválido para " + tipo.name());
        return numero.toUpperCase(Locale.ROOT);
    }

    private void validarDuplicado(String numero, Long id) {
        if (numero == null) return;
        boolean existe = id == null ? repository.existsByNumeroDocumento(numero) : repository.existsByNumeroDocumentoAndIdNot(numero, id);
        if (existe) throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un cliente con ese número de documento");
    }

    private Cliente buscar(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }
    private boolean coincide(Cliente c, String filtro) {
        return contiene(c.getRazonSocial(), filtro) || contiene(c.getNombreComercial(), filtro)
                || contiene(c.getNumeroDocumento(), filtro) || contiene(c.getTelefono(), filtro);
    }
    private boolean contiene(String value, String filtro) { return value != null && value.toLowerCase(Locale.ROOT).contains(filtro); }
    private String limpiar(String value) { return value == null || value.trim().isEmpty() ? null : value.trim(); }
    private ResponseStatusException badRequest(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
}
