package cl.sanmarcos.veterinaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CrearUsuarioDTO(
    @NotBlank @Size(min = 3, max = 30) String usuario,
    @NotBlank @Size(min = 6, max = 72) String password,
    @NotBlank @Pattern(regexp = "ADMIN|VENDEDOR|CLIENTE", message = "El rol debe ser ADMIN, VENDEDOR o CLIENTE") String rol) {}
