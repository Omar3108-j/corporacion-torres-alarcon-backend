package com.torresalarcon.backend.controller;

import com.torresalarcon.backend.dto.*;
import com.torresalarcon.backend.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/clientes") @RequiredArgsConstructor
public class ClienteController {
    private final ClienteService service;
    @GetMapping public List<ClienteResponse> listar(@RequestParam(required = false) String buscar) { return service.listar(buscar); }
    @GetMapping("/{id}") public ClienteResponse obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public ClienteResponse crear(@Valid @RequestBody ClienteRequest request) { return service.crear(request); }
    @PutMapping("/{id}") public ClienteResponse actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest request) { return service.actualizar(id, request); }
    @PatchMapping("/{id}/estado") public ClienteResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody ClienteEstadoRequest request) { return service.cambiarEstado(id, request.activo()); }
}
