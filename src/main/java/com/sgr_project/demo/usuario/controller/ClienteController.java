package com.sgr_project.demo.usuario.controller;

import com.sgr_project.demo.common.ApiResponse;
import com.sgr_project.demo.common.PeruApiIntegrationService;
import com.sgr_project.demo.usuario.dto.ClienteDto;
import com.sgr_project.demo.usuario.dto.ClienteRequestDto;
import com.sgr_project.demo.usuario.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private PeruApiIntegrationService peruApiService;

    @GetMapping
    @PreAuthorize("hasAnyRole('1', '2')")
    public ResponseEntity<ApiResponse<List<ClienteDto>>> listar() {
        return ResponseEntity.ok(ApiResponse.ok("Clientes obtenidos", clienteService.listarClientes()));
    }

    @PostMapping
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<ClienteDto>> crear(@RequestBody ClienteRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Cliente creado exitosamente", clienteService.crearCliente(dto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<ClienteDto>> actualizar(@PathVariable Long id, @RequestBody ClienteRequestDto dto) {
        return ResponseEntity.ok(ApiResponse.ok("Cliente actualizado", clienteService.actualizarCliente(id, dto)));
    }

    @PatchMapping("/{id}/estado/{estado}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<Void>> cambiarEstado(@PathVariable Long id, @PathVariable int estado) {
        clienteService.cambiarEstadoCliente(id, estado);
        return ResponseEntity.ok(ApiResponse.ok(estado == 1 ? "Cliente activado" : "Cliente desactivado"));
    }

    // ─── INTEGRACIÓN SUNAT / RENIEC ──────────────────────────────────────────

    @GetMapping("/consulta/dni/{dni}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<PeruApiIntegrationService.ApiPersonaData>> consultarDni(@PathVariable String dni) {
        PeruApiIntegrationService.ApiPersonaData data = peruApiService.consultarDni(dni);
        if (data != null) {
            return ResponseEntity.ok(ApiResponse.ok("Datos de RENIEC obtenidos", data));
        } else {
            return ResponseEntity.badRequest().body(ApiResponse.error("No se encontraron datos para el DNI"));
        }
    }

    @GetMapping("/consulta/ruc/{ruc}")
    @PreAuthorize("hasRole('2')")
    public ResponseEntity<ApiResponse<PeruApiIntegrationService.ApiPersonaData>> consultarRuc(@PathVariable String ruc) {
        PeruApiIntegrationService.ApiPersonaData data = peruApiService.consultarRuc(ruc);
        if (data != null) {
            return ResponseEntity.ok(ApiResponse.ok("Datos de SUNAT obtenidos", data));
        } else {
            return ResponseEntity.badRequest().body(ApiResponse.error("No se encontraron datos para el RUC"));
        }
    }
}
