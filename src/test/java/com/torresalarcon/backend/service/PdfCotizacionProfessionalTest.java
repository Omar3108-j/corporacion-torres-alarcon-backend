package com.torresalarcon.backend.service;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.ConfiguracionEmpresaRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PdfCotizacionProfessionalTest {
    @Test void generaMuestrasDeUnoDiezYVeinticincoProductosParaRevisionVisual() throws Exception {
        Path out=Paths.get("output","pdf");Files.createDirectories(out);
        Cotizacion simple=base("PEN",1);Files.write(out.resolve("cotizacion-1-producto.pdf"),pdf(simple));
        Cotizacion diez=base("PEN",10);diez.setCodigo("COT-000010");Files.write(out.resolve("cotizacion-10-productos.pdf"),pdf(diez));
        Cotizacion multi=base("PEN",25);multi.setCodigo("COT-000025");Files.write(out.resolve("cotizacion-25-productos.pdf"),pdf(multi));
    }
    @Test void generaCotizacionSencilla() throws Exception { assertEssential(pdf(base("PEN",1)),"COT-000001","CLIENTE PRUEBA"); }
    @Test void usaSnapshotDeClienteRegistrado() throws Exception { Cotizacion q=base("PEN",1);q.setCliente("SNAPSHOT CONSTRUCTORA");q.setRuc("20601234567");assertTrue(text(pdf(q)).contains("SNAPSHOT CONSTRUCTORA")); }
    @Test void admiteClienteRapido() throws Exception { Cotizacion q=base("PEN",1);q.setCliente("CLIENTE RÁPIDO");q.setRuc(null);assertTrue(text(pdf(q)).contains("CLIENTE RÁPIDO")); }
    @Test void muestraSoles() throws Exception { assertTrue(text(pdf(base("PEN",1))).contains("S/ 118.00")); }
    @Test void muestraDolares() throws Exception { assertTrue(text(pdf(base("USD",1))).contains("US$ 118.00")); }
    @Test void ocultaColumnaYPorcentajeDeDescuentoPorLinea() throws Exception { Cotizacion q=base("PEN",1);CotizacionDetalle d=q.getDetalles().get(0);d.setDescuentoPorcentaje(bd("10"));d.setDescuento(bd("11.80"));d.setTotal(bd("106.20"));String s=text(pdf(q));assertFalse(s.contains("Dscto."));assertFalse(s.contains("10%")); }
    @Test void muestraDescuentoGeneral() throws Exception { Cotizacion q=base("PEN",1);q.setDescuentoGeneralPorcentaje(bd("5"));assertTrue(text(pdf(q)).contains("Descuento general (5%)")); }
    @Test void indicaPreciosIncluyenIgv() throws Exception { Cotizacion q=base("PEN",1);q.setModoIgv("PRECIOS_INCLUYEN_IGV");assertTrue(text(pdf(q)).contains("Precios incluyen IGV")); }
    @Test void indicaPreciosMasIgv() throws Exception { Cotizacion q=base("PEN",1);q.setModoIgv("PRECIOS_MAS_IGV");assertTrue(text(pdf(q)).contains("Precios más IGV")); }
    @Test void noMuestraBloqueDeCondicionesComerciales() throws Exception { Cotizacion q=base("PEN",1);q.setFormaPago("Transferencia");q.setTiempoEntrega("48 horas");q.setLugarEntrega("Obra del cliente");String s=text(pdf(q));assertFalse(s.contains("CONDICIONES COMERCIALES"));assertFalse(s.contains("Transferencia")); }
    @Test void muestraDatosBancariosConfigurados() throws Exception { String s=text(pdf(base("PEN",1)));assertAll(()->assertTrue(s.contains("DATOS BANCARIOS")),()->assertTrue(s.contains("BCP SOLES")),()->assertTrue(s.contains("002-191-123"))); }
    @Test void incluyeMarcaDeAguaOficial() throws Exception { PdfReader r=new PdfReader(pdf(base("PEN",1)));var xobjects=r.getPageN(1).getAsDict(com.lowagie.text.pdf.PdfName.RESOURCES).getAsDict(com.lowagie.text.pdf.PdfName.XOBJECT);assertNotNull(xobjects);assertTrue(xobjects.size()>=2);r.close(); }
    @Test void generaDocumentoMultipaginaConCabeceras() throws Exception { byte[] data=pdf(base("PEN",25));PdfReader r=new PdfReader(data);assertTrue(r.getNumberOfPages()>1);assertTrue(new PdfTextExtractor(r).getTextFromPage(1).contains("Descripción"));assertTrue(new PdfTextExtractor(r).getTextFromPage(2).contains("Descripción"));r.close(); }
    @Test void admiteCotizacionHistoricaConCamposNulos() throws Exception { Cotizacion q=base("PEN",1);q.setFechaVencimiento(null);q.setValidezDias(null);q.setIgvPorcentaje(null);q.setModoIgv(null);q.setDescuentoGeneralPorcentaje(null);q.setFormaPago(null);q.getDetalles().get(0).setUnidad(null);q.getDetalles().get(0).setDescuento(null);q.getDetalles().get(0).setBruto(null);assertEssential(pdf(q),"COT-000001","CLIENTE PRUEBA"); }

    private byte[] pdf(Cotizacion q)throws Exception{return service().generarPdf(q).readAllBytes();}
    private String text(byte[] data)throws Exception{PdfReader r=new PdfReader(data);StringBuilder s=new StringBuilder();for(int i=1;i<=r.getNumberOfPages();i++)s.append(new PdfTextExtractor(r).getTextFromPage(i));r.close();return s.toString();}
    private void assertEssential(byte[] data,String code,String client)throws Exception{assertTrue(data.length>1000);String s=text(data);assertAll(()->assertTrue(s.contains(code)),()->assertTrue(s.contains(client)),()->assertFalse(s.toLowerCase().contains("go"+"icha")),()->assertFalse(s.contains("W"+"&G")),()->assertFalse(s.toLowerCase().contains("wgcorporacion")));}
    private PdfCotizacionService service(){ConfiguracionEmpresaRepository r=mock(ConfiguracionEmpresaRepository.class);ConfiguracionEmpresa c=new ConfiguracionEmpresa();c.setRazonSocial("CORPORACIÓN TORRES & ALARCÓN S.A.C.");c.setNombreComercial("Corporación Torres & Alarcón");c.setRuc("20609999999");c.setDireccion("Lima");c.setTelefono("01 555 0101");c.setWhatsapp("999 888 777");c.setCorreo("ventas@torresalarcon.pe");c.setBancoNombre("BCP");c.setCuentaSoles("191-123");c.setCciSoles("002-191-123");when(r.findById(1L)).thenReturn(Optional.of(c));return new PdfCotizacionService(r);}
    private Cotizacion base(String currency,int count){Cotizacion q=new Cotizacion();q.setCodigo("COT-000001");q.setCliente("CLIENTE PRUEBA");q.setRuc("20123456789");q.setTelefono("999111222");q.setCorreo("cliente@example.com");q.setDireccion("Lima");q.setFechaCreacion(LocalDateTime.of(2026,8,19,10,0));q.setFechaVencimiento(LocalDate.of(2026,8,26));q.setValidezDias(7);q.setEstado("GENERADA");q.setMoneda(currency);q.setIgvPorcentaje(bd("18"));q.setModoIgv("PRECIOS_INCLUYEN_IGV");q.setDescuentoGeneralPorcentaje(BigDecimal.ZERO);BigDecimal total=bd("118").multiply(BigDecimal.valueOf(count));BigDecimal subtotal=total.divide(bd("1.18"),2,RoundingMode.HALF_UP);q.setSubtotal(subtotal);q.setIgv(total.subtract(subtotal));q.setTotal(total);List<CotizacionDetalle> ds=new ArrayList<>();for(int i=1;i<=count;i++){CotizacionDetalle d=new CotizacionDetalle();d.setDescripcion("Tubería y accesorio de construcción número "+i+" con descripción comercial extensa para validar múltiples líneas");d.setUnidad("UND");d.setCantidad(bd("1"));d.setPrecioUnitario(bd("118"));d.setBruto(bd("118"));d.setDescuento(BigDecimal.ZERO);d.setDescuentoPorcentaje(BigDecimal.ZERO);d.setTotal(bd("118"));ds.add(d);}q.setDetalles(ds);return q;}
    private BigDecimal bd(String v){return new BigDecimal(v);}
}
