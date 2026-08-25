package com.torresalarcon.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cotizaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codigo;

    private String cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    @JsonIgnore
    private Cliente clienteMaestro;

    @Transient
    @JsonIgnore
    private Long clienteIdSolicitud;

    @Transient
    @JsonIgnore
    private Long cotizacionOrigenId;

    private String ruc;

    private String telefono;

    private String correo;

    @Column(columnDefinition = "TEXT")
    private String direccion;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    private BigDecimal subtotal;

    private BigDecimal igv;

    private BigDecimal total;

    @Column(name = "validez_dias")
    private Integer validezDias;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "igv_porcentaje", precision = 5, scale = 2)
    private BigDecimal igvPorcentaje;

    @Column(name = "modo_igv", length = 32)
    private String modoIgv;

    @Column(name = "descuento_general_porcentaje", precision = 5, scale = 2)
    private BigDecimal descuentoGeneralPorcentaje;

    @Column(name = "forma_pago")
    private String formaPago;

    @Column(name = "tiempo_entrega")
    private String tiempoEntrega;

    @Column(name = "lugar_entrega", length = 500)
    private String lugarEntrega;

    @Builder.Default
    private String estado = "GENERADA";

    /* Quotation PDF display options V1 */
    @Builder.Default
    @Column(length = 3)
    private String moneda = "PEN";

    @Builder.Default
    @Column(name = "mostrar_detalle_igv_pdf")
    private Boolean mostrarDetalleIgvPdf = true;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @OneToMany(mappedBy = "cotizacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CotizacionDetalle> detalles = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (fechaCreacion == null) fechaCreacion = LocalDateTime.now();
        aplicarDefaults();
    }

    @PreUpdate
    public void preUpdate() {
        aplicarDefaults();
    }

    private void aplicarDefaults() {
        if (estado == null) estado = "GENERADA";
        if (subtotal == null) subtotal = BigDecimal.ZERO;
        if (igv == null) igv = BigDecimal.ZERO;
        if (total == null) total = BigDecimal.ZERO;
        if (moneda == null || moneda.trim().isEmpty()) {
            moneda = "PEN";
        } else {
            moneda = moneda.trim().toUpperCase();
        }
        if (!"USD".equals(moneda)) moneda = "PEN";
        if (mostrarDetalleIgvPdf == null) mostrarDetalleIgvPdf = true;
        if (validezDias == null) validezDias = 7;
        if (igvPorcentaje == null) igvPorcentaje = new BigDecimal("18.00");
        if (modoIgv == null) modoIgv = "PRECIOS_INCLUYEN_IGV";
        if (descuentoGeneralPorcentaje == null) descuentoGeneralPorcentaje = BigDecimal.ZERO;
    }

    @JsonProperty("clienteId")
    public Long getClienteId() {
        return clienteMaestro != null ? clienteMaestro.getId() : clienteIdSolicitud;
    }

    @JsonProperty("clienteId")
    public void setClienteId(Long clienteId) {
        this.clienteIdSolicitud = clienteId;
    }

    @JsonProperty("clienteNombre")
    public String getClienteNombre() {
        return clienteMaestro != null ? clienteMaestro.getRazonSocial() : null;
    }

    @JsonProperty("cotizacionOrigenId")
    public Long getCotizacionOrigenId() { return cotizacionOrigenId; }

    @JsonProperty("cotizacionOrigenId")
    public void setCotizacionOrigenId(Long cotizacionOrigenId) { this.cotizacionOrigenId = cotizacionOrigenId; }
}
