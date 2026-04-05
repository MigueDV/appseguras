package pe.edu.idat.examen_final.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import pe.edu.idat.examen_final.entity.Planilla;
import pe.edu.idat.examen_final.entity.Usuario;
import pe.edu.idat.examen_final.exception.BoletaNoRegistradaException;
import pe.edu.idat.examen_final.service.AuditoriaService;
import pe.edu.idat.examen_final.service.PlanillaService;
import pe.edu.idat.examen_final.service.UsuarioService;

@Controller
@RequestMapping("/empleado")
public class EmpleadoController {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PlanillaService planillaService;

    @Autowired
    private AuditoriaService auditoriaService;

    // Dashboard del empleado
    @GetMapping("/dashboard")
    public String dashboardEmpleado(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");

        if (usuario == null || !usuario.getRol().getNombre().equals("EMPLEADO")) {
            model.addAttribute("error", "Debe iniciar sesión como empleado");
            return "login";
        }

        model.addAttribute("usuario", usuario);

        try {
            Planilla planilla = planillaService.verPlanillaEmpleado(usuario.getId());
            model.addAttribute("planilla", planilla);
        } catch (BoletaNoRegistradaException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "empleado";
    }

    // Simulación de login para almacenar en session
    @PostMapping("/login")
    public String loginEmpleado(@RequestParam String username,
                                @RequestParam String password,
                                HttpSession session,
                                Model model) {
        try {
            Usuario u = usuarioService.login(new pe.edu.idat.examen_final.dto.LoginDTO(username, password));

            if (!u.getRol().getNombre().equals("EMPLEADO")) {
                model.addAttribute("error", "Usuario no tiene rol de empleado");
                return "login";
            }

            session.setAttribute("usuario", u);
            return "redirect:/empleado/dashboard";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    // Cerrar sesión
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if(u != null){
            auditoriaService.registrarLogout(u.getUsername());
        }
        session.invalidate();
        return "redirect:/login";
    }
}   