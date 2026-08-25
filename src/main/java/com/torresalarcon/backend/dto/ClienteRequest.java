package com.torresalarcon.backend.dto;

import com.torresalarcon.backend.entity.TipoDocumentoCliente;
import jakarta.validation.constraints.*;

public record ClienteRequest(
        TipoDocumentoCliente tipoDocumento,
        @Size(max = 30) String numeroDocumento,
        @NotBlank(message = "La razón social o nombre es obligatorio") @Size(max = 255) String razonSocial,
        @Size(max = 255) String nombreComercial,
        @Size(max = 500) String direccion,
        @Size(max = 50) String telefono,
        @Email(message = "El correo no tiene un formato válido") @Size(max = 255) String correo,
        @Size(max = 255) String contacto
) {}
