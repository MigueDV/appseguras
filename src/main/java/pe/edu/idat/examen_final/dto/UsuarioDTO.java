package pe.edu.idat.examen_final.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioDTO {

    @NotBlank(message = "Usuario obligatorio")
    private String username;

    @NotBlank(message = "Password obligatorio")
    private String password;

    @NotBlank(message = "Nombre obligatorio")
    private String nombreCompleto;

    @NotBlank(message = "DNI obligatorio")
    private String dni;
}