package com.torresalarcon.backend.controller;

import com.torresalarcon.backend.entity.Cotizacion;
import com.torresalarcon.backend.entity.CotizacionDetalle;
import com.torresalarcon.backend.repository.CotizacionRepository;
import com.torresalarcon.backend.repository.ClienteRepository;
import com.torresalarcon.backend.entity.Cliente;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import com.torresalarcon.backend.service.PdfCotizacionService;
import com.torresalarcon.backend.service.CotizacionService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/cotizaciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class CotizacionController {

    private final CotizacionRepository cotizacionRepository;
    private final PdfCotizacionService pdfCotizacionService;
    private final ClienteRepository clienteRepository;
    private final CotizacionService cotizacionService;

    @GetMapping
    public List<Cotizacion> listar(@RequestParam(required = false) Long clienteId) {
        return (clienteId == null ? cotizacionRepository.findAll() : cotizacionRepository.findAllByClienteMaestroId(clienteId))
                .stream()
                .sorted((a, b) -> b.getId().compareTo(a.getId()))
                .toList();
    }

    @PostMapping
    public Cotizacion crear(@RequestBody Cotizacion cotizacion) {
        aplicarClienteAlCrear(cotizacion);
        if (cotizacion.getCliente() == null || cotizacion.getCliente().trim().isEmpty()) {
            cotizacion.setCliente("CLIENTE VARIOS");
        }
        BigDecimal subtotal = BigDecimal.ZERO;

        if (cotizacion.getDetalles() != null) {
            for (CotizacionDetalle detalle : cotizacion.getDetalles()) {
                detalle.setCotizacion(cotizacion);

                BigDecimal cantidad = detalle.getCantidad() != null ? detalle.getCantidad() : BigDecimal.ONE;
                BigDecimal precio = detalle.getPrecioUnitario() != null ? detalle.getPrecioUnitario() : BigDecimal.ZERO;

                BigDecimal totalLinea = cantidad.multiply(precio);
                detalle.setTotal(totalLinea);
                subtotal = subtotal.add(totalLinea);

                /* Catalog quotation items V1: la cotización conserva descripción/precio sin crear productos internos. */
            }
        }

        BigDecimal total = subtotal;
        BigDecimal subtotalSinIgv = total.divide(new BigDecimal("1.18"), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(subtotalSinIgv);

        cotizacion.setSubtotal(subtotalSinIgv);
        cotizacion.setIgv(igv);
        cotizacion.setTotal(total);
        cotizacion.setEstado("GENERADA");
        cotizacion.setMoneda(normalizarMoneda(cotizacion.getMoneda()));
        cotizacion.setMostrarDetalleIgvPdf(
                cotizacion.getMostrarDetalleIgvPdf() != null
                        ? cotizacion.getMostrarDetalleIgvPdf()
                        : true
        );

        return cotizacionService.crear(cotizacion);
    }
    @GetMapping("/{id}/pdf")
    public ResponseEntity<InputStreamResource> descargarPdf(@PathVariable Long id) {
        Cotizacion cotizacion = cotizacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        InputStreamResource resource = new InputStreamResource(
                pdfCotizacionService.generarPdf(cotizacion)
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"Cotizacion_" + (cotizacion.getCodigo() == null ? id : cotizacion.getCodigo()) + ".pdf\""
                )
                .contentType(MediaType.APPLICATION_PDF)
                .body(resource);
    }

    @GetMapping("/{id}")
    public Cotizacion obtenerPorId(@PathVariable Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));
    }
    /* Persist quotation status V1 */
    @PatchMapping("/{id}/estado")
    public Cotizacion actualizarEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        if (estado == null || estado.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado es obligatorio");
        }
        estado = estado.trim().toUpperCase();
        if (!java.util.Set.of("GENERADA", "ENVIADA", "APROBADA", "RECHAZADA", "ANULADA").contains(estado)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Estado de cotización no válido");
        }

        Cotizacion cotizacion = cotizacionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cotización no encontrada"
                ));

        cotizacion.setEstado(estado);
        return cotizacionRepository.save(cotizacion);
    }

    @PutMapping("/{id}")
    public Cotizacion actualizar(@PathVariable Long id, @RequestBody Cotizacion cotizacionActualizada) {
        Cotizacion cotizacion = cotizacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        aplicarClienteAlActualizar(cotizacion, cotizacionActualizada);
        cotizacion.setObservaciones(cotizacionActualizada.getObservaciones());
        Integer validezAnterior = cotizacion.getValidezDias();
        Integer nuevaValidez = cotizacionActualizada.getValidezDias() != null ? cotizacionActualizada.getValidezDias() : validezAnterior;
        cotizacion.setValidezDias(nuevaValidez);
        if (!Objects.equals(validezAnterior, nuevaValidez) && cotizacion.getFechaCreacion() != null) {
            cotizacion.setFechaVencimiento(cotizacion.getFechaCreacion().toLocalDate().plusDays(nuevaValidez));
        } else if (cotizacionActualizada.getFechaVencimiento() != null) {
            cotizacion.setFechaVencimiento(cotizacionActualizada.getFechaVencimiento());
        }
        cotizacion.setIgvPorcentaje(cotizacionActualizada.getIgvPorcentaje() != null ? cotizacionActualizada.getIgvPorcentaje() : cotizacion.getIgvPorcentaje());
        cotizacion.setModoIgv(cotizacionActualizada.getModoIgv() != null ? cotizacionActualizada.getModoIgv() : cotizacion.getModoIgv());
        cotizacion.setDescuentoGeneralPorcentaje(cotizacionActualizada.getDescuentoGeneralPorcentaje() != null ? cotizacionActualizada.getDescuentoGeneralPorcentaje() : cotizacion.getDescuentoGeneralPorcentaje());
        cotizacion.setFormaPago(cotizacionActualizada.getFormaPago());
        cotizacion.setTiempoEntrega(cotizacionActualizada.getTiempoEntrega());
        cotizacion.setLugarEntrega(cotizacionActualizada.getLugarEntrega());
        /* Quotation PDF display options V1 */
        cotizacion.setMoneda(normalizarMoneda(
                cotizacionActualizada.getMoneda(),
                cotizacion.getMoneda()
        ));
        cotizacion.setMostrarDetalleIgvPdf(
                cotizacionActualizada.getMostrarDetalleIgvPdf() != null
                        ? cotizacionActualizada.getMostrarDetalleIgvPdf()
                        : cotizacion.getMostrarDetalleIgvPdf()
        );

        cotizacion.getDetalles().clear();

        BigDecimal total = BigDecimal.ZERO;

        if (cotizacionActualizada.getDetalles() != null) {
            for (CotizacionDetalle detalle : cotizacionActualizada.getDetalles()) {
                detalle.setCotizacion(cotizacion);

                BigDecimal cantidad = detalle.getCantidad() != null ? detalle.getCantidad() : BigDecimal.ONE;
                BigDecimal precio = detalle.getPrecioUnitario() != null ? detalle.getPrecioUnitario() : BigDecimal.ZERO;

                BigDecimal totalLinea = cantidad.multiply(precio);
                detalle.setTotal(totalLinea);

                total = total.add(totalLinea);

                /* Catalog quotation items V1: la cotización conserva descripción/precio sin crear productos internos. */

                cotizacion.getDetalles().add(detalle);
            }
        }

        BigDecimal subtotalSinIgv = total.divide(new BigDecimal("1.18"), 2, java.math.RoundingMode.HALF_UP);
        BigDecimal igv = total.subtract(subtotalSinIgv);

        cotizacion.setSubtotal(subtotalSinIgv);
        cotizacion.setIgv(igv);
        cotizacion.setTotal(total);

        return cotizacionService.actualizar(cotizacion);
    }

    private String normalizarMoneda(String moneda) {
        return "USD".equalsIgnoreCase(moneda != null ? moneda.trim() : "")
                ? "USD"
                : "PEN";
    }

    private String normalizarMoneda(String moneda, String monedaActual) {
        return moneda == null
                ? normalizarMoneda(monedaActual)
                : normalizarMoneda(moneda);
    }

    private void aplicarClienteAlCrear(Cotizacion cotizacion) {
        Long clienteId = cotizacion.getClienteId();
        if (cotizacion.getCotizacionOrigenId() != null) {
            Cotizacion origen = cotizacionRepository.findById(cotizacion.getCotizacionOrigenId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cotización origen no encontrada"));
            if (!java.util.Objects.equals(origen.getClienteId(), clienteId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente no coincide con la cotización origen");
            }
            cotizacion.setClienteMaestro(origen.getClienteMaestro());
            copiarSnapshot(origen, cotizacion);
            return;
        }
        if (clienteId != null) {
            Cliente cliente = clienteActivo(clienteId);
            cotizacion.setClienteMaestro(cliente);
            copiarSnapshot(cliente, cotizacion);
        }
    }

    private void aplicarClienteAlActualizar(Cotizacion destino, Cotizacion request) {
        Long clienteActualId = destino.getClienteId();
        Long clienteNuevoId = request.getClienteId();
        if (java.util.Objects.equals(clienteActualId, clienteNuevoId) && clienteActualId != null) return;
        if (clienteNuevoId != null) {
            Cliente cliente = clienteActivo(clienteNuevoId);
            destino.setClienteMaestro(cliente);
            copiarSnapshot(cliente, destino);
            return;
        }
        destino.setClienteMaestro(null);
        destino.setCliente(request.getCliente() == null || request.getCliente().trim().isEmpty() ? "CLIENTE VARIOS" : request.getCliente());
        destino.setRuc(request.getRuc()); destino.setTelefono(request.getTelefono());
        destino.setCorreo(request.getCorreo()); destino.setDireccion(request.getDireccion());
    }

    private Cliente clienteActivo(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cliente no encontrado"));
        if (!cliente.isActivo()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El cliente está inactivo");
        return cliente;
    }

    private void copiarSnapshot(Cliente origen, Cotizacion destino) {
        destino.setCliente(origen.getRazonSocial()); destino.setRuc(origen.getNumeroDocumento());
        destino.setTelefono(origen.getTelefono()); destino.setCorreo(origen.getCorreo()); destino.setDireccion(origen.getDireccion());
    }

    private void copiarSnapshot(Cotizacion origen, Cotizacion destino) {
        destino.setCliente(origen.getCliente()); destino.setRuc(origen.getRuc()); destino.setTelefono(origen.getTelefono());
        destino.setCorreo(origen.getCorreo()); destino.setDireccion(origen.getDireccion());
    }

}
