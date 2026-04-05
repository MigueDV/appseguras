package pe.edu.idat.examen_final.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import pe.edu.idat.examen_final.entity.Rol;
import pe.edu.idat.examen_final.entity.Usuario;
import pe.edu.idat.examen_final.repository.RolRepository;
import pe.edu.idat.examen_final.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Component
public class AdminInitializer {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostConstruct
    public void crearAdminSiNoExiste() {
        // Verificar si ya existe admin
        if (usuarioRepository.findByUsername("admin").isEmpty()) {

            // Obtener rol ADMIN
            Rol rolAdmin = rolRepository.findByNombre("ADMIN")
                    .orElseGet(() -> {
                        // Si no existe el rol, crearlo
                        Rol nuevoRol = new Rol();
                        nuevoRol.setNombre("ADMIN");
                        return rolRepository.save(nuevoRol);
                    });

            // Crear usuario admin
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123")); // contraseña cifrada
            admin.setNombreCompleto("Administrador");
            admin.setRol(rolAdmin);
            admin.setDni("00000000"); // puedes poner un valor dummy o cifrar si quieres usar CryptoService

            usuarioRepository.save(admin);
            System.out.println("Admin inicial creado: admin / admin123");
        }
    }
}