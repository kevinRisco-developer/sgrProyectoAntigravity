package com.sgr_project.demo.auth.service;

import com.sgr_project.demo.usuario.entity.usuario;
import com.sgr_project.demo.usuario.repository.usuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthAtomicService {

    @Autowired
    private usuarioRepository usuarioRep;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Optional<usuario> obtenerUsuarioInterno(String correo) {
        return usuarioRep.findByCorreo(correo);
    }

    /**
     * Valida la contraseña usando BCrypt.
     * La contraseña en la BD debe estar hasheada previamente con BCrypt.
     * Usa el endpoint /api/dev/migrar-passwords para migrar contraseñas en texto plano.
     */
    public boolean validarCredencialesUsuarioInterno(usuario user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }

    public usuario guardarUsuario(usuario user) {
        return usuarioRep.save(user);
    }

}
