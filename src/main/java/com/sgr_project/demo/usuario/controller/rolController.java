package com.sgr_project.demo.usuario.controller;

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
import com.sgr_project.demo.usuario.entity.rol;
import com.sgr_project.demo.usuario.repository.rolRepository;

@RestController
@RequestMapping("/rol")
public class rolController {
    @Autowired
    private rolRepository rolRepository;

    @GetMapping
    public List<rol> getAllRoles() {
        return rolRepository.findAll();
    }

    @DeleteMapping("/{id}")
    public void deleteRol(@PathVariable Long id) {
        rolRepository.deleteById(id);
    }

    @PostMapping
    public rol createRol(@RequestBody rol rol) {
        return rolRepository.save(rol);
    }

    @PutMapping("/{id}")
    public rol updateRol(@PathVariable Long id, @RequestBody rol rolDetails) {
        rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id));
        rol.setNombre(rolDetails.getNombre());
        return rolRepository.save(rol);
    }
}
