package com.sgr_project.demo.usuario.controller;

import com.sgr_project.demo.usuario.entity.usuario;
import com.sgr_project.demo.usuario.repository.usuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import java.util.List;

@RestController
@RequestMapping("/usuario")
public class usuarioController {
    @Autowired
    private usuarioRepository usuarioRepository;

    @GetMapping
    public List<usuario> getAllUsuarios() {
        return usuarioRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteUsuario(@PathVariable Long id) {
        usuarioRepository.deleteById(id);
    }

    @PostMapping
    public usuario createUsuario(@RequestBody usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @PutMapping("/{id}")
    public usuario updateUsuario(@PathVariable Long id, @RequestBody usuario usuarioDetails) {
        usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        usuario.setNombre(usuarioDetails.getNombre());
        usuario.setApellido(usuarioDetails.getApellido());
        usuario.setCorreo(usuarioDetails.getCorreo());
        usuario.setPassword(usuarioDetails.getPassword());
        usuario.setTelefono(usuarioDetails.getTelefono());
        usuario.setEstado(usuarioDetails.getEstado());
        usuario.setMfaSecret(usuarioDetails.getMfaSecret());
        return usuarioRepository.save(usuario);
    }
}
