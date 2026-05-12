package com.sgr_project.demo.usuario.service;

import com.sgr_project.demo.common.EmailService;
import com.sgr_project.demo.common.PasswordGeneratorUtil;
import com.sgr_project.demo.usuario.dto.ClienteDto;
import com.sgr_project.demo.usuario.dto.ClienteRequestDto;
import com.sgr_project.demo.usuario.entity.usuario;
import com.sgr_project.demo.usuario.repository.usuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteService {

    @Autowired
    private usuarioRepository usuarioRep;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    // Rol 3 = Cliente
    private static final int ROL_CLIENTE = 3;

    public List<ClienteDto> listarClientes() {
        return usuarioRep.findByIdRol(ROL_CLIENTE).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ClienteDto obtenerCliente(Long id) {
        return usuarioRep.findById(id)
                .filter(u -> u.getIdRol() == ROL_CLIENTE)
                .map(this::toDto)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    public ClienteDto crearCliente(ClienteRequestDto request) {
        if (usuarioRep.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El correo ya está registrado: " + request.getCorreo());
        }

        usuario entity = new usuario();
        entity.setId(request.getIdUsuario());
        entity.setNombre(request.getNombre());
        entity.setApellido(request.getApellido());
        entity.setCorreo(request.getCorreo());
        entity.setTelefono(request.getTelefono());
        entity.setEstado(1);
        entity.setIdRol(ROL_CLIENTE);
        entity.setFechaCreacion(Timestamp.valueOf(LocalDateTime.now()));

        // Generar contraseña y cifrar
        String rawPassword = PasswordGeneratorUtil.generarPassword(8);
        entity.setPassword(passwordEncoder.encode(rawPassword));

        usuario saved = usuarioRep.save(entity);

        // Enviar correo de forma asíncrona (se recomienda en producción, por ahora síncrono está bien)
        try {
            emailService.enviarCredencialesCliente(saved.getCorreo(), saved.getCorreo(), rawPassword);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("No se pudo enviar el correo a: " + saved.getCorreo());
            // No bloqueamos la creación del usuario si falla el correo.
        }

        return toDto(saved);
    }

    public ClienteDto actualizarCliente(Long id, ClienteRequestDto request) {
        usuario entity = usuarioRep.findById(id)
                .filter(u -> u.getIdRol() == ROL_CLIENTE)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        // Validar si cambia el correo que no exista ya
        if (!entity.getCorreo().equals(request.getCorreo()) && usuarioRep.existsByCorreo(request.getCorreo())) {
            throw new RuntimeException("El nuevo correo ya está en uso");
        }

        entity.setNombre(request.getNombre());
        entity.setApellido(request.getApellido());
        entity.setCorreo(request.getCorreo());
        entity.setTelefono(request.getTelefono());

        return toDto(usuarioRep.save(entity));
    }

    public void cambiarEstadoCliente(Long id, int estado) {
        usuario entity = usuarioRep.findById(id)
                .filter(u -> u.getIdRol() == ROL_CLIENTE)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
        entity.setEstado(estado);
        usuarioRep.save(entity);
    }

    private ClienteDto toDto(usuario u) {
        ClienteDto dto = new ClienteDto();
        dto.setIdUsuario(u.getId());
        dto.setNombre(u.getNombre());
        dto.setApellido(u.getApellido());
        dto.setCorreo(u.getCorreo());
        dto.setTelefono(u.getTelefono());
        dto.setEstado(u.getEstado());
        if (u.getFechaCreacion() != null) {
            dto.setFechaCreacion(u.getFechaCreacion().toLocalDateTime());
        }
        return dto;
    }
}
