package com.torresalarcon.backend.dto;

import com.torresalarcon.backend.entity.*;
import java.time.LocalDateTime;

public record ClienteResponse(Long id, TipoDocumentoCliente tipoDocumento, String numeroDocumento,
        String razonSocial, String nombreComercial, String direccion, String telefono, String correo,
        String contacto, boolean activo, LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static ClienteResponse from(Cliente c) {
        return new ClienteResponse(c.getId(), c.getTipoDocumento(), c.getNumeroDocumento(), c.getRazonSocial(),
                c.getNombreComercial(), c.getDireccion(), c.getTelefono(), c.getCorreo(), c.getContacto(),
                c.isActivo(), c.getCreatedAt(), c.getUpdatedAt());
    }
}
