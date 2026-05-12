package com.sgr_project.demo.auth.controller;

import com.sgr_project.demo.auth.dto.AuthRequestDto;
import com.sgr_project.demo.auth.dto.AuthResponseDto;
import com.sgr_project.demo.auth.dto.MfaVerifyDto;
import com.sgr_project.demo.auth.service.AuthCompositeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthCompositeService authCompositeService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequestDto request) {
        try {
            AuthResponseDto response = authCompositeService.iniciarSesionUsuarioInterno(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/mfa-verify")
    public ResponseEntity<?> mfaVerify(@RequestBody MfaVerifyDto request) {
        try {
            AuthResponseDto response = authCompositeService.validarMfaYGenerarToken(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
