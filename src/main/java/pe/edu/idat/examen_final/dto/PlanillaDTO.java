package pe.edu.idat.examen_final.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlanillaDTO {

    
    private Long usuarioId;

    @NotBlank(message = "El salario base es obligatorio")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "El Salario Base debe ser numérico")
    private String salariobase;

    @NotBlank(message = "Las vacaciones son obligatorias")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "Las vacaciones deben ser numéricas")
    private String vacaciones;

    @NotBlank(message = "La gratificación es obligatoria")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "La gratificación debe ser numérica")
    private String gratificacion;

    @NotBlank(message = "El CTS es obligatorio")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "El CTS debe ser numérico")
    private String cts;

    @NotBlank(message = "El total es obligatorio")
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$", message = "El total debe ser numérico")
    private String total;
}