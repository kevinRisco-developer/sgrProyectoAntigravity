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
import com.sgr_project.demo.producto.entity.gramaje;
import com.sgr_project.demo.producto.repository.gramajeRepository;
import com.sgr_project.demo.usuario.entity.usuario;
import com.sgr_project.demo.usuario.repository.usuarioRepository;
import com.sgr_project.demo.gasto.entity.gasto_detalle;
import com.sgr_project.demo.gasto.repository.gasto_detalleRepository;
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

    @Autowired
    private cotizacionRepository cotRepository;
    @Autowired
    private DetalleCotizacionRepository detRepository;
    @Autowired
    private productoRepository prodRepository;
    @Autowired
    private TipoUnidadRepository unitRepository;
    @Autowired
    private usuarioRepository cliRepository;
    @Autowired
    private gasto_detalleRepository gastoRepository;
    @Autowired
    private gramajeRepository gramaRepository;
    @Autowired
    private jakarta.persistence.EntityManager entityManager;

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

    public List<detalle_cotizacion> obtenerDetalles(String id) {
        return detRepository.findByIdCotizacion(id);
    }

    public byte[] regenerarPDF(String id) throws Exception {
        cotizacion cot = obtenerPorId(id);
        List<detalle_cotizacion> detalles = detRepository.findByIdCotizacion(id);

        // Build minimal DTO needed by generarPDF
        CotizacionRequestDto dto = new CotizacionRequestDto();
        dto.setIdCliente(cot.getIdCliente());
        dto.setIdVendedor(cot.getIdVendedor());
        dto.setDiasCredito(cot.getDiasCredito());
        dto.setObservacion(cot.getObservacion());

        List<DetalleCotizacionDto> detalleDtos = detalles.stream().map(d -> {
            DetalleCotizacionDto dd = new DetalleCotizacionDto();
            dd.setCantidad(d.getCantidad());
            dd.setDescripcion(d.getDescripcion());
            dd.setPrecioUnitario(d.getPrecioUnitario());
            dd.setTotal(d.getTotal());
            dd.setIgv(d.getIgv());
            if (d.getIdProducto() != null) {
                prodRepository.findById(d.getIdProducto()).ifPresent(p -> dd.setNombreProducto(p.getNombre()));
            }
            if (d.getIdTipoUnidad() != null) {
                unitRepository.findById(d.getIdTipoUnidad().intValue())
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

    public List<gramaje> buscarGramajesPorProducto(Long idProducto) {
        return gramaRepository.findGramajesByProductoId(idProducto);
    }

    @Transactional
    public String crearCotizacionCompleta(CotizacionRequestDto dto, List<DetalleCotizacionDto> detalles,
            List<MultipartFile> imagenes) throws Exception {
        // 1. Crear Registro Inicial (Sin ID para forzar al Trigger)
        cotRepository.insertarCotizacionSinId(
                dto.getIdCliente(),
                dto.getIdVendedor(),
                LocalDateTime.now(),
                dto.getDiasCredito(),
                1,
                dto.getObservacion());

        // 2. Recuperar el ID generado por el trigger
        String generatedId = recuperarUltimoId(dto.getIdVendedor());

        // 3. Registrar detalles
        for (DetalleCotizacionDto dDto : detalles) {
            detalle_cotizacion det = new detalle_cotizacion();
            det.setIdCotizacion(generatedId);
            det.setIdProducto(dDto.getIdProducto());
            det.setIdGramaje(dDto.getIdGramaje());
            det.setIdTipoUnidad(dDto.getIdTipoUnidad());
            det.setCantidad(dDto.getCantidad());
            det.setDescripcion(dDto.getDescripcion());
            // precioUnitario is what the seller enters directly
            det.setPrecioUnitario(dDto.getPrecioUnitario());
            // total is set; trigger calculates subtotal and igv
            det.setTotal(dDto.getTotal());
            detRepository.save(det);
        }

        // 3. Generar PDF
        entityManager.flush();
        entityManager.clear();

        List<detalle_cotizacion> savedEntities = detRepository.findByIdCotizacion(generatedId);
        List<DetalleCotizacionDto> detallesParaPdf = new ArrayList<>();
        for (detalle_cotizacion ent : savedEntities) {
            DetalleCotizacionDto d = new DetalleCotizacionDto();
            d.setIdProducto(ent.getIdProducto());
            d.setCantidad(ent.getCantidad());
            d.setDescripcion(ent.getDescripcion());
            d.setPrecioUnitario(ent.getPrecioUnitario());
            d.setSubtotal(ent.getSubtotal());
            d.setIgv(ent.getIgv());
            d.setTotal(ent.getTotal());
            d.setIdTipoUnidad(ent.getIdTipoUnidad());

            producto p = prodRepository.findById(ent.getIdProducto()).orElse(null);
            if (p != null)
                d.setNombreProducto(p.getNombre());

            if (ent.getIdTipoUnidad() != null) {
                TipoUnidad tu = unitRepository.findById(ent.getIdTipoUnidad().intValue()).orElse(null);
                if (tu != null)
                    d.setTipoUnidad(tu.getTipo());
            }

            detallesParaPdf.add(d);
        }

        byte[] pdfBytes = generarPDF(generatedId, dto, detallesParaPdf, imagenes);

        // 4. Actualizar cotización con el PDF
        cotizacion saved = cotRepository.findById(generatedId)
                .orElseThrow(() -> new Exception("No se pudo recuperar la cotización generada"));
        saved.setPdfArchivo(pdfBytes);
        cotRepository.save(saved);

        return generatedId;
    }

    private String recuperarUltimoId(Long idVendedor) {
        // Esta es una solución temporal. Lo ideal es que el trigger o un procedimiento
        // devuelva el ID.
        // Pero dadas las restricciones, buscaremos por vendedor y fecha.
        return cotRepository.findAll().stream()
                .filter(c -> c.getIdVendedor().equals(idVendedor))
                .sorted((c1, c2) -> c2.getFechaEmision().compareTo(c1.getFechaEmision()))
                .findFirst()
                .map(cotizacion::getId)
                .orElseThrow(() -> new RuntimeException("No se pudo recuperar el ID generado por el trigger"));
    }

    private byte[] generarPDF(String id, CotizacionRequestDto dto, List<DetalleCotizacionDto> detalles,
            List<MultipartFile> imagenes) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Cargar plantilla usando ClassLoader para mayor compatibilidad
        org.springframework.core.io.Resource resource = new org.springframework.core.io.ClassPathResource(
                "templates/hoja_membretada.pdf");

        if (resource.exists()) {
            PdfReader reader = new PdfReader(resource.getInputStream());
            PdfStamper stamper = new PdfStamper(reader, out);
            PdfContentByte canvas = stamper.getOverContent(1);

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.BLACK);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);

            // Título e ID - Posicionamiento según la hoja membretada (ajustar coordenadas
            // si es necesario)
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT, new Phrase("COTIZACIÓN N°: " + id, titleFont), 550,
                    695, 0);

            usuario vendedor = null;
            if (dto.getIdVendedor() != null) {
                vendedor = cliRepository.findUsuarioByProcedure(dto.getIdVendedor()).orElse(null);
            }
            String venName = (vendedor != null
                    ? vendedor.getNombre() + " " + (vendedor.getApellido() != null ? vendedor.getApellido() : "")
                    : "ID: " + dto.getIdVendedor());
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("VENDEDOR: " + venName.toUpperCase(), boldFont), 550, 680, 0);

            usuario cliente = cliRepository.findById(dto.getIdCliente()).orElse(null);
            String cliName = (cliente != null
                    ? cliente.getNombre() + " " + (cliente.getApellido() != null ? cliente.getApellido() : "")
                    : "N/A");

            // Bloque de información del cliente
            ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
                    new Phrase("CLIENTE: " + cliName.toUpperCase(), boldFont), 50, 710, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
                    new Phrase("FECHA: "
                            + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                            normalFont),
                    50, 695, 0);

            String validezTexto = dto.getDiasCredito() == 0 ? "Contra entrega" : dto.getDiasCredito() + " días";
            ColumnText.showTextAligned(canvas, Element.ALIGN_LEFT,
                    new Phrase("DÍAS CRÉDITO: " + validezTexto, normalFont), 50, 680, 0);

            // Tabla de Detalles
            PdfPTable table = new PdfPTable(7);
            table.setTotalWidth(520);
            // "UNIDAD", "CANT.", "PRODUCTO", "DESCRIPCIÓN", "P.UNIT", "IGV", "TOTAL"
            table.setWidths(new float[] { 1.5f, 1f, 3f, 4f, 1.5f, 1.5f, 1.5f });
            table.setLockedWidth(true);

            // Estilo de cabecera
            PdfPCell cellHeader = new PdfPCell();
            cellHeader.setBackgroundColor(new Color(230, 230, 230));
            cellHeader.setPadding(5);

            String[] headers = { "UNIDAD", "CANT", "PRODUCTO", "DESCRIPCIÓN", "P.UNIT", "IGV", "TOTAL" };
            for (String h : headers) {
                cellHeader.setPhrase(new Phrase(h, boldFont));
                table.addCell(cellHeader);
            }

            double totalAcumulado = detalles.stream().mapToDouble(d -> d.getTotal() != null ? d.getTotal() : 0.0).sum();

            for (DetalleCotizacionDto d : detalles) {
                table.addCell(new Phrase(d.getTipoUnidad() != null ? d.getTipoUnidad() : "N/A", normalFont));
                table.addCell(new Phrase(String.valueOf(d.getCantidad()), normalFont));
                table.addCell(new Phrase(d.getNombreProducto() != null ? d.getNombreProducto() : "N/A", normalFont));
                table.addCell(new Phrase(d.getDescripcion(), normalFont));
                table.addCell(new Phrase(
                        "S/ " + String.format("%.2f", d.getPrecioUnitario() != null ? d.getPrecioUnitario() : 0.0),
                        normalFont));
                table.addCell(
                        new Phrase("S/ " + String.format("%.2f", d.getIgv() != null ? d.getIgv() : 0.0), normalFont));
                table.addCell(new Phrase("S/ " + String.format("%.2f", d.getTotal() != null ? d.getTotal() : 0.0),
                        normalFont));
            }

            // Posicionar tabla (ajustar el 650 según el espacio en blanco de la hoja)
            table.writeSelectedRows(0, -1, 40, 650, canvas);

            // Totales
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("TOTAL FINAL: S/ " + String.format("%.2f", totalAcumulado), titleFont), 550, 130, 0);

            // Static text at the bottom right
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("Ruc: 20613237284", normalFont), 550, 100, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("Cuenta BCP: 1917111639035 (Soluciones Graficas Risco Sac)", normalFont),
                    550, 85, 0);
            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("CCI: 00219100711163903553 (Soluciones Graficas Risco Sac)", normalFont),
                    550, 70, 0);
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
            tableInfo.addCell(getCell("Cliente: " + (cliente != null
                    ? cliente.getNombre() + " " + (cliente.getApellido() != null ? cliente.getApellido() : "")
                    : "N/A"), Element.ALIGN_LEFT, boldFont));

            usuario vendedorFallback = null;
            if (dto.getIdVendedor() != null) {
                vendedorFallback = cliRepository.findUsuarioByProcedure(dto.getIdVendedor()).orElse(null);
            }
            String vName = (vendedorFallback != null
                    ? vendedorFallback.getNombre() + " "
                            + (vendedorFallback.getApellido() != null ? vendedorFallback.getApellido() : "")
                    : "ID: " + dto.getIdVendedor());
            tableInfo.addCell(getCell("Vendedor: " + vName.toUpperCase(), Element.ALIGN_RIGHT, normalFont));

            tableInfo.addCell(getCell(
                    "Fecha: " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    Element.ALIGN_LEFT, normalFont));
            tableInfo.addCell(getCell(
                    "Válidez: " + (dto.getDiasCredito() == 0 ? "Contra entrega" : dto.getDiasCredito() + " días"),
                    Element.ALIGN_RIGHT, normalFont));

            document.add(tableInfo);
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 1.5f, 1f, 3f, 4f, 1.5f, 1.5f, 1.5f });

            table.addCell(new PdfPCell(new Phrase("UNIDAD", boldFont)));
            table.addCell(new PdfPCell(new Phrase("CANT.", boldFont)));
            table.addCell(new PdfPCell(new Phrase("PRODUCTO", boldFont)));
            table.addCell(new PdfPCell(new Phrase("DESCRIPCIÓN", boldFont)));
            table.addCell(new PdfPCell(new Phrase("P. UNIT", boldFont)));
            table.addCell(new PdfPCell(new Phrase("IGV", boldFont)));
            table.addCell(new PdfPCell(new Phrase("TOTAL", boldFont)));

            double totalAcumulado = detalles.stream().mapToDouble(d -> d.getTotal() != null ? d.getTotal() : 0.0).sum();

            for (DetalleCotizacionDto d : detalles) {
                table.addCell(new Phrase(d.getTipoUnidad() != null ? d.getTipoUnidad() : "N/A", normalFont));
                table.addCell(new Phrase(String.valueOf(d.getCantidad()), normalFont));
                table.addCell(new Phrase(d.getNombreProducto() != null ? d.getNombreProducto() : "N/A", normalFont));
                table.addCell(new Phrase(d.getDescripcion(), normalFont));
                table.addCell(new Phrase(
                        "S/ " + String.format("%.2f", d.getPrecioUnitario() != null ? d.getPrecioUnitario() : 0.0),
                        normalFont));
                table.addCell(
                        new Phrase("S/ " + String.format("%.2f", d.getIgv() != null ? d.getIgv() : 0.0), normalFont));
                table.addCell(new Phrase("S/ " + String.format("%.2f", d.getTotal() != null ? d.getTotal() : 0.0),
                        normalFont));
            }
            document.add(table);
            document.add(new Paragraph(" "));
            Paragraph total = new Paragraph("TOTAL FINAL: S/ " + String.format("%.2f", totalAcumulado), boldFont);
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            document.add(new Paragraph(" "));
            Paragraph footer1 = new Paragraph("Esta es una cotización referencial sujeta a cambios sin previo aviso.",
                    normalFont);
            footer1.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer1);
            Paragraph footer2 = new Paragraph("Gracias por su preferencia.", normalFont);
            footer2.setAlignment(Element.ALIGN_RIGHT);
            document.add(footer2);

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

        gasto_detalle gasto = new gasto_detalle();
        gasto.setId_detalle(dto.getIdDetalle()); // Attach to the specific detail item
        // Use descripcion for description, or we can use observacion for category, etc.
        gasto.setDescripcion(dto.getDescripcion());
        gasto.setObservacion(dto.getCategoria()); // Saving category in observacion as gasto_detalle doesn't have a
                                                  // category field
        gasto.setCosto(dto.getMonto());
        gasto.setFecha_pago(new java.sql.Timestamp(System.currentTimeMillis()));
        gasto.setEstado_pago("PAGADO"); // Or whatever makes sense

        gastoRepository.save(gasto);
        cotRepository.save(cot);
    }

    public List<gasto_detalle> obtenerGastos(String idCotizacion) {
        return gastoRepository.findByCotizacionId(idCotizacion);
    }

    public ResumenFinancieroDto obtenerResumenFinanciero(String idCotizacion) {
        cotizacion cot = obtenerPorId(idCotizacion);
        // Ingresos = sum of total from each detail
        List<detalle_cotizacion> detalles = detRepository.findByIdCotizacion(idCotizacion);
        double ingresos = detalles.stream()
                .mapToDouble(d -> d.getTotal() != null ? d.getTotal() : 0.0)
                .sum();
        // Gastos = sum of costo from gasto_detalle linked to this cotizacion
        double gastos = gastoRepository.findByCotizacionId(idCotizacion).stream()
                .mapToDouble(g -> g.getCosto() != null ? g.getCosto() : 0.0)
                .sum();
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

    public usuario obtenerUsuarioPorId(Long id) {
        return cliRepository.findUsuarioByProcedure(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }
}
