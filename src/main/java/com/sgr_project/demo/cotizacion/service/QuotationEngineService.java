package com.sgr_project.demo.cotizacion.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.sgr_project.demo.cotizacion.dto.CotizacionRequestDto;
import com.sgr_project.demo.cotizacion.dto.DetalleCotizacionDto;
import com.sgr_project.demo.cotizacion.entity.cotizacion;
import com.sgr_project.demo.cotizacion.entity.detalle_cotizacion;
import com.sgr_project.demo.cotizacion.entity.TipoUnidad;
import com.sgr_project.demo.cotizacion.repository.DetalleCotizacionRepository;
import com.sgr_project.demo.cotizacion.repository.TipoUnidadRepository;
import com.sgr_project.demo.cotizacion.repository.cotizacionRepository;
import com.sgr_project.demo.producto.entity.producto;
import com.sgr_project.demo.producto.repository.productoRepository;
import com.sgr_project.demo.usuario.entity.usuario;
import com.sgr_project.demo.usuario.repository.usuarioRepository;
import com.sgr_project.demo.cotizacion.entity.GastoCotizacion;
import com.sgr_project.demo.cotizacion.repository.GastoCotizacionRepository;
import com.sgr_project.demo.cotizacion.dto.GastoRequestDto;
import com.sgr_project.demo.cotizacion.dto.ResumenFinancieroDto;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.stream.Collectors;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class QuotationEngineService {

    @Autowired private cotizacionRepository cotRepository;
    @Autowired private DetalleCotizacionRepository detRepository;
    @Autowired private productoRepository prodRepository;
    @Autowired private TipoUnidadRepository unitRepository;
    @Autowired private usuarioRepository cliRepository;
    @Autowired private GastoCotizacionRepository gastoRepository;
    @Autowired private jakarta.persistence.EntityManager entityManager;

    public List<cotizacion> listarPorVendedor(Long idVendedor) {
        return cotRepository.findByIdVendedorOrderByFechaEmisionDesc(idVendedor);
    }

    public List<cotizacion> listarTodas() {
        return cotRepository.findAll().stream()
                .sorted((c1, c2) -> c2.getFechaEmision().compareTo(c1.getFechaEmision()))
                .collect(Collectors.toList());
    }

    public cotizacion obtenerPorId(String id) {
        return cotRepository.findById(id).orElseThrow(() -> new RuntimeException("Cotización no encontrada"));
    }

    public byte[] regenerarPDF(String id) throws Exception {
        cotizacion cot = obtenerPorId(id);
        List<detalle_cotizacion> detalles = detRepository.findByIdCotizacion(id);
        
        // Convertir a DTOs para reutilizar la lógica de generación
        CotizacionRequestDto dto = new CotizacionRequestDto();
        dto.setIdCliente(cot.getIdCliente());
        dto.setSubtotal(cot.getSubtotal());
        dto.setTotalFinal(cot.getTotalFinal());
        
        List<DetalleCotizacionDto> detalleDtos = detalles.stream().map(d -> {
            DetalleCotizacionDto dd = new DetalleCotizacionDto();
            dd.setCantidad(d.getCantidad());
            dd.setDescripcion(d.getDescripcion());
            dd.setSubtotal(d.getSubtotal());
            // Necesitamos el nombre del tipo de unidad, lo buscamos si es necesario
            if (d.getIdTipoUnidad() != null) {
                unitRepository.findById(d.getIdTipoUnidad())
                    .ifPresent(tu -> dd.setTipoUnidad(tu.getTipo()));
            }
            return dd;
        }).collect(Collectors.toList());

        return generarPDF(cot.getId(), dto, detalleDtos, null);
    }

    public List<usuario> buscarClientes(String query) {
        return cliRepository.buscarClientesParaCotizacion(query);
    }

    public List<producto> buscarProductos(String query) {
        return prodRepository.findAll().stream()
                .filter(p -> p.getNombre().toLowerCase().contains(query.toLowerCase()))
                .limit(10)
                .collect(Collectors.toList());
    }

    public List<TipoUnidad> buscarUnidades(String query) {
        return unitRepository.findByTipoContainingIgnoreCase(query);
    }

    @Transactional
    public String crearCotizacionCompleta(CotizacionRequestDto dto, List<DetalleCotizacionDto> detalles, List<MultipartFile> imagenes) throws Exception {
        // 1. Crear Registro Inicial (Sin ID para forzar al Trigger)
        cotRepository.insertarCotizacionSinId(
            dto.getIdCliente(), 
            dto.getIdVendedor(), 
            LocalDateTime.now(), 
            dto.getDiasCredito(), 
            dto.getSubtotal(), 
            dto.getTotalGastos(), 
            dto.getTotalFinal(), 
            1, 
            dto.getObservacion()
        );

        // 2. Recuperar el ID generado por el trigger
        String generatedId = recuperarUltimoId(dto.getIdVendedor());
        
        // 2. Registrar detalles
        for (DetalleCotizacionDto dDto : detalles) {
            detalle_cotizacion det = new detalle_cotizacion();
            det.setIdCotizacion(generatedId);
            det.setIdProducto(dDto.getIdProducto());
            det.setIdTipoUnidad(dDto.getIdTipoUnidad());
            det.setCantidad(dDto.getCantidad());
            det.setDescripcion(dDto.getDescripcion());
            det.setSubtotal(dDto.getSubtotal());
            det.setPrecioUnitario(dDto.getCantidad() > 0 ? dDto.getSubtotal() / dDto.getCantidad() : 0.0);
            detRepository.save(det);
        }

        // 3. Generar PDF
        byte[] pdfBytes = generarPDF(generatedId, dto, detalles, imagenes);
        
        // 4. Actualizar cotización con el PDF
        cotizacion saved = cotRepository.findById(generatedId).orElseThrow(() -> new Exception("No se pudo recuperar la cotización generada"));
        saved.setPdfArchivo(pdfBytes);
        cotRepository.save(saved);

        return generatedId;
    }

    private String recuperarUltimoId(Long idVendedor) {
        // Esta es una solución temporal. Lo ideal es que el trigger o un procedimiento devuelva el ID.
        // Pero dadas las restricciones, buscaremos por vendedor y fecha.
        return cotRepository.findAll().stream()
                .filter(c -> c.getIdVendedor().equals(idVendedor))
                .sorted((c1, c2) -> c2.getFechaEmision().compareTo(c1.getFechaEmision()))
                .findFirst()
                .map(cotizacion::getId)
                .orElseThrow(() -> new RuntimeException("No se pudo recuperar el ID generado por el trigger"));
    }

    private byte[] generarPDF(String id, CotizacionRequestDto dto, List<DetalleCotizacionDto> detalles, List<MultipartFile> imagenes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        
        // Cargar plantilla usando ClassLoader para mayor compatibilidad
        org.springframework.core.io.Resource resource = new org.springframework.core.io.ClassPathResource("templates/hoja_membretada.pdf");
        
        if (resource.exists()) {
            PdfReader reader = new PdfReader(resource.getInputStream());
            PdfStamper stamper = new PdfStamper(reader, out);
            PdfContentByte canvas = stamper.getOverContent(1);
            
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);

            // Título e ID - Posicionamiento según la hoja membretada (ajustar coordenadas si es necesario)
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, new Phrase("COTIZACIÓN N°: " + id, titleFont), 550, 780, 0);
            
            usuario cliente = cliRepository.findById(dto.getIdCliente()).orElse(null);
            String cliName = (cliente != null ? cliente.getNombre() + " " + (cliente.getApellido() != null ? cliente.getApellido() : "") : "N/A");
            
            // Bloque de información del cliente
            ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT, new Phrase("CLIENTE: " + cliName.toUpperCase(), boldFont), 50, 710, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT, new Phrase("FECHA: " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), normalFont), 50, 695, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT, new Phrase("VALIDEZ: 15 días", normalFont), 50, 680, 0);

            // Tabla de Detalles
            PdfPTable table = new PdfPTable(5);
            table.setTotalWidth(520);
            table.setWidths(new float[]{1, 4, 1.5f, 1.5f, 1.5f});
            table.setLockedWidth(true);
            
            // Estilo de cabecera
            PdfPCell cellHeader = new PdfPCell();
            cellHeader.setBackgroundColor(new Color(230, 230, 230));
            cellHeader.setPadding(5);

            String[] headers = {"CANT.", "DESCRIPCIÓN", "UNIDAD", "P. UNIT", "TOTAL"};
            for (String h : headers) {
                cellHeader.setPhrase(new Phrase(h, boldFont));
                table.addCell(cellHeader);
            }

            for (DetalleCotizacionDto d : detalles) {
                table.addCell(new Phrase(String.valueOf(d.getCantidad()), normalFont));
                table.addCell(new Phrase(d.getDescripcion(), normalFont));
                table.addCell(new Phrase(d.getTipoUnidad() != null ? d.getTipoUnidad() : "N/A", normalFont));
                table.addCell(new Phrase("S/ " + String.format("%.2f", d.getSubtotal() / (d.getCantidad() > 0 ? d.getCantidad() : 1)), normalFont));
                table.addCell(new Phrase("S/ " + String.format("%.2f", d.getSubtotal()), normalFont));
            }
            
            // Posicionar tabla (ajustar el 650 según el espacio en blanco de la hoja)
            table.writeSelectedRows(0, -1, 40, 650, canvas);
            
            // Totales
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, new Phrase("SUBTOTAL: S/ " + String.format("%.2f", dto.getSubtotal()), boldFont), 550, 150, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, new Phrase("TOTAL FINAL: S/ " + String.format("%.2f", dto.getTotalFinal()), titleFont), 550, 130, 0);

            stamper.close();
            reader.close();
        } else {
            // Fallback: Crear documento desde cero si no hay plantilla
            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, out);
            document.open();
            
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);

            Paragraph title = new Paragraph("COTIZACIÓN: " + id, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            usuario cliente = cliRepository.findById(dto.getIdCliente()).orElse(null);
            PdfPTable tableInfo = new PdfPTable(2);
            tableInfo.setWidthPercentage(100);
            tableInfo.addCell(getCell("Cliente: " + (cliente != null ? cliente.getNombre() + " " + (cliente.getApellido() != null ? cliente.getApellido() : "") : "N/A"), Element.ALIGN_LEFT, boldFont));
            tableInfo.addCell(getCell("Fecha: " + LocalDateTime.now().toString(), Element.ALIGN_RIGHT, normalFont));
            document.add(tableInfo);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1, 3, 1, 1, 1});

            table.addCell(new PdfPCell(new Phrase("Cant.", boldFont)));
            table.addCell(new PdfPCell(new Phrase("Descripción", boldFont)));
            table.addCell(new PdfPCell(new Phrase("Und.", boldFont)));
            table.addCell(new PdfPCell(new Phrase("P. Unit", boldFont)));
            table.addCell(new PdfPCell(new Phrase("Total", boldFont)));

            for (DetalleCotizacionDto d : detalles) {
                table.addCell(new Phrase(String.valueOf(d.getCantidad()), normalFont));
                table.addCell(new Phrase(d.getDescripcion(), normalFont));
                table.addCell(new Phrase(d.getTipoUnidad() != null ? d.getTipoUnidad() : "N/A", normalFont));
                table.addCell(new Phrase(String.format("%.2f", d.getSubtotal() / d.getCantidad()), normalFont));
                table.addCell(new Phrase(String.format("%.2f", d.getSubtotal()), normalFont));
            }
            document.add(table);
            document.add(new Paragraph(" "));
            Paragraph total = new Paragraph("TOTAL FINAL: S/ " + String.format("%.2f", dto.getTotalFinal()), boldFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            if (imagenes != null && !imagenes.isEmpty()) {
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Imágenes Referenciales:", boldFont));
                for (MultipartFile img : imagenes) {
                    if (!img.isEmpty()) {
                        Image image = Image.getInstance(img.getBytes());
                        image.scaleToFit(200, 200);
                        document.add(image);
                        document.add(new Paragraph(img.getOriginalFilename(), normalFont));
                    }
                }
            }
            document.close();
        }
        return out.toByteArray();
    }

    private PdfPCell getCell(String text, int alignment, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(PdfPCell.NO_BORDER);
        return cell;
    }

    @Transactional
    public void registrarGasto(GastoRequestDto dto) {
        cotizacion cot = obtenerPorId(dto.getIdCotizacion());
        
        // Validar estado (2: Finalizada, 3: Cancelada)
        if (cot.getEstado() != 2 && cot.getEstado() != 3) {
            throw new RuntimeException("Solo se pueden registrar gastos en cotizaciones Finalizadas o Canceladas");
        }

        GastoCotizacion gasto = new GastoCotizacion();
        gasto.setCotizacion(cot);
        gasto.setCategoria(dto.getCategoria());
        gasto.setDescripcion(dto.getDescripcion());
        gasto.setMonto(dto.getMonto());
        gastoRepository.save(gasto);

        // Actualizar total_gastos en cotizacion
        double nuevoTotal = cot.getTotalGastos() + dto.getMonto();
        cot.setTotalGastos(nuevoTotal);
        cotRepository.save(cot);
    }

    public List<GastoCotizacion> obtenerGastos(String idCotizacion) {
        return gastoRepository.findByCotizacionId(idCotizacion);
    }

    public ResumenFinancieroDto obtenerResumenFinanciero(String idCotizacion) {
        cotizacion cot = obtenerPorId(idCotizacion);
        double ingresos = cot.getTotalFinal();
        double gastos = cot.getTotalGastos();
        double utilidad = ingresos - gastos;
        double porcentaje = ingresos > 0 ? (utilidad / ingresos) * 100 : 0;

        return new ResumenFinancieroDto(idCotizacion, ingresos, gastos, utilidad, porcentaje);
    }

    @Transactional
    public void actualizarEstado(String id, int nuevoEstado) {
        cotizacion cot = obtenerPorId(id);
        cot.setEstado(nuevoEstado);
        cotRepository.save(cot);
    }
}
