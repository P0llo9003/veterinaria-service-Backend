package cl.sanmarcos.veterinaria.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CrearBoletaDTO(
    @NotEmpty(message = "La compra debe tener al menos un producto")
    @Size(max = 50, message = "Máximo 50 productos distintos por compra")
    @Valid List<ItemBoletaDTO> items) {}
