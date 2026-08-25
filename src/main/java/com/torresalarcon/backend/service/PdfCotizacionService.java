package com.torresalarcon.backend.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.torresalarcon.backend.entity.*;
import com.torresalarcon.backend.repository.ConfiguracionEmpresaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import java.awt.Color;
import java.io.*;
import java.math.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PdfCotizacionService {
    private static final Color GREEN=new Color(15,93,74),DARK=new Color(11,47,39),RED=new Color(181,38,46),INK=new Color(30,36,34),GRAY=new Color(107,116,112),LINE=new Color(218,226,222),PALE=new Color(244,247,245);
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final ConfiguracionEmpresaRepository configuracionRepository;

    public ByteArrayInputStream generarPdf(Cotizacion q) {
        ConfiguracionEmpresa company=configuracionRepository.findById(1L).orElseGet(ConfiguracionEmpresa::new);
        ByteArrayOutputStream out=new ByteArrayOutputStream(); Document doc=new Document(PageSize.A4,32,32,40,38);
        try { PdfWriter writer=PdfWriter.getInstance(doc,out); writer.setPageEvent(new PageDecorations(company,q)); doc.open();
            addHeader(doc,q,company); addCustomer(doc,q); addItems(doc,q); addTotals(doc,q,company); doc.close();
            return new ByteArrayInputStream(out.toByteArray());
        } catch(Exception e) { if(doc.isOpen()) doc.close(); throw new IllegalStateException("No se pudo generar el PDF de la cotización",e); }
    }

    private void addHeader(Document doc,Cotizacion q,ConfiguracionEmpresa c)throws Exception{
        PdfPTable t=new PdfPTable(new float[]{1.05f,2.05f,.95f});t.setWidthPercentage(100);t.setKeepTogether(true);
        PdfPCell logoCell=plain(),companyCell=plain(),documentCell=plain();logoCell.setPaddingRight(16);companyCell.setPaddingRight(14);logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);companyCell.setVerticalAlignment(Element.ALIGN_MIDDLE);documentCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Image logo=Image.getInstance(new ClassPathResource("static/brand/logo-torres-alarcon-pdf.png").getInputStream().readAllBytes());logo.scaleToFit(132,67);logo.setAlignment(Image.ALIGN_LEFT);logoCell.addElement(logo);
        line(companyCell,"MATERIALES PARA CONSTRUCCIÓN",8,Font.BOLD,RED);line(companyCell,companyName(c),12,Font.BOLD,DARK);line(companyCell,"ARENA · CEMENTO · PIEDRA CHANCADA · FIERROS · LADRILLOS",6.5f,Font.BOLD,GREEN);
        companyLine(companyCell,"Razón social",c.getRazonSocial(),companyName(c));companyLine(companyCell,"RUC",c.getRuc(),null);companyLine(companyCell,"Dirección",c.getDireccion(),null);
        String contacts=(has(c.getTelefono())?"Teléfono: "+c.getTelefono().trim():"")+(has(c.getTelefono())&&has(c.getWhatsapp())?"  |  ":"")+(has(c.getWhatsapp())?"WhatsApp: "+c.getWhatsapp().trim():"");if(has(contacts))line(companyCell,contacts,8,Font.NORMAL,GRAY);companyLine(companyCell,"Correo",c.getCorreo(),null);
        PdfPTable card=new PdfPTable(1);card.setWidthPercentage(100);card.setKeepTogether(true);card.addCell(documentRow(text(q.getCodigo(),"Sin código"),10,Font.BOLD,Color.WHITE,DARK));card.addCell(documentRow("COTIZACIÓN",10,Font.BOLD,Color.WHITE,GREEN));card.addCell(documentRow(q.getFechaCreacion()==null?"Sin fecha":q.getFechaCreacion().toLocalDate().format(DATE),9,Font.BOLD,INK,PALE));documentCell.addElement(card);
        t.addCell(logoCell);t.addCell(companyCell);t.addCell(documentCell);doc.add(t);
        PdfPTable divider=new PdfPTable(1);divider.setWidthPercentage(100);divider.setSpacingBefore(7);divider.setSpacingAfter(9);PdfPCell rule=new PdfPCell(new Phrase(""));rule.setFixedHeight(1.4f);rule.setBorder(Rectangle.NO_BORDER);rule.setBackgroundColor(GREEN);divider.addCell(rule);doc.add(divider);
    }
    private void addCustomer(Document doc,Cotizacion q)throws DocumentException{
        doc.add(section("CLIENTE"));PdfPTable t=new PdfPTable(new float[]{2.1f,1.1f,1.35f});t.setWidthPercentage(100);t.setKeepTogether(true);field(t,"Cliente",text(q.getCliente(),"No especificado"),false);field(t,"RUC / DNI",text(q.getRuc(),"-"),false);field(t,"Contacto",text(q.getTelefono(),"-"),false);if(has(q.getDireccion())||has(q.getCorreo())){PdfPCell extra=plain();extra.setColspan(3);extra.setPadding(7);extra.setBorder(Rectangle.BOX);extra.setBorderColor(LINE);extra.setBackgroundColor(PALE);String value=(has(q.getDireccion())?q.getDireccion().trim():"")+(has(q.getDireccion())&&has(q.getCorreo())?"  ·  ":"")+(has(q.getCorreo())?q.getCorreo().trim():"");extra.addElement(new Paragraph(value,font(8,Font.NORMAL,GRAY)));t.addCell(extra);}doc.add(t);doc.add(space(9));
    }
    private void addItems(Document doc,Cotizacion q)throws DocumentException{
        PdfPTable t=new PdfPTable(new float[]{.36f,3.55f,.72f,.78f,1.05f,1.12f});t.setWidthPercentage(100);t.setHeaderRows(1);t.setSplitRows(true);t.setSplitLate(false);
        for(String h:List.of("#","Descripción","Unidad","Cantidad","P. Unit.","Importe"))t.addCell(head(h));
        List<CotizacionDetalle> items=items(q);for(int i=0;i<items.size();i++){CotizacionDetalle d=items.get(i);Color bg=i%2==0?Color.WHITE:PALE;t.addCell(body(""+(i+1),Element.ALIGN_CENTER,bg));t.addCell(body(text(d.getDescripcion(),"-"),Element.ALIGN_LEFT,bg));t.addCell(body(text(d.getUnidad(),"-"),Element.ALIGN_CENTER,bg));t.addCell(body(formatQuantity(d.getCantidad()),Element.ALIGN_RIGHT,bg));t.addCell(body(money(q,d.getPrecioUnitario()),Element.ALIGN_RIGHT,bg));t.addCell(body(money(q,d.getTotal()),Element.ALIGN_RIGHT,bg));}doc.add(t);doc.add(space(9));
    }
    private void addTotals(Document doc,Cotizacion q,ConfiguracionEmpresa c)throws DocumentException{
        PdfPTable outer=new PdfPTable(new float[]{1.2f,1});outer.setWidthPercentage(100);outer.setKeepTogether(true);PdfPCell note=plain();note.addElement(new Paragraph("PRECIOS_MAS_IGV".equalsIgnoreCase(q.getModoIgv())?"Precios más IGV":"Precios incluyen IGV",font(9,Font.ITALIC,GRAY)));addBankData(note,c);outer.addCell(note);PdfPTable t=new PdfPTable(new float[]{1.55f,1});
        BigDecimal gross=items(q).stream().map(x->zero(x.getBruto())).reduce(BigDecimal.ZERO,BigDecimal::add),lineDiscount=items(q).stream().map(x->zero(x.getDescuento())).reduce(BigDecimal.ZERO,BigDecimal::add),general=gross.subtract(lineDiscount).multiply(zero(q.getDescuentoGeneralPorcentaje())).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP);
        if(positive(lineDiscount))totalRow(t,"Descuento por líneas","- "+money(q,lineDiscount),false);if(positive(q.getDescuentoGeneralPorcentaje()))totalRow(t,"Descuento general ("+percent(q.getDescuentoGeneralPorcentaje())+")","- "+money(q,general),false);
        if(showTax(q)){totalRow(t,"SUBTOTAL",money(q,q.getSubtotal()),false);totalRow(t,"IGV "+percent(q.getIgvPorcentaje()==null?new BigDecimal("18"):q.getIgvPorcentaje()),money(q,q.getIgv()),false);}totalRow(t,"TOTAL FINAL",money(q,q.getTotal()),true);PdfPCell tc=new PdfPCell(t);tc.setBorder(Rectangle.NO_BORDER);outer.addCell(tc);doc.add(outer);
    }
    private void addBankData(PdfPCell cell,ConfiguracionEmpresa c){
        if(!has(c.getCuentaSoles())&&!has(c.getCciSoles())&&!has(c.getCuentaDolares())&&!has(c.getCciDolares()))return;
        Paragraph title=section("DATOS BANCARIOS");title.setSpacingBefore(14);cell.addElement(title);
        String bank=has(c.getBancoNombre())?c.getBancoNombre().trim().toUpperCase():"BANCO";
        bankLine(cell,bank+" SOLES",c.getCuentaSoles());bankLine(cell,"CCI SOLES",c.getCciSoles());bankLine(cell,bank+" DÓLARES",c.getCuentaDolares());bankLine(cell,"CCI DÓLARES",c.getCciDolares());
        Paragraph thanks=new Paragraph("Gracias por confiar en Corporación Torres & Alarcón.",font(8,Font.ITALIC,GRAY));thanks.setSpacingBefore(7);cell.addElement(thanks);
    }

    private void companyLine(PdfPCell c,String label,String value,String omit){if(has(value)&&(omit==null||!value.trim().equalsIgnoreCase(omit.trim())))line(c,label+": "+value.trim(),8,Font.NORMAL,GRAY);}
    private void right(PdfPCell c,String value,int size,int style,Color color){Paragraph p=new Paragraph(value,font(size,style,color));p.setAlignment(Element.ALIGN_RIGHT);c.addElement(p);}
    private void meta(PdfPCell c,String label,String value){if(!has(value))return;Paragraph p=new Paragraph(label+": "+value,font(9,Font.NORMAL,GRAY));p.setAlignment(Element.ALIGN_RIGHT);p.setSpacingBefore(3);c.addElement(p);}
    private void field(PdfPTable t,String label,String value,boolean wide){if(!has(value))return;PdfPCell c=new PdfPCell();c.setPadding(8);c.setBorderColor(LINE);c.setBackgroundColor(PALE);if(wide)c.setColspan(2);c.addElement(new Paragraph(label.toUpperCase(),font(7,Font.BOLD,GRAY)));c.addElement(new Paragraph(value.trim(),font(9,Font.NORMAL,INK)));t.addCell(c);}
    private void bankLine(PdfPCell cell,String label,String value){if(!has(value))return;Paragraph p=new Paragraph();p.setSpacingAfter(3);p.add(new Chunk(label+": ",font(8,Font.BOLD,DARK)));p.add(new Chunk(value.trim(),font(8,Font.NORMAL,INK)));cell.addElement(p);}
    private PdfPCell documentRow(String value,float size,int style,Color color,Color background){PdfPCell cell=new PdfPCell(new Phrase(value,font(size,style,color)));cell.setMinimumHeight(27);cell.setPadding(6);cell.setHorizontalAlignment(Element.ALIGN_CENTER);cell.setVerticalAlignment(Element.ALIGN_MIDDLE);cell.setBorderColor(DARK);cell.setBackgroundColor(background);return cell;}
    private void totalRow(PdfPTable t,String label,String value,boolean total){Color bg=total?DARK:Color.WHITE,fg=total?Color.WHITE:INK;PdfPCell a=new PdfPCell(new Phrase(label,font(total?12:9,Font.BOLD,fg))),b=new PdfPCell(new Phrase(value,font(total?13:9,Font.BOLD,fg)));for(PdfPCell c:List.of(a,b)){c.setPadding(total?10:6);c.setBackgroundColor(bg);c.setBorderColor(total?DARK:LINE);}b.setHorizontalAlignment(Element.ALIGN_RIGHT);t.addCell(a);t.addCell(b);}
    private PdfPCell head(String value){PdfPCell c=new PdfPCell(new Phrase(value,font(8,Font.BOLD,Color.WHITE)));c.setPadding(7);c.setBackgroundColor(GREEN);c.setBorderColor(DARK);c.setHorizontalAlignment(Element.ALIGN_CENTER);return c;}
    private PdfPCell body(String value,int align,Color bg){PdfPCell c=new PdfPCell(new Phrase(value,font(8,Font.NORMAL,INK)));c.setPadding(6);c.setBorderColor(LINE);c.setBackgroundColor(bg);c.setHorizontalAlignment(align);c.setVerticalAlignment(Element.ALIGN_MIDDLE);return c;}
    private Paragraph section(String value){Paragraph p=new Paragraph(value,font(10,Font.BOLD,DARK));p.setSpacingAfter(6);return p;}private Paragraph space(float n){Paragraph p=new Paragraph(" ");p.setSpacingAfter(n);return p;}private PdfPCell plain(){PdfPCell c=new PdfPCell();c.setBorder(Rectangle.NO_BORDER);c.setPadding(0);return c;}private Font font(float n,int s,Color c){return new Font(Font.HELVETICA,n,s,c);}private void line(PdfPCell c,String v,float n,int s,Color color){c.addElement(new Paragraph(v,font(n,s,color)));}
    private String companyName(ConfiguracionEmpresa c){return has(c.getNombreComercial())?c.getNombreComercial().trim():has(c.getRazonSocial())?c.getRazonSocial().trim():"Corporación Torres & Alarcón";}private String money(Cotizacion q,BigDecimal v){return currency(q)+" "+String.format(Locale.US,"%,.2f",zero(v));}private String percent(BigDecimal v){return zero(v).stripTrailingZeros().toPlainString()+"%";}private String text(String v,String fallback){return has(v)?v.trim():fallback;}private boolean has(String v){return v!=null&&!v.trim().isEmpty();}private boolean positive(BigDecimal v){return v!=null&&v.compareTo(BigDecimal.ZERO)>0;}private BigDecimal zero(BigDecimal v){return v==null?BigDecimal.ZERO:v;}private List<CotizacionDetalle> items(Cotizacion q){return q.getDetalles()==null?List.of():q.getDetalles();}
    static String formatQuantity(BigDecimal v){return(v==null?BigDecimal.ZERO:v).stripTrailingZeros().toPlainString();}static String formatearCantidad(BigDecimal v){return formatQuantity(v);}static String currency(Cotizacion q){return q!=null&&"USD".equalsIgnoreCase(q.getMoneda())?"US$":"S/";}static boolean showTax(Cotizacion q){return q==null||!Boolean.FALSE.equals(q.getMostrarDetalleIgvPdf());}
    private class PageDecorations extends PdfPageEventHelper{private final ConfiguracionEmpresa c;private final Cotizacion q;private final byte[] watermark;PageDecorations(ConfiguracionEmpresa c,Cotizacion q){this.c=c;this.q=q;byte[] data=null;try{data=new ClassPathResource("static/brand/isotipo-torres-alarcon.png").getInputStream().readAllBytes();}catch(IOException ignored){}this.watermark=data;}@Override public void onStartPage(PdfWriter w,Document d){if(w.getPageNumber()<=1)return;PdfContentByte cb=w.getDirectContent();ColumnText.showTextAligned(cb,Element.ALIGN_LEFT,new Phrase(companyName(c),font(8,Font.BOLD,DARK)),d.left(),PageSize.A4.getHeight()-22,0);ColumnText.showTextAligned(cb,Element.ALIGN_RIGHT,new Phrase(text(q.getCodigo(),"COTIZACIÓN")+" · continuación",font(8,Font.BOLD,GREEN)),d.right(),PageSize.A4.getHeight()-22,0);cb.setColorStroke(LINE);cb.moveTo(d.left(),PageSize.A4.getHeight()-30);cb.lineTo(d.right(),PageSize.A4.getHeight()-30);cb.stroke();}@Override public void onEndPage(PdfWriter w,Document d){try{if(watermark!=null){Image image=Image.getInstance(watermark);image.scaleToFit(250,250);image.setAbsolutePosition((PageSize.A4.getWidth()-image.getScaledWidth())/2,(PageSize.A4.getHeight()-image.getScaledHeight())/2);PdfContentByte under=w.getDirectContentUnder();PdfGState state=new PdfGState();state.setFillOpacity(.065f);state.setStrokeOpacity(.065f);under.saveState();under.setGState(state);under.addImage(image);under.restoreState();}}catch(Exception ignored){}PdfContentByte cb=w.getDirectContent();cb.setColorStroke(LINE);cb.moveTo(d.left(),30);cb.lineTo(d.right(),30);cb.stroke();StringBuilder s=new StringBuilder(companyName(c));if(has(c.getTelefono()))s.append(" · ").append(c.getTelefono().trim());else if(has(c.getWhatsapp()))s.append(" · ").append(c.getWhatsapp().trim());if(has(c.getCorreo()))s.append(" · ").append(c.getCorreo().trim());ColumnText.showTextAligned(cb,Element.ALIGN_LEFT,new Phrase(s.toString(),font(7,Font.NORMAL,GRAY)),d.left(),17,0);ColumnText.showTextAligned(cb,Element.ALIGN_RIGHT,new Phrase("Página "+w.getPageNumber(),font(7,Font.BOLD,GRAY)),d.right(),17,0);}}
}
