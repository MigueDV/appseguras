package pe.edu.idat.examen_final.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.edu.idat.examen_final.dto.UsuarioDTO;
import pe.edu.idat.examen_final.entity.Planilla;
import pe.edu.idat.examen_final.entity.Usuario;
import pe.edu.idat.examen_final.dto.LoginDTO;

import pe.edu.idat.examen_final.exception.BoletaNoRegistradaException;
import pe.edu.idat.examen_final.exception.NegocioException;
import pe.edu.idat.examen_final.exception.RecursoNoEncontradoException;
import pe.edu.idat.examen_final.repository.PlanillaRepository;
import pe.edu.idat.examen_final.repository.RolRepository;
import pe.edu.idat.examen_final.repository.UsuarioRepository;
import pe.edu.idat.examen_final.security.CryptoService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;

import pe.edu.idat.examen_final.entity.Rol;


@Service
public class UsuarioService {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private RolRepository rolRepository;
    @Autowired private PlanillaRepository planillaRepository;
    @Autowired private AuditoriaService auditoriaService;
    @Autowired private CryptoService cryptoService;

    

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + id));
    }

    public Usuario login(LoginDTO dto){
        Usuario u = usuarioRepository.findByUsername(dto.getUsername())
                .orElseThrow(() -> {
                    auditoriaService.registrarLogin(dto.getUsername(), false);
                    return new NegocioException("Usuario o contraseña incorrecta");
                });

        if(!passwordEncoder.matches(dto.getPassword(), u.getPassword())){
            auditoriaService.registrarLogin(dto.getUsername(), false);
            throw new NegocioException("Usuario o contraseña incorrecta");
        }

        auditoriaService.registrarLogin(u.getUsername(), true);
        return u;
    }

    public Usuario registrarEmpleado(UsuarioDTO dto){
        if(usuarioRepository.findByUsername(dto.getUsername()).isPresent())
            throw new NegocioException("Usuario ya existe");

        Usuario u = new Usuario();
        u.setUsername(dto.getUsername());
        u.setPassword(passwordEncoder.encode(dto.getPassword()));
        u.setNombreCompleto(dto.getNombreCompleto());
        u.setDni(cryptoService.encrypt(dto.getDni()));
        Rol rol = rolRepository.findByNombre("EMPLEADO")
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol EMPLEADO no encontrado"));
        u.setRol(rol);

        usuarioRepository.save(u);
        auditoriaService.registrarRegistroUsuario(u.getUsername());
        return u;
    }

    public List<Usuario> listarEmpleados() {
        List<Usuario> empleados = usuarioRepository.findAllByRolNombre("EMPLEADO");
        
        for (Usuario emp : empleados) {
            try {
                emp.setDni(cryptoService.decrypt(emp.getDni())); // Descifra el DNI
            } catch (Exception e) {
                emp.setDni("ERROR DESCIFRADO");
            }
        }
        return empleados;
    }

    public Planilla verPlanillaEmpleado(Long usuarioId){
        Usuario u = obtenerPorId(usuarioId);

        Planilla p = planillaRepository.findByUsuario(u)
                .orElseThrow(() -> new BoletaNoRegistradaException("Boleta de Liquidación no publicada"));

        p.setSalariobase(cryptoService.decrypt(p.getSalariobase()));
        p.setVacaciones(cryptoService.decrypt(p.getVacaciones()));
        p.setGratificacion(cryptoService.decrypt(p.getGratificacion()));
        p.setCts(cryptoService.decrypt(p.getCts()));
        p.setTotal(cryptoService.decrypt(p.getTotal()));

        return p;
    }

    public void logout(String username){
        auditoriaService.registrarLogout(username);
    }
}