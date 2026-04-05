package pe.edu.idat.examen_final.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pe.edu.idat.examen_final.entity.Planilla;
import pe.edu.idat.examen_final.entity.Usuario;




public interface PlanillaRepository extends JpaRepository<Planilla, Long> {
    Optional<Planilla> findByUsuarioId(Long usuarioId);
    Optional<Planilla> findByUsuario(Usuario usuario); 
}