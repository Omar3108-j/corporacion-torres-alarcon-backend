package com.torresalarcon.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name = "clientes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Enumerated(EnumType.STRING) @Column(name = "tipo_documento", length = 20) private TipoDocumentoCliente tipoDocumento;
    @Column(name = "numero_documento", unique = true, length = 30) private String numeroDocumento;
    @Column(name = "razon_social", nullable = false) private String razonSocial;
    @Column(name = "nombre_comercial") private String nombreComercial;
    @Column(length = 500) private String direccion;
    @Column(length = 50) private String telefono;
    private String correo;
    private String contacto;
    @Column(nullable = false) private boolean activo;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @PrePersist void prePersist() { LocalDateTime now = LocalDateTime.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
}
