package pe.edu.idat.examen_final.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import pe.edu.idat.examen_final.dto.*;
import pe.edu.idat.examen_final.entity.Usuario;
import pe.edu.idat.examen_final.service.UsuarioService;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;


    // Mostrar formulario de login
    @GetMapping("/login")
    public String showLoginForm(Model model){
        // Asegurarnos de que el loginDto siempre esté en el modelo
        if(!model.containsAttribute("loginDto")) {
            model.addAttribute("loginDto", new LoginDTO());
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginDto") LoginDTO dto,
                        BindingResult result,
                        HttpSession session,
                        Model model){

        if(result.hasErrors()){
            model.addAttribute("loginDto", dto);
            return "login";
        }

        try {
            Usuario u = usuarioService.login(dto);

            // ✅ Guardar en sesión (SIEMPRE MISMO NOMBRE)
            session.setAttribute("usuario", u);

            if(u.getRol().getNombre().equalsIgnoreCase("ADMIN")){
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/empleado/dashboard";
            }

        } catch(Exception e){
            model.addAttribute("loginDto", dto);
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    // Mostrar formulario de registro
    @GetMapping("/registro")
    public String registerForm(Model model){
        if(!model.containsAttribute("usuarioDto")) {
            model.addAttribute("usuarioDto", new UsuarioDTO());
        }
        return "registro";
    }

    // Procesar registro
    @PostMapping("/registro")
    public String register(@Valid @ModelAttribute("usuarioDto") UsuarioDTO dto,
                        BindingResult result,
                        Model model){
        if(result.hasErrors()){
            model.addAttribute("usuarioDto", dto);
            return "registro";
        }

        try {
            usuarioService.registrarEmpleado(dto);
            model.addAttribute("success", "Registrado correctamente");
            // También agregamos un loginDto vacío para redirigir al login
            model.addAttribute("loginDto", new LoginDTO());
            return "login";
        } catch(Exception e){
            model.addAttribute("usuarioDto", dto);
            model.addAttribute("error", e.getMessage());
            return "registro";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session){
        Usuario u = (Usuario) session.getAttribute("usuario");
        if(u != null){
            usuarioService.logout(u.getUsername()); // aquí deberías delegar AuditoriaService directamente
        }
        session.invalidate();
        return "redirect:/login";
    }
}