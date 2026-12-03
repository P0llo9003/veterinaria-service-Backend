package cl.sanmarcos.veterinaria.controller;

import cl.sanmarcos.veterinaria.dto.CrearUsuarioDTO;
import cl.sanmarcos.veterinaria.dto.UsuarioDTO;
import cl.sanmarcos.veterinaria.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
@Tag(name = "Usuarios", description = "Gestión de usuarios y roles (solo ADMIN)")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @Operation(summary = "Listar usuarios")
    public List<UsuarioDTO> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear un usuario con el rol indicado (ADMIN, VENDEDOR o CLIENTE)")
    public UsuarioDTO crear(@Valid @RequestBody CrearUsuarioDTO datos) {
        return usuarioService.crear(datos);
    }
}
