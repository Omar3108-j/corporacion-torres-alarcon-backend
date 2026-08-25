package com.torresalarcon.backend.service;

import com.torresalarcon.backend.dto.*;
import com.torresalarcon.backend.entity.ConfiguracionEmpresa;
import com.torresalarcon.backend.repository.ConfiguracionEmpresaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service @RequiredArgsConstructor
public class ConfiguracionEmpresaService {
    private static final long CONFIGURACION_ID = 1L;
    private final ConfiguracionEmpresaRepository repository;

    @Transactional
    public ConfiguracionEmpresaResponse obtener() { return ConfiguracionEmpresaResponse.from(buscarUnica()); }

    @Transactional
    public ConfiguracionEmpresaResponse actualizar(ConfiguracionEmpresaRequest request) {
        ConfiguracionEmpresa c = buscarUnica();
        c.setRazonSocial(limpiar(request.razonSocial())); c.setNombreComercial(limpiar(request.nombreComercial()));
        c.setRuc(limpiar(request.ruc())); c.setDireccion(limpiar(request.direccion()));
        c.setTelefono(limpiar(request.telefono())); c.setWhatsapp(limpiar(request.whatsapp()));
        c.setCorreo(limpiar(request.correo()));
        c.setBancoNombre(limpiar(request.bancoNombre())); c.setCuentaSoles(limpiar(request.cuentaSoles()));
        c.setCciSoles(limpiar(request.cciSoles())); c.setCuentaDolares(limpiar(request.cuentaDolares()));
        c.setCciDolares(limpiar(request.cciDolares()));
        if (request.logoUrl() != null) c.setLogoUrl(limpiar(request.logoUrl()));
        c.setMonedaPredeterminada(request.monedaPredeterminada().trim().toUpperCase());
        c.setIgvPorcentaje(request.igvPorcentaje()); c.setValidezCotizacionDias(request.validezCotizacionDias());
        return ConfiguracionEmpresaResponse.from(repository.save(c));
    }

    private ConfiguracionEmpresa buscarUnica() {
        return repository.findById(CONFIGURACION_ID).orElseGet(() -> repository.save(ConfiguracionEmpresa.builder()
                .id(CONFIGURACION_ID).monedaPredeterminada("PEN").igvPorcentaje(new BigDecimal("18.00"))
                .validezCotizacionDias(7).build()));
    }
    private String limpiar(String value) { return value == null || value.trim().isEmpty() ? null : value.trim(); }
}
