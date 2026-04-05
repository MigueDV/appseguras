package pe.edu.idat.examen_final.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.edu.idat.examen_final.entity.Auditoria;
import pe.edu.idat.examen_final.repository.AuditoriaRepository;

import java.time.LocalDateTime;



@Service
public class AuditoriaService {

    @Autowired
    private AuditoriaRepository auditoriaRepo;

    public void registrar(String usuario, String accion, String resultado) {
        Auditoria a = new Auditoria();
        a.setUsuario(usuario);
        a.setAccion(accion);
        a.setResultado(resultado);
        a.setFecha(LocalDateTime.now());    

        auditoriaRepo.save(a);
    }

    public void registrarLogin(String username, boolean exito) {
        registrar(username, "Login", exito ? "OK" : "ERROR");
    }

    public void registrarLogout(String username) {
        registrar(username, "Logout", "OK");
    }

    public void registrarRegistroUsuario(String username) {
        registrar(username, "Registro de Usuario", "OK");
    }

    public void registrarRegistroPlanilla(String username) {
        registrar(username, "Registro de Boleta", "OK");
    }
}