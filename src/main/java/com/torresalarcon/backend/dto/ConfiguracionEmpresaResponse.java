package com.torresalarcon.backend.dto;

import com.torresalarcon.backend.entity.ConfiguracionEmpresa;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConfiguracionEmpresaResponse(Long id, String razonSocial, String nombreComercial, String ruc,
        String direccion, String telefono, String whatsapp, String correo, String logoUrl,
        String bancoNombre, String cuentaSoles, String cciSoles, String cuentaDolares, String cciDolares,
        String monedaPredeterminada, BigDecimal igvPorcentaje, Integer validezCotizacionDias,
        LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static ConfiguracionEmpresaResponse from(ConfiguracionEmpresa c) {
        return new ConfiguracionEmpresaResponse(c.getId(), c.getRazonSocial(), c.getNombreComercial(), c.getRuc(),
                c.getDireccion(), c.getTelefono(), c.getWhatsapp(), c.getCorreo(), c.getLogoUrl(),
                c.getBancoNombre(), c.getCuentaSoles(), c.getCciSoles(), c.getCuentaDolares(), c.getCciDolares(),
                c.getMonedaPredeterminada(), c.getIgvPorcentaje(), c.getValidezCotizacionDias(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
