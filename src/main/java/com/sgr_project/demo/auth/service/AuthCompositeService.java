package com.sgr_project.demo.auth.service;

import com.sgr_project.demo.auth.dto.AuthRequestDto;
import com.sgr_project.demo.auth.dto.AuthResponseDto;
import com.sgr_project.demo.auth.dto.MfaVerifyDto;
import com.sgr_project.demo.security.JwtUtil;
import com.sgr_project.demo.usuario.entity.usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthCompositeService {

    // ─── Constantes de Roles ────────────────────────────────────────────────
    // Ajustar aquí si los IDs de rol en la BD son distintos
    private static final int ROL_ADMINISTRADOR = 1;
    private static final int ROL_VENDEDOR      = 2;
    private static final int ROL_CLIENTE       = 3;
    // ────────────────────────────────────────────────────────────────────────

    @Autowired
    private AuthAtomicService authAtomicService;

    @Autowired
    private MfaAtomicService mfaAtomicService;

    @Autowired
    private JwtUtil jwtUtil;

    @Transactional
    public AuthResponseDto iniciarSesionUsuarioInterno(AuthRequestDto request) {

        // 1. Obtener usuario
        Optional<usuario> userOpt = authAtomicService.obtenerUsuarioInterno(request.getCorreo());
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Credenciales inválidas o usuario no encontrado");
        }

        usuario user = userOpt.get();

        // 2. Validar contraseña
        if (!authAtomicService.validarCredencialesUsuarioInterno(user, request.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        // 3. BIFURCACIÓN POR ROL: Cliente → JWT directo | Admin/Vendedor → MFA
        if (user.getIdRol() == ROL_CLIENTE) {
            // ── FLUJO CLIENTE: Acceso directo sin MFA ──────────────────────
            String token = jwtUtil.generateToken(user.getCorreo(), user.getIdRol());
            return AuthResponseDto.builder()
                    .token(token)
                    .mfaRequired(false)
                    .requiresMfaSetup(false)
                    .userId(user.getId())
                    .role(user.getIdRol())
                    .message("Sesión iniciada correctamente")
                    .build();
        }

        // ── FLUJO ADMIN / VENDEDOR: Verificación de MFA ────────────────────
        if (user.getMfaSecret() == null || user.getMfaSecret().isEmpty()) {
            // Primer login: generar secreto y devolver QR para configurar Google Authenticator
            String newSecret = mfaAtomicService.generateMfaSecret();
            user.setMfaSecret(newSecret);
            authAtomicService.guardarUsuario(user);

            String qrCodeUrl = mfaAtomicService.generateQrCodeImageUri(newSecret, user.getCorreo());

            return AuthResponseDto.builder()
                    .requiresMfaSetup(true)
                    .mfaRequired(true)
                    .mfaQrUrl(qrCodeUrl)
                    .message("Por favor configure Google Authenticator antes de continuar.")
                    .build();
        }

        // Ya tiene MFA configurado → pedir el código
        return AuthResponseDto.builder()
                .requiresMfaSetup(false)
                .mfaRequired(true)
                .message("Se requiere el código de Google Authenticator.")
                .build();
    }

    @Transactional
    public AuthResponseDto validarMfaYGenerarToken(MfaVerifyDto request) {

        Optional<usuario> userOpt = authAtomicService.obtenerUsuarioInterno(request.getCorreo());
        if (userOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }

        usuario user = userOpt.get();

        // Doble-chequeo: un cliente no debería llegar a este endpoint
        if (user.getIdRol() == ROL_CLIENTE) {
            throw new RuntimeException("Los clientes no requieren verificación MFA");
        }

        if (user.getMfaSecret() == null || user.getMfaSecret().isEmpty()) {
            throw new RuntimeException("MFA no configurado para este usuario");
        }

        boolean isValidCode = mfaAtomicService.formatAndValidateCode(user.getMfaSecret(), request.getMfaCode());
        if (!isValidCode) {
            throw new RuntimeException("Código MFA incorrecto");
        }

        String token = jwtUtil.generateToken(user.getCorreo(), user.getIdRol());

        return AuthResponseDto.builder()
                .token(token)
                .mfaRequired(false)
                .requiresMfaSetup(false)
                .userId(user.getId())
                .role(user.getIdRol())
                .message("Sesión iniciada correctamente")
                .build();
    }
}
