package com.torresalarcon.backend.controller;

import com.torresalarcon.backend.dto.*;
import com.torresalarcon.backend.service.ConfiguracionEmpresaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/configuracion-empresa") @RequiredArgsConstructor
public class ConfiguracionEmpresaController {
    private final ConfiguracionEmpresaService service;
    @GetMapping public ConfiguracionEmpresaResponse obtener() { return service.obtener(); }
    @PutMapping public ConfiguracionEmpresaResponse actualizar(@Valid @RequestBody ConfiguracionEmpresaRequest request) { return service.actualizar(request); }
}
