package cl.sanmarcos.veterinaria.controller;

import cl.sanmarcos.veterinaria.dto.BoletaDTO;
import cl.sanmarcos.veterinaria.dto.CrearBoletaDTO;
import cl.sanmarcos.veterinaria.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/boletas")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearer")
@Tag(name = "Boletas (órdenes)", description = "Compra (CLIENTE/ADMIN) y consulta de órdenes (ADMIN/VENDEDOR)")
public class BoletaController {

    private final BoletaService boletaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Generar una boleta (compra) para el usuario autenticado")
    public BoletaDTO crear(@Valid @RequestBody CrearBoletaDTO datos, Authentication auth) {
        return boletaService.crear(auth.getName(), datos);
    }

    @GetMapping
    @Operation(summary = "Listar boletas (órdenes)")
    public List<BoletaDTO> listar() {
        return boletaService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Ver el detalle de una boleta")
    public BoletaDTO buscar(@PathVariable Long id) {
        return boletaService.buscar(id);
    }
}
