package pe.edu.idat.examen_final.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import pe.edu.idat.examen_final.dto.PlanillaDTO;

import pe.edu.idat.examen_final.entity.Usuario;
import pe.edu.idat.examen_final.exception.RecursoNoEncontradoException;
import pe.edu.idat.examen_final.service.AuditoriaService;
import pe.edu.idat.examen_final.service.PlanillaService;
import pe.edu.idat.examen_final.service.UsuarioService;

import java.util.List;



@Controller
@RequestMapping("/admin")
public class AdminController {

    private final PlanillaService planillaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuditoriaService auditoriaService;

    
    public AdminController(PlanillaService planillaService){
        this.planillaService = planillaService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Usuario> empleados = usuarioService.listarEmpleados();
        System.out.println("Empleados encontrados: " + empleados.size()); // <--- ver en consola
        empleados.forEach(e -> System.out.println(e.getUsername() + " - " + e.getRol().getNombre()));
        model.addAttribute("usuarios", empleados);
        model.addAttribute("planillaDto", new PlanillaDTO());
        return "admin";
    }

    @PostMapping("/planilla")
    public String registrarPlanilla(@Valid @ModelAttribute("planillaDto") PlanillaDTO dto,
                                    BindingResult result,
                                    Model model,
                                    HttpSession session) {
        if(result.hasErrors()) {
            List<Usuario> empleados = usuarioService.listarEmpleados();
            model.addAttribute("usuarios", empleados);
            return "admin";
        }

        try {
            Usuario admin = (Usuario) session.getAttribute("usuario");
            planillaService.registrarPlanilla(dto, admin.getUsername());
            model.addAttribute("success", "Boleta registrada correctamente");
        } catch (RecursoNoEncontradoException e) {
            model.addAttribute("error", e.getMessage());
        }

        List<Usuario> empleados = usuarioService.listarEmpleados();
        model.addAttribute("usuarios", empleados);
        model.addAttribute("planillaDto", new PlanillaDTO());
        return "admin";
    }

    
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        if(u != null){
            auditoriaService.registrarLogout(u.getUsername());
        }
        session.invalidate();
        return "redirect:/login";
    }
}