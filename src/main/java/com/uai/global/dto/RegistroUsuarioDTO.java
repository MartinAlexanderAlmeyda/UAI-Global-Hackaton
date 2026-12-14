package com.uai.global.dto;

import com.uai.global.model.NivelIngles;
import com.uai.global.model.Sede;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record RegistroUsuarioDTO(
        String codigoEstudiante,
        @NotBlank String nombres,
        @NotBlank String apellidos,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 100) String password,
        @NotNull Sede sede,
        String facultad,
        String carrera,
        @Min(1) @Max(10) Integer cicloActual,
        @DecimalMin("0.00") @DecimalMax("20.00") BigDecimal promedioPonderado,
        @Min(0) Integer creditosAprobados,
        NivelIngles nivelIngles,
        String telefono
) {
}
