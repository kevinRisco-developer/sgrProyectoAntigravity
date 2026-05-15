package com.sgr_project.demo.usuario.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.sgr_project.demo.usuario.entity.usuario;

import java.util.Optional;

public interface usuarioRepository extends JpaRepository<usuario, Long> {
    Optional<usuario> findByCorreo(String correo);
    java.util.List<usuario> findByIdRol(int idRol);
    boolean existsByCorreo(String correo);

    // Búsqueda para Autocomplete de Clientes (Rol 3)
    @Query("SELECT u FROM usuario u WHERE u.idRol = 3 AND (" +
           "CAST(u.id AS string) LIKE %:q% OR " +
           "LOWER(u.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(u.apellido) LIKE LOWER(CONCAT('%', :q, '%')))")
    java.util.List<usuario> buscarClientesParaCotizacion(@Param("q") String q);

    @Query(value = "CALL returnUsuarioByIdUsuario(:id)", nativeQuery = true)
    Optional<usuario> findUsuarioByProcedure(@Param("id") Long id);
}
