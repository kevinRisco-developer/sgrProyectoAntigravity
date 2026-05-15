package com.sgr_project.demo.cotizacion.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sgr_project.demo.common.ApiResponse;
import com.sgr_project.demo.cotizacion.dto.CotizacionRequestDto;
import com.sgr_project.demo.cotizacion.dto.DetalleCotizacionDto;
import com.sgr_project.demo.cotizacion.dto.GastoRequestDto;
import com.sgr_project.demo.cotizacion.dto.ResumenFinancieroDto;
import com.sgr_project.demo.gasto.entity.gasto_detalle;
import com.sgr_project.demo.cotizacion.entity.TipoUnidad;
import com.sgr_project.demo.cotizacion.entity.cotizacion;
import com.sgr_project.demo.cotizacion.service.QuotationEngineService;
import com.sgr_project.demo.producto.entity.producto;
import com.sgr_project.demo.producto.entity.gramaje;
import com.sgr_project.demo.usuario.entity.usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/engine/cotizaciones")
public class QuotationEngineController {

    @Autowired
    private QuotationEngineService service;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/buscar/clientes")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<usuario>>> buscarClientes(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok("Clientes encontrados", service.buscarClientes(q)));
    }

    @GetMapping("/buscar/productos")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<producto>>> buscarProductos(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok("Productos encontrados", service.buscarProductos(q)));
    }

    @GetMapping("/buscar/unidades")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<TipoUnidad>>> buscarUnidades(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok("Unidades encontradas", service.buscarUnidades(q)));
    }

    @GetMapping("/buscar/gramajes/{idProducto}")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<gramaje>>> buscarGramajesPorProducto(@PathVariable Long idProducto) {
        return ResponseEntity.ok(ApiResponse.ok("Gramajes encontrados", service.buscarGramajesPorProducto(idProducto)));
    }

    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<String>> crearCotizacion(
            @RequestPart("cotizacion") String cotizacionJson,
            @RequestPart("detalles") String detallesJson,
            @RequestPart(value = "imagenes", required = false) List<MultipartFile> imagenes) throws Exception {
        
        CotizacionRequestDto dto = objectMapper.readValue(cotizacionJson, CotizacionRequestDto.class);
        List<DetalleCotizacionDto> detalles = Arrays.asList(objectMapper.readValue(detallesJson, DetalleCotizacionDto[].class));

        String idGenerado = service.crearCotizacionCompleta(dto, detalles, imagenes);
        
        return ResponseEntity.ok(ApiResponse.ok("Cotización " + idGenerado + " creada exitosamente"));
    }

    @GetMapping("/vendedor/{idVendedor}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<List<cotizacion>>> listarPorVendedor(@PathVariable Long idVendedor) {
        return ResponseEntity.ok(ApiResponse.ok("Lista de cotizaciones", service.listarPorVendedor(idVendedor)));
    }

    @GetMapping("/todas")
    @PreAuthorize("hasRole('1')")
    public ResponseEntity<ApiResponse<List<cotizacion>>> listarTodas() {
        return ResponseEntity.ok(ApiResponse.ok("Todas las cotizaciones", service.listarTodas()));
    }

    @GetMapping("/pdf/{id}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<byte[]> obtenerPdf(@PathVariable String id) {
        try {
            byte[] pdf = service.regenerarPDF(id);
            return ResponseEntity.ok()
                    .header("Content-Type", "application/pdf")
                    .header("Content-Disposition", "inline; filename=cotizacion_" + id + ".pdf")
                    .body(pdf);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/gastos")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<String>> registrarGasto(@RequestBody GastoRequestDto dto) {
        try {
            service.registrarGasto(dto);
            return ResponseEntity.ok(ApiResponse.ok("Gasto registrado exitosamente"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/gastos/{id}")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<gasto_detalle>>> obtenerGastos(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Gastos de la cotización", service.obtenerGastos(id)));
    }

    @GetMapping("/detalles/{id}")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<com.sgr_project.demo.cotizacion.entity.detalle_cotizacion>>> obtenerDetalles(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Detalles de la cotización", service.obtenerDetalles(id)));
    }

    @GetMapping("/finanzas/{id}")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<ResumenFinancieroDto>> obtenerResumenFinanciero(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.ok("Resumen financiero", service.obtenerResumenFinanciero(id)));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<String>> actualizarEstado(@PathVariable String id, @RequestParam int estado) {
        try {
            service.actualizarEstado(id, estado);
            return ResponseEntity.ok(ApiResponse.ok("Estado actualizado"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/usuario/{id}")
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<usuario>> obtenerUsuario(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok("Usuario encontrado", service.obtenerUsuarioPorId(id)));
    }
}
