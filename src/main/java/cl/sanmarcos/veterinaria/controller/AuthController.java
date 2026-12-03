package cl.sanmarcos.veterinaria.controller;

import cl.sanmarcos.veterinaria.dto.CredencialesDTO;
import cl.sanmarcos.veterinaria.dto.SesionDTO;
import cl.sanmarcos.veterinaria.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Registro, login y renovación del token JWT")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un cliente")
    public SesionDTO registro(@Valid @RequestBody CredencialesDTO datos) {
        return authService.registrar(datos);
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener el token JWT")
    public SesionDTO login(@Valid @RequestBody CredencialesDTO datos) {
        return authService.login(datos);
    }

    @PostMapping("/renovar")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Renovar el token (requiere un token vigente)")
    public SesionDTO renovar(Authentication auth) {
        return authService.renovar(auth.getName());
    }
}
