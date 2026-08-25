package com.torresalarcon.backend.service;

import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class CotizacionServiceTest {
    @Mock CotizacionRepository repository;
    @Mock ConfiguracionEmpresaRepository configuracionRepository;
    CotizacionService service;
    AtomicLong ids;

    @BeforeEach void setUp() {
        service = new CotizacionService(repository, configuracionRepository); ids = new AtomicLong();
        lenient().when(configuracionRepository.findById(1L)).thenReturn(Optional.of(ConfiguracionEmpresa.builder()
                .id(1L).monedaPredeterminada("PEN").igvPorcentaje(bd("18")).validezCotizacionDias(7).build()));
        lenient().when(repository.save(any())).thenAnswer(inv -> { Cotizacion c = inv.getArgument(0); if (c.getId() == null) c.setId(ids.incrementAndGet()); return c; });
    }

    @Test void incluidoSinDescuentos() { assertMontos(cot("PRECIOS_INCLUYEN_IGV", "18", "0", item("1", "118", "0")), "100.00", "18.00", "118.00"); }
    @Test void incluidoConDescuentoLinea() { assertMontos(cot("PRECIOS_INCLUYEN_IGV", "18", "0", item("1", "118", "10")), "90.00", "16.20", "106.20"); }
    @Test void incluidoConDescuentoGeneral() { assertMontos(cot("PRECIOS_INCLUYEN_IGV", "18", "10", item("1", "118", "0")), "90.00", "16.20", "106.20"); }
    @Test void precioMasIgv() { assertMontos(cot("PRECIOS_MAS_IGV", "18", "0", item("1", "100", "0")), "100.00", "18.00", "118.00"); }
    @Test void masIgvConDescuentos() { assertMontos(cot("PRECIOS_MAS_IGV", "18", "10", item("2", "100", "10")), "162.00", "29.16", "191.16"); }
    @Test void cantidadDecimal() { assertMontos(cot("PRECIOS_MAS_IGV", "18", "0", item("1.5", "10", "0")), "15.00", "2.70", "17.70"); }
    @Test void cantidadCeroEsInvalida() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.recalcular(cot("PRECIOS_MAS_IGV", "18", "0", item("0", "10", "0"))));
        assertEquals("La cantidad debe ser mayor que cero.", error.getReason());
    }
    @Test void igvDiferenteDeDieciocho() { assertMontos(cot("PRECIOS_MAS_IGV", "10", "0", item("1", "100", "0")), "100.00", "10.00", "110.00"); }
    @Test void duplicacionGeneraNumeroNuevoYConservaCondiciones() {
        Cotizacion a = service.crear(cot("PRECIOS_MAS_IGV", "18", "5", item("1", "100", "0")));
        Cotizacion b = cot(a.getModoIgv(), a.getIgvPorcentaje().toString(), a.getDescuentoGeneralPorcentaje().toString(), item("1", "100", "0"));
        b.setFormaPago("Contado"); b = service.crear(b);
        assertEquals("COT-000001", a.getCodigo()); assertEquals("COT-000002", b.getCodigo()); assertEquals("GENERADA", b.getEstado()); assertEquals("Contado", b.getFormaPago());
    }
    @Test void validezCalculaVencimiento() { Cotizacion c = cot(null, null, null, item("1", "1", "0")); c.setValidezDias(15); c = service.crear(c); assertEquals(c.getFechaCreacion().toLocalDate().plusDays(15), c.getFechaVencimiento()); }
    @Test void defaultsHistoricosCompatibles() { Cotizacion c = service.crear(cot(null, null, null, item("1", "118", "0"))); assertEquals("PEN", c.getMoneda()); assertEquals(bd("18.00"), c.getIgvPorcentaje()); assertEquals("PRECIOS_INCLUYEN_IGV", c.getModoIgv()); assertEquals(7, c.getValidezDias()); }

    private void assertMontos(Cotizacion c, String subtotal, String igv, String total) { service.recalcular(c); assertEquals(bd(subtotal), c.getSubtotal()); assertEquals(bd(igv), c.getIgv()); assertEquals(bd(total), c.getTotal()); }
    private Cotizacion cot(String modo, String igv, String descuento, CotizacionDetalle... detalles) { return Cotizacion.builder().modoIgv(modo).igvPorcentaje(igv == null ? null : bd(igv)).descuentoGeneralPorcentaje(descuento == null ? null : bd(descuento)).detalles(new ArrayList<>(List.of(detalles))).build(); }
    private CotizacionDetalle item(String cantidad, String precio, String descuento) { return CotizacionDetalle.builder().descripcion("Material").cantidad(bd(cantidad)).precioUnitario(bd(precio)).descuentoPorcentaje(bd(descuento)).build(); }
    private BigDecimal bd(String value) { return new BigDecimal(value).setScale(2); }
}
