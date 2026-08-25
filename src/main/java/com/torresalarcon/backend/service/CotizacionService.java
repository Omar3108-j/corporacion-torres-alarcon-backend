package com.torresalarcon.backend.service;

import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.*;
import java.time.*;

@Service
@RequiredArgsConstructor
public class CotizacionService {
    public static final String INCLUYE_IGV = "PRECIOS_INCLUYEN_IGV";
    public static final String MAS_IGV = "PRECIOS_MAS_IGV";
    private final CotizacionRepository cotizacionRepository;
    private final ConfiguracionEmpresaRepository configuracionRepository;

    @Transactional
    public Cotizacion crear(Cotizacion cotizacion) {
        ConfiguracionEmpresa config = configuracionRepository.findById(1L).orElse(null);
        cotizacion.setFechaCreacion(LocalDateTime.now());
        if (cotizacion.getValidezDias() == null) cotizacion.setValidezDias(config != null ? config.getValidezCotizacionDias() : 7);
        if (cotizacion.getIgvPorcentaje() == null) cotizacion.setIgvPorcentaje(config != null ? config.getIgvPorcentaje() : new BigDecimal("18.00"));
        if (cotizacion.getMoneda() == null || cotizacion.getMoneda().isBlank()) cotizacion.setMoneda(config != null ? config.getMonedaPredeterminada() : "PEN");
        normalizarCabecera(cotizacion);
        cotizacion.setFechaVencimiento(cotizacion.getFechaCreacion().toLocalDate().plusDays(cotizacion.getValidezDias()));
        cotizacion.setEstado("GENERADA");
        recalcular(cotizacion);
        Cotizacion guardada = cotizacionRepository.save(cotizacion);
        if (guardada.getCodigo() == null || guardada.getCodigo().isBlank()) guardada.setCodigo(String.format("COT-%06d", guardada.getId()));
        return cotizacionRepository.save(guardada);
    }

    @Transactional
    public Cotizacion actualizar(Cotizacion cotizacion) {
        normalizarCabecera(cotizacion);
        if (cotizacion.getFechaVencimiento() == null && cotizacion.getFechaCreacion() != null)
            cotizacion.setFechaVencimiento(cotizacion.getFechaCreacion().toLocalDate().plusDays(cotizacion.getValidezDias()));
        recalcular(cotizacion);
        return cotizacionRepository.save(cotizacion);
    }

    public void recalcular(Cotizacion cotizacion) {
        BigDecimal sumaNetos = BigDecimal.ZERO;
        if (cotizacion.getDetalles() != null) for (CotizacionDetalle d : cotizacion.getDetalles()) {
            d.setCotizacion(cotizacion);
            BigDecimal cantidad = nvl(d.getCantidad(), BigDecimal.ONE);
            if (cantidad.compareTo(BigDecimal.ZERO) <= 0)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero.");
            BigDecimal precio = nvl(d.getPrecioUnitario(), BigDecimal.ZERO);
            BigDecimal porcentaje = porcentaje(d.getDescuentoPorcentaje(), "Descuento por línea");
            BigDecimal bruto = cantidad.multiply(precio).setScale(2, RoundingMode.HALF_UP);
            BigDecimal descuento = bruto.multiply(porcentaje).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            BigDecimal neto = bruto.subtract(descuento).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            d.setCantidad(cantidad); d.setPrecioUnitario(precio); d.setDescuentoPorcentaje(porcentaje);
            d.setBruto(bruto); d.setDescuento(descuento); d.setTotal(neto); sumaNetos = sumaNetos.add(neto);
        }
        BigDecimal descuentoGeneral = sumaNetos.multiply(porcentaje(cotizacion.getDescuentoGeneralPorcentaje(), "Descuento general"))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal base = sumaNetos.subtract(descuentoGeneral).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal tasa = cotizacion.getIgvPorcentaje().divide(new BigDecimal("100"), 8, RoundingMode.HALF_UP);
        BigDecimal subtotal, igv, total;
        if (MAS_IGV.equals(cotizacion.getModoIgv())) {
            subtotal = base; igv = subtotal.multiply(tasa).setScale(2, RoundingMode.HALF_UP); total = subtotal.add(igv);
        } else {
            total = base; subtotal = total.divide(BigDecimal.ONE.add(tasa), 2, RoundingMode.HALF_UP); igv = total.subtract(subtotal);
        }
        cotizacion.setSubtotal(subtotal); cotizacion.setIgv(igv); cotizacion.setTotal(total.setScale(2, RoundingMode.HALF_UP));
    }

    private void normalizarCabecera(Cotizacion c) {
        c.setValidezDias(c.getValidezDias() == null || c.getValidezDias() < 0 ? 7 : c.getValidezDias());
        c.setIgvPorcentaje(porcentaje(c.getIgvPorcentaje(), "IGV"));
        c.setDescuentoGeneralPorcentaje(porcentaje(c.getDescuentoGeneralPorcentaje(), "Descuento general"));
        c.setModoIgv(MAS_IGV.equals(c.getModoIgv()) ? MAS_IGV : INCLUYE_IGV);
        c.setMoneda("USD".equalsIgnoreCase(c.getMoneda()) ? "USD" : "PEN");
    }
    private BigDecimal porcentaje(BigDecimal value, String campo) {
        BigDecimal result = nvl(value, BigDecimal.ZERO);
        if (result.compareTo(BigDecimal.ZERO) < 0 || result.compareTo(new BigDecimal("100")) > 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, campo + " debe estar entre 0 y 100");
        return result.setScale(2, RoundingMode.HALF_UP);
    }
    private BigDecimal nvl(BigDecimal value, BigDecimal fallback) { return value == null ? fallback : value; }
}
