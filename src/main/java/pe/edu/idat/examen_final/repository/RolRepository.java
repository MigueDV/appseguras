package pe.edu.idat.examen_final.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.idat.examen_final.entity.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
}