package pe.edu.idat.examen_final.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.idat.examen_final.dto.PlanillaDTO;
import pe.edu.idat.examen_final.entity.Planilla;
import pe.edu.idat.examen_final.entity.Usuario;
import pe.edu.idat.examen_final.exception.BoletaNoRegistradaException;


import pe.edu.idat.examen_final.repository.PlanillaRepository;
import pe.edu.idat.examen_final.security.CryptoService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class PlanillaService {

    @Autowired
    private PlanillaRepository planillaRepo;

    private static final Logger logger = LoggerFactory.getLogger(PlanillaService.class);

    @Autowired
    private CryptoService cryptoService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuditoriaService auditoriaService;

    public Planilla registrarPlanilla(PlanillaDTO dto, String adminUsername){
        logger.info("Iniciando registro de liquidación para usuario ID: {}", dto.getUsuarioId());

        try {
            Usuario u = usuarioService.obtenerPorId(dto.getUsuarioId());

            Planilla p = new Planilla();
            p.setUsuario(u);
            p.setSalariobase(dto.getSalariobase());
            p.setVacaciones(dto.getVacaciones());
            p.setGratificacion(dto.getGratificacion());
            p.setCts(dto.getCts());
            p.setTotal(dto.getTotal());

            logger.debug("Encriptando datos sensibles de la planilla...");

            p.setSalariobase(cryptoService.encrypt(dto.getSalariobase()));
            p.setVacaciones(cryptoService.encrypt(dto.getVacaciones()));
            p.setGratificacion(cryptoService.encrypt(dto.getGratificacion()));
            p.setCts(cryptoService.encrypt(dto.getCts()));
            p.setTotal(cryptoService.encrypt(dto.getTotal()));

            planillaRepo.save(p);

            // LOG NORMAL
            logger.info("Planilla de liquidación registrada correctamente para usuario: {} por admin: {}", 
                        u.getUsername(), adminUsername);

            // LOG DE AUDITORIA (archivo)
            logger.info("AUDITORIA -> Admin: {} | Acción: Registro de liquidación para usuario: {}", 
                        adminUsername, u.getUsername());

            // AUDITORIA EN BD
            auditoriaService.registrar(
                adminUsername,
                "Registro de liquidación para usuario: " + u.getUsername(),
                "OK"
            );

            return p;

        } catch (Exception e) {

            // LOG ERROR
            logger.error("Error al registrar planilla de liquidación para usuario ID {}: {}", 
                        dto.getUsuarioId(), e.getMessage());

            // AUDITORIA ERROR EN BD
            auditoriaService.registrar(
                adminUsername,
                "Registro de Liquidación para usuario ID: " + dto.getUsuarioId(),
                "ERROR"
            );

            throw e;
        }
    }
    // Ver boleta de pago de un usuario
    public Planilla verPlanillaEmpleado(Long usuarioId){
        Usuario u = usuarioService.obtenerPorId(usuarioId);

        Planilla p = planillaRepo.findByUsuario(u)
                .orElseThrow(() -> new BoletaNoRegistradaException("Boleta de Liquidación no publicada"));

        // Desencriptar campos sensibles antes de mostrar
        p.setSalariobase(cryptoService.decrypt(p.getSalariobase()));
        p.setVacaciones(cryptoService.decrypt(p.getVacaciones()));
        p.setGratificacion(cryptoService.decrypt(p.getGratificacion()));
        p.setCts(cryptoService.decrypt(p.getCts()));
        p.setTotal(cryptoService.decrypt(p.getTotal()));

        return p;
    }
}