package com.torresalarcon.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuracion_empresa")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConfiguracionEmpresa {
    @Id private Long id;
    @Column(name = "razon_social") private String razonSocial;
    @Column(name = "nombre_comercial") private String nombreComercial;
    @Column(length = 11) private String ruc;
    @Column(length = 500) private String direccion;
    @Column(length = 50) private String telefono;
    @Column(length = 50) private String whatsapp;
    private String correo;
    @Column(name = "banco_nombre", length = 100) private String bancoNombre;
    @Column(name = "cuenta_soles", length = 100) private String cuentaSoles;
    @Column(name = "cci_soles", length = 100) private String cciSoles;
    @Column(name = "cuenta_dolares", length = 100) private String cuentaDolares;
    @Column(name = "cci_dolares", length = 100) private String cciDolares;
    @Column(name = "logo_url", length = 500) private String logoUrl;
    @Column(name = "moneda_predeterminada", nullable = false, length = 3) private String monedaPredeterminada;
    @Column(name = "igv_porcentaje", nullable = false, precision = 5, scale = 2) private BigDecimal igvPorcentaje;
    @Column(name = "validez_cotizacion_dias", nullable = false) private Integer validezCotizacionDias;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;

    @PrePersist void prePersist() { LocalDateTime now = LocalDateTime.now(); createdAt = now; updatedAt = now; }
    @PreUpdate void preUpdate() { updatedAt = LocalDateTime.now(); }
}
