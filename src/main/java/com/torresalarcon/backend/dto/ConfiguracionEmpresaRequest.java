package com.torresalarcon.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ConfiguracionEmpresaRequest(
        @Size(max = 255) String razonSocial,
        @Size(max = 255) String nombreComercial,
        @Pattern(regexp = "^$|^[0-9]{11}$", message = "El RUC debe contener 11 dígitos") String ruc,
        @Size(max = 500) String direccion,
        @Size(max = 50) String telefono,
        @Size(max = 50) String whatsapp,
        @Email(message = "El correo no tiene un formato válido") @Size(max = 255) String correo,
        @Size(max = 100) String bancoNombre,
        @Size(max = 100) String cuentaSoles,
        @Size(max = 100) String cciSoles,
        @Size(max = 100) String cuentaDolares,
        @Size(max = 100) String cciDolares,
        @Size(max = 500) String logoUrl,
        @NotBlank @Pattern(regexp = "PEN|USD", message = "La moneda debe ser PEN o USD") String monedaPredeterminada,
        @NotNull @DecimalMin(value = "0.00", message = "El IGV no puede ser negativo") BigDecimal igvPorcentaje,
        @NotNull @Positive(message = "La validez de cotización debe ser mayor a cero") Integer validezCotizacionDias
) {}
